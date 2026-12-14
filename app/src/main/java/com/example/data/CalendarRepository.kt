package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CalendarRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("برای دسترسی به رویدادها ابتدا وارد حساب گوگل شوید.")
    }

    private fun validateEventInputs(
        title: String,
        description: String?,
        dateKey: String,
        startMinute: Long,
        endMinute: Long
    ) {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty() && cleanTitle.length <= 120) {
            "عنوان رویداد باید بین ۱ تا ۱۲۰ کاراکتر باشد."
        }
        val cleanDesc = description?.trim()
        if (!cleanDesc.isNullOrEmpty()) {
            require(cleanDesc.length <= 500) {
                "توضیحات نمی‌تواند بیشتر از ۵۰۰ کاراکتر باشد."
            }
        }
        require(DATE_KEY_REGEX.matches(dateKey)) {
            "فرمت تاریخ نامعتبر است."
        }
        require(startMinute in 0L..1439L && endMinute in startMinute..1439L) {
            "بازه زمانی رویداد نامعتبر است."
        }
    }

    fun observeEvents(userId: String): Flow<List<CalendarEvent>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/events"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("events")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CalendarEvent::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(compareBy<CalendarEvent> { it.dateKey }.thenBy { it.startMinute })
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addEvent(event: CalendarEvent): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/events"
        return try {
            val uid = requireUserId()
            validateEventInputs(
                title = event.title,
                description = event.description,
                dateKey = event.dateKey,
                startMinute = event.startMinute,
                endMinute = event.endMinute
            )
            val docRef = db.collection("users").document(uid).collection("events").document()
            docPath = docRef.path
            docRef.set(event.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateEvent(
        eventId: String,
        title: String,
        description: String?,
        dateKey: String,
        allDay: Boolean,
        startMinute: Long,
        endMinute: Long,
        category: EventCategory,
        colorTag: EventColorTag,
        completed: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/events/$eventId"
        return try {
            val uid = requireUserId()
            require(eventId.isNotBlank()) { "شناسه رویداد نامعتبر است." }
            validateEventInputs(
                title = title,
                description = description,
                dateKey = dateKey,
                startMinute = startMinute,
                endMinute = endMinute
            )
            val docRef = db.collection("users").document(uid).collection("events").document(eventId)
            docPath = docRef.path
            val cleanDescription = description?.trim()?.takeIf { it.isNotEmpty() }
            val payload = mapOf<String, Any>(
                "title" to title.trim(),
                "description" to (cleanDescription ?: FieldValue.delete()),
                "dateKey" to dateKey,
                "allDay" to allDay,
                "startMinute" to startMinute,
                "endMinute" to endMinute,
                "category" to category.name,
                "colorTag" to colorTag.name,
                "completed" to completed,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleCompleted(eventId: String, completed: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/events/$eventId"
        return try {
            val uid = requireUserId()
            require(eventId.isNotBlank()) { "شناسه رویداد نامعتبر است." }
            val docRef = db.collection("users").document(uid).collection("events").document(eventId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteEvent(eventId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/events/$eventId"
        return try {
            val uid = requireUserId()
            require(eventId.isNotBlank()) { "شناسه رویداد نامعتبر است." }
            val docRef = db.collection("users").document(uid).collection("events").document(eventId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private companion object {
        val DATE_KEY_REGEX = Regex("^(19|20|21)[0-9]{2}-[0-9]{2}-[0-9]{2}$")
    }
}
