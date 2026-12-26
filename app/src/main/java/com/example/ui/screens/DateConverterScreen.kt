package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.IranianOccasions
import com.example.data.OccasionCalendarType
import com.example.data.UserPreferences
import com.example.util.GregorianDate
import com.example.util.HijriCalendar
import com.example.util.HijriDate
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.util.PersianFormat

enum class ConverterSource(val label: String) {
    SHAMSI("از شمسی"),
    QAMARI("از قمری"),
    MILADI("از میلادی")
}

private enum class DatePartPickerTarget {
    DAY,
    MONTH,
    YEAR
}

private val HolidayRed = Color(0xFFD32F2F)

@Composable
fun DateConverterScreen(
    preferences: UserPreferences,
    onCreateReminderOnDate: (JalaliDate) -> Unit,
    onCopyMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val usePersianDigits = preferences.usePersianDigits
    val clipboard = LocalClipboardManager.current

    val todayJalali = remember { JalaliCalendar.today() }
    val todayGreg = remember {
        JalaliCalendar.jalaliToGregorian(todayJalali.year, todayJalali.month, todayJalali.day)
    }
    val todayHijri = remember {
        HijriCalendar.gregorianToHijri(todayGreg.year, todayGreg.month, todayGreg.day)
    }

    var source by remember { mutableStateOf(ConverterSource.SHAMSI) }

    var inputYear by remember { mutableIntStateOf(todayJalali.year) }
    var inputMonth by remember { mutableIntStateOf(todayJalali.month) }
    var inputDay by remember { mutableIntStateOf(todayJalali.day) }
    var activePicker by remember { mutableStateOf<DatePartPickerTarget?>(null) }

    val maxDayForCurrent: (ConverterSource, Int, Int) -> Int = { src, y, m ->
        when (src) {
            ConverterSource.SHAMSI -> JalaliCalendar.monthLength(y, m)
            ConverterSource.QAMARI -> HijriCalendar.hijriMonthLength(y, m)
            ConverterSource.MILADI -> HijriCalendar.gregorianMonthLength(y, m)
        }
    }

    val safeDay = inputDay.coerceIn(1, maxDayForCurrent(source, inputYear, inputMonth))

    val convertedTriple: Triple<JalaliDate, HijriDate, GregorianDate> =
        remember(source, inputYear, inputMonth, safeDay) {
            when (source) {
                ConverterSource.SHAMSI -> {
                    val j = JalaliDate(inputYear, inputMonth, safeDay)
                    val g = JalaliCalendar.jalaliToGregorian(j.year, j.month, j.day)
                    val h = HijriCalendar.gregorianToHijri(g.year, g.month, g.day)
                    Triple(j, h, g)
                }

                ConverterSource.QAMARI -> {
                    val h = HijriDate(inputYear, inputMonth, safeDay)
                    val g = HijriCalendar.hijriToGregorian(h.year, h.month, h.day)
                    val j = JalaliCalendar.gregorianToJalali(g.year, g.month, g.day)
                    Triple(j, h, g)
                }

                ConverterSource.MILADI -> {
                    val g = GregorianDate(inputYear, inputMonth, safeDay)
                    val j = JalaliCalendar.gregorianToJalali(g.year, g.month, g.day)
                    val h = HijriCalendar.gregorianToHijri(g.year, g.month, g.day)
                    Triple(j, h, g)
                }
            }
        }

    val (resJalali, resHijri, resGreg) = convertedTriple
    val occasions = remember(resJalali) {
        IranianOccasions.occasionsForDate(resJalali, OccasionCalendarType.ALL)
    }
    val isHoliday = remember(resJalali) { IranianOccasions.isHoliday(resJalali) }

    val switchSource: (ConverterSource) -> Unit = { next ->
        val (j, h, g) = convertedTriple
        source = next
        when (next) {
            ConverterSource.SHAMSI -> {
                inputYear = j.year
                inputMonth = j.month
                inputDay = j.day
            }

            ConverterSource.QAMARI -> {
                inputYear = h.year
                inputMonth = h.month
                inputDay = h.day
            }

            ConverterSource.MILADI -> {
                inputYear = g.year
                inputMonth = g.month
                inputDay = g.day
            }
        }
    }

    val monthNameForSource = when (source) {
        ConverterSource.SHAMSI -> JalaliCalendar.MONTH_NAMES.getOrElse(inputMonth - 1) { "" }
        ConverterSource.QAMARI -> HijriCalendar.MONTH_NAMES.getOrElse(inputMonth - 1) { "" }
        ConverterSource.MILADI -> HijriCalendar.gregorianMonthNameFa(inputMonth)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header & Source Selector Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.SwapHoriz,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column {
                                Text(
                                    text = "تبدیل تاریخ",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "شمسی، قمری و میلادی به یکدیگر",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        TextButton(
                            onClick = {
                                when (source) {
                                    ConverterSource.SHAMSI -> {
                                        inputYear = todayJalali.year
                                        inputMonth = todayJalali.month
                                        inputDay = todayJalali.day
                                    }

                                    ConverterSource.QAMARI -> {
                                        inputYear = todayHijri.year
                                        inputMonth = todayHijri.month
                                        inputDay = todayHijri.day
                                    }

                                    ConverterSource.MILADI -> {
                                        inputYear = todayGreg.year
                                        inputMonth = todayGreg.month
                                        inputDay = todayGreg.day
                                    }
                                }
                            },
                            modifier = Modifier.testTag("converter_today_button")
                        ) {
                            Icon(Icons.Rounded.Today, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("امروز")
                        }
                    }

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ConverterSource.entries.forEachIndexed { idx, mode ->
                            SegmentedButton(
                                selected = source == mode,
                                onClick = { switchSource(mode) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = idx,
                                    count = ConverterSource.entries.size
                                ),
                                modifier = Modifier.testTag("converter_source_${mode.name.lowercase()}")
                            ) {
                                Text(mode.label, maxLines = 1)
                            }
                        }
                    }

                    // Tappable Day / Month / Year selectors (no arrow buttons)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DatePartSelectorCard(
                            label = "روز",
                            valueText = PersianFormat.formatNumber(safeDay, usePersianDigits),
                            subText = resJalali.dayOfWeekName(),
                            onClick = { activePicker = DatePartPickerTarget.DAY },
                            modifier = Modifier.weight(0.75f),
                            testTag = "converter_day_selector"
                        )

                        DatePartSelectorCard(
                            label = "ماه",
                            valueText = "${PersianFormat.formatNumber(inputMonth, usePersianDigits)} - $monthNameForSource",
                            subText = "انتخاب ماه",
                            onClick = { activePicker = DatePartPickerTarget.MONTH },
                            modifier = Modifier.weight(1.5f),
                            testTag = "converter_month_selector"
                        )

                        DatePartSelectorCard(
                            label = "سال",
                            valueText = PersianFormat.formatNumber(inputYear, usePersianDigits),
                            subText = when (source) {
                                ConverterSource.SHAMSI -> if (JalaliCalendar.isLeapYear(inputYear)) "کبیسه" else "عادی"
                                ConverterSource.QAMARI -> if (HijriCalendar.isHijriLeap(inputYear)) "کبیسه" else "عادی"
                                ConverterSource.MILADI -> if (HijriCalendar.isGregorianLeap(inputYear)) "کبیسه" else "عادی"
                            },
                            onClick = { activePicker = DatePartPickerTarget.YEAR },
                            modifier = Modifier.weight(0.9f),
                            testTag = "converter_year_selector"
                        )
                    }
                }
            }
        }

        // Converted Result Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (isHoliday) HolidayRed.copy(alpha = 0.45f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                ),
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "نتیجه تبدیل — ${resJalali.dayOfWeekName()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isHoliday) HolidayRed else MaterialTheme.colorScheme.primary
                        )
                        if (isHoliday) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = HolidayRed.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "تعطیل رسمی",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HolidayRed,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    ResultCalendarRow(
                        icon = Icons.Rounded.CalendarMonth,
                        calendarLabel = "هجری شمسی",
                        namedDate = resJalali.formatLong(usePersianDigits),
                        numericDate = resJalali.formatNumeric(usePersianDigits),
                        accent = MaterialTheme.colorScheme.primary,
                        isHighlighted = source == ConverterSource.SHAMSI
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ResultCalendarRow(
                        icon = Icons.Rounded.Event,
                        calendarLabel = "هجری قمری",
                        namedDate = resHijri.formatLong(usePersianDigits),
                        numericDate = resHijri.formatNumeric(usePersianDigits),
                        accent = MaterialTheme.colorScheme.secondary,
                        isHighlighted = source == ConverterSource.QAMARI
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ResultCalendarRow(
                        icon = Icons.Rounded.Public,
                        calendarLabel = "میلادی",
                        namedDate = HijriCalendar.formatGregorianLongFa(resGreg, usePersianDigits),
                        numericDate = HijriCalendar.formatGregorianNumeric(resGreg, usePersianDigits),
                        accent = Color(0xFF2667B8),
                        isHighlighted = source == ConverterSource.MILADI
                    )

                    if (occasions.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "مناسبت‌های این روز:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            occasions.forEach { occ ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Celebration,
                                        contentDescription = null,
                                        tint = if (occ.isHoliday) HolidayRed else MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = occ.title + if (occ.isHoliday) " (تعطیل رسمی)" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (occ.isHoliday) HolidayRed else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (occ.isHoliday) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onCreateReminderOnDate(resJalali) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("converter_add_reminder_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ثبت یادآوری")
                        }
                        FilledTonalButton(
                            onClick = {
                                val text = buildString {
                                    appendLine("روز: ${resJalali.dayOfWeekName()}")
                                    appendLine("شمسی: ${resJalali.formatLong(usePersianDigits)} (${resJalali.formatNumeric(usePersianDigits)})")
                                    appendLine("قمری: ${resHijri.formatLong(usePersianDigits)} (${resHijri.formatNumeric(usePersianDigits)})")
                                    append("میلادی: ${HijriCalendar.formatGregorianLongFa(resGreg, usePersianDigits)} (${HijriCalendar.formatGregorianNumeric(resGreg, usePersianDigits)})")
                                }
                                clipboard.setText(AnnotatedString(text))
                                onCopyMessage("تاریخ‌های تبدیل‌شده کپی شدند")
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("converter_copy_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("کپی")
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    when (activePicker) {
        DatePartPickerTarget.DAY -> {
            val maxDay = maxDayForCurrent(source, inputYear, inputMonth)
            DaySelectionDialog(
                maxDay = maxDay,
                selectedDay = safeDay,
                usePersianDigits = usePersianDigits,
                onSelect = { day ->
                    inputDay = day
                    activePicker = null
                },
                onDismiss = { activePicker = null }
            )
        }

        DatePartPickerTarget.MONTH -> {
            val monthNames = when (source) {
                ConverterSource.SHAMSI -> JalaliCalendar.MONTH_NAMES
                ConverterSource.QAMARI -> HijriCalendar.MONTH_NAMES
                ConverterSource.MILADI -> HijriCalendar.GREGORIAN_MONTH_NAMES_FA
            }
            MonthSelectionDialog(
                monthNames = monthNames,
                selectedMonth = inputMonth,
                usePersianDigits = usePersianDigits,
                onSelect = { month ->
                    inputMonth = month
                    inputDay = safeDay.coerceAtMost(maxDayForCurrent(source, inputYear, month))
                    activePicker = null
                },
                onDismiss = { activePicker = null }
            )
        }

        DatePartPickerTarget.YEAR -> {
            val yearRange = when (source) {
                ConverterSource.SHAMSI -> minOf(1300, inputYear)..maxOf(1500, inputYear)
                ConverterSource.QAMARI -> minOf(1318, inputYear)..maxOf(1524, inputYear)
                ConverterSource.MILADI -> minOf(1921, inputYear)..maxOf(2121, inputYear)
            }
            YearSelectionDialog(
                years = yearRange.toList(),
                selectedYear = inputYear,
                usePersianDigits = usePersianDigits,
                onSelect = { year ->
                    inputYear = year
                    inputDay = safeDay.coerceAtMost(maxDayForCurrent(source, year, inputMonth))
                    activePicker = null
                },
                onDismiss = { activePicker = null }
            )
        }

        null -> Unit
    }
}

@Composable
private fun DatePartSelectorCard(
    label: String,
    valueText: String,
    subText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 84.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = subText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DaySelectionDialog(
    maxDay: Int,
    selectedDay: Int,
    usePersianDigits: Boolean,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val days = remember(maxDay) { (1..maxDay).toList() }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "انتخاب روز",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .testTag("converter_day_dialog_grid")
                ) {
                    items(days) { day ->
                        val isSelected = day == selectedDay
                        Surface(
                            onClick = { onSelect(day) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = if (isSelected) null
                            else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("converter_day_option_$day")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = PersianFormat.formatNumber(day, usePersianDigits),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("بستن")
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthSelectionDialog(
    monthNames: List<String>,
    selectedMonth: Int,
    usePersianDigits: Boolean,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val months = remember(monthNames) {
        monthNames.mapIndexed { index, name -> (index + 1) to name }
    }
    val listState = rememberLazyListState()
    LaunchedEffect(selectedMonth) {
        val targetIndex = (selectedMonth - 1).coerceIn(0, (months.size - 1).coerceAtLeast(0))
        listState.scrollToItem((targetIndex - 2).coerceAtLeast(0))
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "انتخاب ماه",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LazyColumn(
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .testTag("converter_month_dialog_list")
                ) {
                    items(months) { (number, name) ->
                        val isSelected = number == selectedMonth
                        Surface(
                            onClick = { onSelect(number) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("converter_month_option_$number")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${PersianFormat.formatNumber(number, usePersianDigits)} — $name",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                if (isSelected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "انتخاب‌شده",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("بستن")
                    }
                }
            }
        }
    }
}

@Composable
private fun YearSelectionDialog(
    years: List<Int>,
    selectedYear: Int,
    usePersianDigits: Boolean,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val gridState = rememberLazyGridState()
    LaunchedEffect(selectedYear, years) {
        val index = years.indexOf(selectedYear)
        if (index >= 0) {
            gridState.scrollToItem((index - 9).coerceAtLeast(0))
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "انتخاب سال",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .testTag("converter_year_dialog_grid")
                ) {
                    items(years) { year ->
                        val isSelected = year == selectedYear
                        Surface(
                            onClick = { onSelect(year) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = if (isSelected) null
                            else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("converter_year_option_$year")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = PersianFormat.formatNumber(year, usePersianDigits),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("بستن")
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultCalendarRow(
    icon: ImageVector,
    calendarLabel: String,
    namedDate: String,
    numericDate: String,
    accent: Color,
    isHighlighted: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = if (isHighlighted) 0.2f else 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = calendarLabel,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = namedDate,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Text(
                text = numericDate,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}
