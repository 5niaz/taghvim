package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calendar.JalaliDate
import com.example.calendar.PersianCalendarEngine
import com.example.calendar.PersianOccasions
import com.example.data.CalendarEvent
import com.example.data.CalendarPreferences
import com.example.ui.UiState
import com.example.ui.components.EventCard

@Composable
fun CalendarMonthScreen(
    displayedYear: Int,
    displayedMonth: Int,
    selectedDate: JalaliDate,
    eventsState: UiState<List<CalendarEvent>>,
    preferences: CalendarPreferences,
    onSelectDate: (JalaliDate) -> Unit,
    onShiftMonth: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    onAddEventForSelected: () -> Unit,
    onToggleCompleted: (CalendarEvent) -> Unit,
    onEditEvent: (CalendarEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { JalaliDate.today() }
    val allEvents = (eventsState as? UiState.Success)?.data ?: emptyList()
    val eventsByDateKey = remember(allEvents) {
        allEvents.groupBy { it.dateKey }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    MonthCalendarCard(
                        displayedYear = displayedYear,
                        displayedMonth = displayedMonth,
                        selectedDate = selectedDate,
                        today = today,
                        eventsByDateKey = eventsByDateKey,
                        preferences = preferences,
                        onSelectDate = onSelectDate,
                        onShiftMonth = onShiftMonth,
                        onJumpToToday = onJumpToToday
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    item {
                        SelectedDayHeaderCard(
                            selectedDate = selectedDate,
                            isToday = selectedDate == today,
                            preferences = preferences,
                            onAddEvent = onAddEventForSelected
                        )
                    }
                    selectedDayEventsSection(
                        selectedDate = selectedDate,
                        eventsState = eventsState,
                        eventsForDay = eventsByDateKey[selectedDate.toDateKey()].orEmpty(),
                        onAddEvent = onAddEventForSelected,
                        onToggleCompleted = onToggleCompleted,
                        onEditEvent = onEditEvent
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    MonthCalendarCard(
                        displayedYear = displayedYear,
                        displayedMonth = displayedMonth,
                        selectedDate = selectedDate,
                        today = today,
                        eventsByDateKey = eventsByDateKey,
                        preferences = preferences,
                        onSelectDate = onSelectDate,
                        onShiftMonth = onShiftMonth,
                        onJumpToToday = onJumpToToday
                    )
                }
                item {
                    SelectedDayHeaderCard(
                        selectedDate = selectedDate,
                        isToday = selectedDate == today,
                        preferences = preferences,
                        onAddEvent = onAddEventForSelected
                    )
                }
                selectedDayEventsSection(
                    selectedDate = selectedDate,
                    eventsState = eventsState,
                    eventsForDay = eventsByDateKey[selectedDate.toDateKey()].orEmpty(),
                    onAddEvent = onAddEventForSelected,
                    onToggleCompleted = onToggleCompleted,
                    onEditEvent = onEditEvent
                )
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.selectedDayEventsSection(
    selectedDate: JalaliDate,
    eventsState: UiState<List<CalendarEvent>>,
    eventsForDay: List<CalendarEvent>,
    onAddEvent: () -> Unit,
    onToggleCompleted: (CalendarEvent) -> Unit,
    onEditEvent: (CalendarEvent) -> Unit
) {
    when (eventsState) {
        is UiState.Loading -> {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
        is UiState.Error -> {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = eventsState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
        is UiState.Success -> {
            if (eventsForDay.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_events),
                                contentDescription = "رویدادی ثبت نشده است",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "برای ${selectedDate.formatShortPersian()} رویدادی ثبت نشده است",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "برنامه‌ها، قرارها یا یادآورهای خود را برای این روز اضافه کنید.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            FilledTonalButton(
                                onClick = onAddEvent,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("empty_add_event_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ثبت رویداد جدید")
                            }
                        }
                    }
                }
            } else {
                items(eventsForDay, key = { it.id }) { event ->
                    EventCard(
                        event = event,
                        showDateBadge = false,
                        onToggleCompleted = { onToggleCompleted(event) },
                        onClick = { onEditEvent(event) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthCalendarCard(
    displayedYear: Int,
    displayedMonth: Int,
    selectedDate: JalaliDate,
    today: JalaliDate,
    eventsByDateKey: Map<String, List<CalendarEvent>>,
    preferences: CalendarPreferences,
    onSelectDate: (JalaliDate) -> Unit,
    onShiftMonth: (Int) -> Unit,
    onJumpToToday: () -> Unit
) {
    val firstDayOfMonth = remember(displayedYear, displayedMonth) {
        JalaliDate(displayedYear, displayedMonth, 1)
    }
    val daysInMonth = remember(displayedYear, displayedMonth) {
        PersianCalendarEngine.jalaliMonthLength(displayedYear, displayedMonth)
    }
    val lastDayOfMonth = remember(displayedYear, displayedMonth, daysInMonth) {
        JalaliDate(displayedYear, displayedMonth, daysInMonth)
    }
    val leadingEmptySlots = remember(firstDayOfMonth) {
        firstDayOfMonth.persianDayOfWeek() // 0 = شنبه .. 6 = جمعه
    }

    val spanSubtitle = remember(firstDayOfMonth, lastDayOfMonth, preferences) {
        val parts = mutableListOf<String>()
        if (preferences.showGregorian) {
            val gStart = firstDayOfMonth.toGregorian()
            val gEnd = lastDayOfMonth.toGregorian()
            val gText = if (gStart.month == gEnd.month) {
                "${PersianCalendarEngine.gregorianMonthNamePersian(gStart.month)} ${PersianCalendarEngine.toPersianDigits(gStart.year)}"
            } else if (gStart.year == gEnd.year) {
                "${PersianCalendarEngine.gregorianMonthNamePersian(gStart.month)} – ${PersianCalendarEngine.gregorianMonthNamePersian(gEnd.month)} ${PersianCalendarEngine.toPersianDigits(gStart.year)}"
            } else {
                "${PersianCalendarEngine.gregorianMonthNamePersian(gStart.month)} ${PersianCalendarEngine.toPersianDigits(gStart.year)} – ${PersianCalendarEngine.gregorianMonthNamePersian(gEnd.month)} ${PersianCalendarEngine.toPersianDigits(gEnd.year)}"
            }
            parts.add(gText)
        }
        if (preferences.showHijri) {
            val hStart = firstDayOfMonth.toHijri()
            val hEnd = lastDayOfMonth.toHijri()
            val hText = if (hStart.month == hEnd.month) {
                "${PersianCalendarEngine.hijriMonthNamePersian(hStart.month)} ${PersianCalendarEngine.toPersianDigits(hStart.year)}"
            } else {
                "${PersianCalendarEngine.hijriMonthNamePersian(hStart.month)} – ${PersianCalendarEngine.hijriMonthNamePersian(hEnd.month)} ${PersianCalendarEngine.toPersianDigits(hEnd.year)}"
            }
            parts.add(hText)
        }
        parts.joinToString("  •  ")
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Month Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onShiftMonth(-1) },
                        modifier = Modifier.testTag("prev_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "ماه قبل"
                        )
                    }

                    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                        Text(
                            text = "${PersianCalendarEngine.persianMonthName(displayedMonth)} ${PersianCalendarEngine.toPersianDigits(displayedYear)}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (spanSubtitle.isNotEmpty()) {
                            Text(
                                text = spanSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = { onShiftMonth(1) },
                        modifier = Modifier.testTag("next_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "ماه بعد"
                        )
                    }
                }

                if (displayedYear != today.year || displayedMonth != today.month || selectedDate != today) {
                    FilledTonalButton(
                        onClick = onJumpToToday,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("today_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Today,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("امروز", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Weekday Header Row (شنبه .. جمعه)
            Row(modifier = Modifier.fillMaxWidth()) {
                for (dayIdx in 0..6) {
                    val isFriday = dayIdx == 6
                    Text(
                        text = PersianCalendarEngine.persianWeekdayShort(dayIdx),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isFriday) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedContent(
                targetState = displayedYear to displayedMonth,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "monthGridTransition"
            ) { (year, month) ->
                val monthDays = PersianCalendarEngine.jalaliMonthLength(year, month)
                val firstDay = JalaliDate(year, month, 1)
                val leading = firstDay.persianDayOfWeek()
                val totalCells = leading + monthDays
                val rowCount = (totalCells + 6) / 7

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (row in 0 until rowCount) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (col in 0..6) {
                                val cellIdx = row * 7 + col
                                val dayNum = cellIdx - leading + 1
                                if (dayNum in 1..monthDays) {
                                    val cellDate = JalaliDate(year, month, dayNum)
                                    val cellHijri = remember(cellDate) { cellDate.toHijri() }
                                    val isSelected = cellDate == selectedDate
                                    val isToday = cellDate == today
                                    val isHoliday = remember(cellDate, cellHijri) {
                                        PersianOccasions.isHoliday(cellDate, cellHijri)
                                    }
                                    val dayEvents = eventsByDateKey[cellDate.toDateKey()].orEmpty()

                                    DayCell(
                                        jalaliDay = dayNum,
                                        isSelected = isSelected,
                                        isToday = isToday,
                                        isHoliday = isHoliday,
                                        events = dayEvents,
                                        onClick = { onSelectDate(cellDate) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("day_cell_${year}_${month}_$dayNum")
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).height(48.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    jalaliDay: Int,
    isSelected: Boolean,
    isToday: Boolean,
    isHoliday: Boolean,
    events: List<CalendarEvent>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isHoliday -> MaterialTheme.colorScheme.error
        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val borderModifier = if (isToday && !isSelected) {
        Modifier.border(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(14.dp)
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .then(borderModifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = PersianCalendarEngine.toPersianDigits(jalaliDay),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                color = textColor
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.height(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                events.take(3).forEach { event ->
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else event.parsedColorTag.color
                            )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectedDayHeaderCard(
    selectedDate: JalaliDate,
    isToday: Boolean,
    preferences: CalendarPreferences,
    onAddEvent: () -> Unit
) {
    val gregorian = remember(selectedDate) { selectedDate.toGregorian() }
    val hijri = remember(selectedDate) { selectedDate.toHijri() }
    val occasions = remember(selectedDate, hijri) {
        PersianOccasions.occasionsFor(selectedDate, hijri)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = selectedDate.formatFullPersian(),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (isToday) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "امروز",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        val subDates = buildList {
                            if (preferences.showGregorian) {
                                add(PersianCalendarEngine.formatGregorianPersian(gregorian))
                            }
                            if (preferences.showHijri) {
                                add(hijri.formatPersian())
                            }
                        }.joinToString("  •  ")

                        if (subDates.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = subDates,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onAddEvent,
                        modifier = Modifier.testTag("day_header_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "افزودن رویداد",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (occasions.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        occasions.forEach { occasion ->
                            Surface(
                                color = if (occasion.isHoliday) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Celebration,
                                        contentDescription = null,
                                        tint = if (occasion.isHoliday) {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        },
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (occasion.isHoliday) "${occasion.title} (تعطیل)" else occasion.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (occasion.isHoliday) {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
