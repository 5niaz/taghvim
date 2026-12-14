package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.calendar.JalaliDate
import com.example.calendar.PersianCalendarEngine
import com.example.data.EventCategory
import com.example.data.EventColorTag
import com.example.ui.EventEditorState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventEditorSheet(
    editorState: EventEditorState,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit,
    onDelete: (String) -> Unit
) {
    val existing = editorState.editingEvent
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(editorState) { mutableStateOf(existing?.title ?: "") }
    var description by remember(editorState) { mutableStateOf(existing?.description ?: "") }
    var selectedDate by remember(editorState) { mutableStateOf(editorState.initialDate) }
    var allDay by remember(editorState) { mutableStateOf(existing?.allDay ?: false) }
    var startMinute by remember(editorState) { mutableLongStateOf(existing?.startMinute ?: 540L) }
    var endMinute by remember(editorState) { mutableLongStateOf(existing?.endMinute ?: 600L) }
    var category by remember(editorState) {
        mutableStateOf(existing?.parsedCategory ?: EventCategory.PERSONAL)
    }
    var colorTag by remember(editorState) {
        mutableStateOf(existing?.parsedColorTag ?: EventColorTag.TURQUOISE)
    }
    var completed by remember(editorState) { mutableStateOf(existing?.completed ?: false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm && existing != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("حذف رویداد") },
            text = { Text("آیا مطمئن هستید که می‌خواهید رویداد «${existing.title}» را حذف کنید؟") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(existing.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("انصراف")
                }
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existing == null) "رویداد جدید" else "ویرایش رویداد",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (existing != null) {
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        enabled = !isSaving,
                        modifier = Modifier.testTag("delete_event_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "حذف رویداد",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 120) title = it },
                label = { Text("عنوان رویداد *") },
                placeholder = { Text("مثلاً: جلسه کاری یا قرار دوستانه") },
                singleLine = true,
                supportingText = {
                    Text("${PersianCalendarEngine.toPersianDigits(title.length)} / ۱۲۰")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("event_title_input"),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 500) description = it },
                label = { Text("یادداشت یا مکان (اختیاری)") },
                minLines = 2,
                maxLines = 4,
                supportingText = {
                    Text("${PersianCalendarEngine.toPersianDigits(description.length)} / ۵۰۰")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("event_description_input"),
                shape = RoundedCornerShape(14.dp)
            )

            // Date selector card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { selectedDate = selectedDate.plusDays(-1) },
                        modifier = Modifier.testTag("editor_prev_day_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "روز قبل"
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = selectedDate.formatFullPersian(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = PersianCalendarEngine.formatGregorianPersian(selectedDate.toGregorian()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = { selectedDate = selectedDate.plusDays(1) },
                        modifier = Modifier.testTag("editor_next_day_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "روز بعد"
                        )
                    }
                }
            }

            // All-day toggle & time steppers
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تمام روز",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Switch(
                            checked = allDay,
                            onCheckedChange = { allDay = it },
                            modifier = Modifier.testTag("event_all_day_switch")
                        )
                    }

                    if (!allDay) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TimeStepperBox(
                                label = "ساعت شروع",
                                minute = startMinute,
                                onStep = { delta ->
                                    val next = (startMinute + delta).coerceIn(0L, 1410L)
                                    startMinute = next
                                    if (endMinute < next) {
                                        endMinute = (next + 30L).coerceAtMost(1439L)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            TimeStepperBox(
                                label = "ساعت پایان",
                                minute = endMinute,
                                onStep = { delta ->
                                    endMinute = (endMinute + delta).coerceIn(startMinute, 1439L)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Text(
                text = "دسته‌بندی",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EventCategory.entries.forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = { category = item },
                        label = { Text(item.labelFa) },
                        modifier = Modifier.testTag("category_chip_${item.name}")
                    )
                }
            }

            Text(
                text = "برچسب رنگی",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EventColorTag.entries.forEach { tag ->
                    val selected = colorTag == tag
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(tag.color)
                            .then(
                                if (selected) {
                                    Modifier.border(
                                        width = 3.dp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        shape = CircleShape
                                    )
                                } else Modifier
                            )
                            .clickable { colorTag = tag }
                            .testTag("color_tag_${tag.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = tag.labelFa,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSaving,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("انصراف")
                }

                Button(
                    onClick = {
                        onSave(
                            existing?.id,
                            title,
                            description,
                            selectedDate,
                            allDay,
                            startMinute,
                            endMinute,
                            category,
                            colorTag,
                            completed
                        )
                    },
                    enabled = !isSaving && title.trim().isNotEmpty(),
                    modifier = Modifier
                        .weight(1.6f)
                        .height(50.dp)
                        .testTag("save_event_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("در حال ذخیره...")
                    } else {
                        Text(if (existing == null) "ثبت رویداد" else "ذخیره تغییرات")
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeStepperBox(
    label: String,
    minute: Long,
    onStep: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = { onStep(-30L) },
                    modifier = Modifier.size(38.dp)
                ) {
                    Text("-", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = PersianCalendarEngine.formatMinutesPersian(minute),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = { onStep(30L) },
                    modifier = Modifier.size(38.dp)
                ) {
                    Text("+", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
