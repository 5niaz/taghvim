package com.example.data

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.TagCrimson
import com.example.ui.theme.TagEmerald
import com.example.ui.theme.TagIndigo
import com.example.ui.theme.TagSaffron
import com.example.ui.theme.TagTurquoise
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class EventCategory(val labelFa: String) {
    PERSONAL("شخصی"),
    WORK("کاری"),
    BIRTHDAY("تولد"),
    REMINDER("یادآور"),
    OCCASION("مناسبت");

    companion object {
        fun fromRaw(raw: String?): EventCategory =
            entries.firstOrNull { it.name == raw } ?: PERSONAL
    }
}

enum class EventColorTag(val labelFa: String, val color: Color) {
    TURQUOISE("فیروزه‌ای", TagTurquoise),
    SAFFRON("زعفرانی", TagSaffron),
    CRIMSON("اناری", TagCrimson),
    INDIGO("لاجوردی", TagIndigo),
    EMERALD("زمردی", TagEmerald);

    companion object {
        fun fromRaw(raw: String?): EventColorTag =
            entries.firstOrNull { it.name == raw } ?: TURQUOISE
    }
}

@Keep
@IgnoreExtraProperties
data class CalendarEvent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String? = null,
    val dateKey: String = "",
    val allDay: Boolean = false,
    val startMinute: Long = 540L,
    val endMinute: Long = 600L,
    val category: String = EventCategory.PERSONAL.name,
    val colorTag: String = EventColorTag.TURQUOISE.name,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedCategory: EventCategory
        get() = EventCategory.fromRaw(category)

    val parsedColorTag: EventColorTag
        get() = EventColorTag.fromRaw(colorTag)

    fun toCreateMap(uid: String): Map<String, Any> {
        val cleanDescription = description?.trim()?.takeIf { it.isNotEmpty() }
        val rawMap = mutableMapOf<String, Any?>(
            "userId" to uid,
            "title" to title.trim(),
            "description" to cleanDescription,
            "dateKey" to dateKey,
            "allDay" to allDay,
            "startMinute" to startMinute,
            "endMinute" to endMinute,
            "category" to parsedCategory.name,
            "colorTag" to parsedColorTag.name,
            "completed" to completed,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return rawMap.filterValues { it != null } as Map<String, Any>
    }
}
