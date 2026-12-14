package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendar.GregorianDate
import com.example.calendar.JalaliDate
import com.example.data.CalendarEvent
import com.example.data.CalendarPreferences
import com.example.data.CalendarRepository
import com.example.data.EventCategory
import com.example.data.EventColorTag
import com.example.data.PreferencesRepository
import com.example.data.ThemeMode
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class AppTab {
    CALENDAR,
    AGENDA,
    CONVERTER
}

data class EventEditorState(
    val editingEvent: CalendarEvent? = null,
    val initialDate: JalaliDate = JalaliDate.today()
)

class CalendarViewModel(
    private val repository: CalendarRepository,
    private val preferencesRepository: PreferencesRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(JalaliDate.today())
    val selectedDate: StateFlow<JalaliDate> = _selectedDate.asStateFlow()

    private val _displayedMonth = MutableStateFlow(
        JalaliDate.today().let { it.year to it.month }
    )
    val displayedMonth: StateFlow<Pair<Int, Int>> = _displayedMonth.asStateFlow()

    private val _activeTab = MutableStateFlow(AppTab.CALENDAR)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<EventCategory?>(null)
    val selectedCategoryFilter: StateFlow<EventCategory?> = _selectedCategoryFilter.asStateFlow()

    private val _editorState = MutableStateFlow<EventEditorState?>(null)
    val editorState: StateFlow<EventEditorState?> = _editorState.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    val preferences: StateFlow<CalendarPreferences> = preferencesRepository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CalendarPreferences()
        )

    val eventsState: StateFlow<UiState<List<CalendarEvent>>> = repository.observeEvents(currentUserId)
        .map<List<CalendarEvent>, UiState<List<CalendarEvent>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing calendar events", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "خطا در بارگذاری رویدادها"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun selectDate(date: JalaliDate) {
        _selectedDate.value = date
        _displayedMonth.value = date.year to date.month
    }

    fun jumpToToday() {
        val today = JalaliDate.today()
        _selectedDate.value = today
        _displayedMonth.value = today.year to today.month
    }

    fun shiftDisplayedMonth(delta: Int) {
        val (year, month) = _displayedMonth.value
        val total = year * 12 + (month - 1) + delta
        val newYear = Math.floorDiv(total, 12)
        val newMonth = Math.floorMod(total, 12) + 1
        _displayedMonth.value = newYear to newMonth
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategoryFilter(category: EventCategory?) {
        _selectedCategoryFilter.value = category
    }

    fun openNewEventEditor(date: JalaliDate = _selectedDate.value) {
        _editorState.value = EventEditorState(editingEvent = null, initialDate = date)
    }

    fun openEditEventEditor(event: CalendarEvent) {
        val date = GregorianDate.fromDateKey(event.dateKey)?.toJalali() ?: _selectedDate.value
        _editorState.value = EventEditorState(editingEvent = event, initialDate = date)
    }

    fun dismissEditor() {
        _editorState.value = null
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun saveEvent(
        editingEventId: String?,
        title: String,
        description: String,
        date: JalaliDate,
        allDay: Boolean,
        startMinute: Long,
        endMinute: Long,
        category: EventCategory,
        colorTag: EventColorTag,
        completed: Boolean
    ) {
        if (_isSaving.value) return
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            _feedbackMessage.value = "لطفاً عنوان رویداد را وارد کنید."
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            val dateKey = date.toDateKey()
            val normalizedStart = if (allDay) 0L else startMinute.coerceIn(0L, 1439L)
            val normalizedEnd = if (allDay) 1439L else endMinute.coerceIn(normalizedStart, 1439L)
            val result = if (editingEventId == null) {
                repository.addEvent(
                    CalendarEvent(
                        userId = currentUserId,
                        title = cleanTitle,
                        description = description.trim().takeIf { it.isNotEmpty() },
                        dateKey = dateKey,
                        allDay = allDay,
                        startMinute = normalizedStart,
                        endMinute = normalizedEnd,
                        category = category.name,
                        colorTag = colorTag.name,
                        completed = completed
                    )
                )
            } else {
                repository.updateEvent(
                    eventId = editingEventId,
                    title = cleanTitle,
                    description = description,
                    dateKey = dateKey,
                    allDay = allDay,
                    startMinute = normalizedStart,
                    endMinute = normalizedEnd,
                    category = category,
                    colorTag = colorTag,
                    completed = completed
                )
            }
            _isSaving.value = false
            result.onSuccess {
                _selectedDate.value = date
                _displayedMonth.value = date.year to date.month
                _editorState.value = null
                _feedbackMessage.value = if (editingEventId == null) "رویداد با موفقیت ثبت شد." else "رویداد ویرایش شد."
            }.onFailure { error ->
                _feedbackMessage.value = error.localizedMessage ?: "ذخیره رویداد انجام نشد."
            }
        }
    }

    fun toggleCompleted(event: CalendarEvent) {
        if (event.id.isBlank()) return
        viewModelScope.launch {
            val result = repository.toggleCompleted(event.id, !event.completed)
            result.onFailure { error ->
                _feedbackMessage.value = error.localizedMessage ?: "به‌روزرسانی وضعیت انجام نشد."
            }
        }
    }

    fun deleteEvent(eventId: String) {
        if (eventId.isBlank() || _isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteEvent(eventId)
            _isSaving.value = false
            result.onSuccess {
                _editorState.value = null
                _feedbackMessage.value = "رویداد حذف شد."
            }.onFailure { error ->
                _feedbackMessage.value = error.localizedMessage ?: "حذف رویداد انجام نشد."
            }
        }
    }

    fun setShowGregorian(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowGregorian(show) }
    }

    fun setShowHijri(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowHijri(show) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    private companion object {
        const val TAG = "CalendarVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
