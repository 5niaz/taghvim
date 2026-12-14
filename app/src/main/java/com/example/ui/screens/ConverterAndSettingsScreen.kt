package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.calendar.GregorianDate
import com.example.calendar.HijriDate
import com.example.calendar.JalaliDate
import com.example.calendar.PersianCalendarEngine
import com.example.data.CalendarPreferences
import com.example.data.ThemeMode
import kotlin.math.abs

private enum class ConverterSource(val labelFa: String) {
    JALALI("شمسی"),
    GREGORIAN("میلادی"),
    HIJRI("قمری")
}

@Composable
fun ConverterAndSettingsScreen(
    preferences: CalendarPreferences,
    userDisplayName: String?,
    userEmail: String?,
    onSetShowGregorian: (Boolean) -> Unit,
    onSetShowHijri: (Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onOpenDateInCalendar: (JalaliDate) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayJdn = remember { GregorianDate.today().toJdn() }
    var source by remember { mutableStateOf(ConverterSource.JALALI) }

    val initialJalali = remember { JalaliDate.today() }
    var inputYear by remember { mutableIntStateOf(initialJalali.year) }
    var inputMonth by remember { mutableIntStateOf(initialJalali.month) }
    var inputDay by remember { mutableIntStateOf(initialJalali.day) }

    fun syncInputsToSource(newSource: ConverterSource, currentJdn: Int) {
        source = newSource
        when (newSource) {
            ConverterSource.JALALI -> {
                val j = PersianCalendarEngine.jdnToJalali(currentJdn)
                inputYear = j.year
                inputMonth = j.month
                inputDay = j.day
            }
            ConverterSource.GREGORIAN -> {
                val g = PersianCalendarEngine.jdnToGregorian(currentJdn)
                inputYear = g.year
                inputMonth = g.month
                inputDay = g.day
            }
            ConverterSource.HIJRI -> {
                val h = PersianCalendarEngine.jdnToHijri(currentJdn)
                inputYear = h.year
                inputMonth = h.month
                inputDay = h.day
            }
        }
    }

    val maxDaysInCurrentMonth = remember(source, inputYear, inputMonth) {
        when (source) {
            ConverterSource.JALALI -> PersianCalendarEngine.jalaliMonthLength(inputYear, inputMonth)
            ConverterSource.GREGORIAN -> PersianCalendarEngine.gregorianMonthLength(inputYear, inputMonth)
            ConverterSource.HIJRI -> PersianCalendarEngine.hijriMonthLength(inputYear, inputMonth)
        }
    }

    val safeDay = inputDay.coerceIn(1, maxDaysInCurrentMonth)
    val convertedJdn = remember(source, inputYear, inputMonth, safeDay) {
        when (source) {
            ConverterSource.JALALI -> PersianCalendarEngine.jalaliToJdn(inputYear, inputMonth, safeDay)
            ConverterSource.GREGORIAN -> PersianCalendarEngine.gregorianToJdn(inputYear, inputMonth, safeDay)
            ConverterSource.HIJRI -> PersianCalendarEngine.hijriToJdn(inputYear, inputMonth, safeDay)
        }
    }

    val convertedJalali = remember(convertedJdn) { PersianCalendarEngine.jdnToJalali(convertedJdn) }
    val convertedGregorian = remember(convertedJdn) { PersianCalendarEngine.jdnToGregorian(convertedJdn) }
    val convertedHijri = remember(convertedJdn) { PersianCalendarEngine.jdnToHijri(convertedJdn) }
    val daysDiff = convertedJdn - todayJdn

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Date Converter Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "مبدل تاریخ",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        FilledTonalButton(
                            onClick = { syncInputsToSource(source, todayJdn) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.Today, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("امروز", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ConverterSource.entries.forEach { item ->
                            FilterChip(
                                selected = source == item,
                                onClick = { syncInputsToSource(item, convertedJdn) },
                                label = { Text(item.labelFa) },
                                modifier = Modifier.testTag("converter_source_${item.name}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val minYear = when (source) {
                            ConverterSource.JALALI -> 1300
                            ConverterSource.GREGORIAN -> 1920
                            ConverterSource.HIJRI -> 1340
                        }
                        val maxYear = when (source) {
                            ConverterSource.JALALI -> 1480
                            ConverterSource.GREGORIAN -> 2100
                            ConverterSource.HIJRI -> 1520
                        }

                        NumberStepper(
                            label = "سال",
                            displayValue = PersianCalendarEngine.toPersianDigits(inputYear),
                            onDecrease = { if (inputYear > minYear) inputYear-- },
                            onIncrease = { if (inputYear < maxYear) inputYear++ },
                            modifier = Modifier.weight(1.1f)
                        )

                        val monthLabel = when (source) {
                            ConverterSource.JALALI -> PersianCalendarEngine.persianMonthName(inputMonth)
                            ConverterSource.GREGORIAN -> PersianCalendarEngine.gregorianMonthNamePersian(inputMonth)
                            ConverterSource.HIJRI -> PersianCalendarEngine.hijriMonthNamePersian(inputMonth)
                        }

                        NumberStepper(
                            label = "ماه",
                            displayValue = monthLabel,
                            onDecrease = {
                                inputMonth = if (inputMonth <= 1) 12 else inputMonth - 1
                            },
                            onIncrease = {
                                inputMonth = if (inputMonth >= 12) 1 else inputMonth + 1
                            },
                            modifier = Modifier.weight(1.3f)
                        )

                        NumberStepper(
                            label = "روز",
                            displayValue = PersianCalendarEngine.toPersianDigits(safeDay),
                            onDecrease = {
                                inputDay = if (safeDay <= 1) maxDaysInCurrentMonth else safeDay - 1
                            },
                            onIncrease = {
                                inputDay = if (safeDay >= maxDaysInCurrentMonth) 1 else safeDay + 1
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ConvertedResultRow("شمسی", convertedJalali.formatFullPersian())
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            ConvertedResultRow("میلادی", PersianCalendarEngine.formatGregorianPersian(convertedGregorian))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            ConvertedResultRow("قمری", convertedHijri.formatPersian())
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            val diffText = when {
                                daysDiff == 0 -> "مصادف با امروز"
                                daysDiff > 0 -> "${PersianCalendarEngine.toPersianDigits(daysDiff)} روز بعد از امروز"
                                else -> "${PersianCalendarEngine.toPersianDigits(abs(daysDiff))} روز پیش"
                            }
                            ConvertedResultRow("فاصله زمانی", diffText)
                        }
                    }

                    OutlinedButton(
                        onClick = { onOpenDateInCalendar(convertedJalali) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("مشاهده این تاریخ در تقویم")
                    }
                }
            }

            // Display Settings Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "تنظیمات نمایش تقویم",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("نمایش تاریخ میلادی", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "نمایش معادل میلادی در هدر ماه و کارت روز",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = preferences.showGregorian,
                            onCheckedChange = onSetShowGregorian
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("نمایش تاریخ قمری", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "نمایش معادل هجری قمری در هدر ماه و کارت روز",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = preferences.showHijri,
                            onCheckedChange = onSetShowHijri
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    Text("پوسته ظاهری برنامه", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferences.themeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                label = { Text(mode.labelFa) }
                            )
                        }
                    }
                }
            }

            // Account Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userDisplayName?.takeIf { it.isNotBlank() } ?: "کاربر تقویم نگار",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (!userEmail.isNullOrBlank()) {
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onSignOut,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("خروج از حساب گوگل")
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberStepper(
    label: String,
    displayValue: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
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
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onDecrease,
                    modifier = Modifier.size(34.dp)
                ) {
                    Text("-", fontWeight = FontWeight.Bold)
                }
                Text(
                    text = displayValue,
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onIncrease,
                    modifier = Modifier.size(34.dp)
                ) {
                    Text("+", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ConvertedResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
