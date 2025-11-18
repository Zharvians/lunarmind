package id.antasari.lunarmind.ui.calendar

import android.app.Application
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.antasari.lunarmind.data.DiaryEntry
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(
    onNavigate: (Int) -> Unit = {}
) {
    val app = LocalContext.current.applicationContext as Application
    val vm: CalendarViewModel = viewModel(factory = CalendarViewModel.provideFactory(app))
    val diaryByDate by vm.diaryByDate.collectAsStateWithLifecycle(initialValue = emptyMap())

    val today = remember { LocalDate.now() }
    var visibleMonth by remember { mutableStateOf(YearMonth.of(today.year, today.month.value)) }
    var selectedDate by remember { mutableStateOf(today) }

    fun goPrevMonth() {
        visibleMonth = visibleMonth.minusMonths(1)
        selectedDate = visibleMonth.atDay(1)
    }

    fun goNextMonth() {
        visibleMonth = visibleMonth.plusMonths(1)
        selectedDate = visibleMonth.atDay(1)
    }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val pagePadding = 16.dp
    val gridSpacing = 4.dp
    val cellHeight = 40.dp
    val portraitGridHeight = 220.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = pagePadding)
    ) {
        // Header Bulan
        MonthHeaderWithDayMonthYearPicker(
            visibleMonth = visibleMonth,
            selectedDate = selectedDate,
            onPick = { d -> selectedDate = d; visibleMonth = YearMonth.from(d) }
        )

        // Baris Hari
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gridSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
            ).forEach { dow ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        dow.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        val cells = remember(visibleMonth) { buildMonthCells(visibleMonth) }

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            verticalArrangement = Arrangement.spacedBy(gridSpacing),
            horizontalArrangement = Arrangement.spacedBy(gridSpacing),
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isLandscape) Modifier.weight(1f) else Modifier.height(portraitGridHeight)
                )
                .pointerInput(visibleMonth) {
                    var acc = 0f
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, drag -> acc += drag },
                        onDragEnd = {
                            val t = 60f
                            if (acc > t) goPrevMonth()
                            if (acc < -t) goNextMonth()
                            acc = 0f
                        }
                    )
                }
        ) {
            items(cells) { c ->
                DayCell(
                    date = c.date,
                    inCurrentMonth = c.inCurrentMonth,
                    selected = c.date == selectedDate,
                    hasDiary = diaryByDate[c.date]?.isNotEmpty() == true,
                    cellHeight = cellHeight,
                    onClick = { selectedDate = c.date; visibleMonth = YearMonth.from(c.date) }
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Divider(thickness = 1.dp, color = MaterialTheme.colorScheme.surfaceVariant)
        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isLandscape) Modifier.weight(1f) else Modifier)
        ) {
            DiaryListForDate(
                date = selectedDate,
                entries = diaryByDate[selectedDate]?.orEmpty() ?: emptyList(),
                onEdit = onNavigate,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/* ================== Header Bulan ================== */
@Composable
private fun MonthHeaderWithDayMonthYearPicker(
    visibleMonth: YearMonth,
    selectedDate: LocalDate,
    onPick: (LocalDate) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }
    val currentYear = LocalDate.now().year
    val monthName = visibleMonth.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ENGLISH) else it.toString() }
    val headerText =
        if (visibleMonth.year == currentYear) monthName else "$monthName ${visibleMonth.year}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { showPicker = true }
        ) {
            Text(
                text = headerText,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                fontSize = 19.sp
            )
            Spacer(Modifier.width(4.dp))
            Text(
                "▾",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.weight(1f))
    }

    if (showPicker) {
        DayMonthYearPickerDialog(
            initial = selectedDate,
            onDismiss = { showPicker = false },
            onConfirm = { picked ->
                onPick(picked)
                showPicker = false
            }
        )
    }
}

/* ================== Kalender ================== */
data class DayCellData(val date: LocalDate, val inCurrentMonth: Boolean)

private fun buildMonthCells(ym: YearMonth): List<DayCellData> {
    val first = ym.atDay(1)
    val sundayIndex = first.dayOfWeek.value % 7
    val start = first.minusDays(sundayIndex.toLong())
    return (0 until 42).map { i ->
        val d = start.plusDays(i.toLong())
        DayCellData(d, d.month == ym.month)
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    inCurrentMonth: Boolean,
    selected: Boolean,
    hasDiary: Boolean,
    cellHeight: Dp,
    onClick: () -> Unit
) {
    val onPrimary = MaterialTheme.colorScheme.primary
    val onPrimaryVariant = MaterialTheme.colorScheme.onPrimaryContainer
    val textColor =
        if (inCurrentMonth) MaterialTheme.colorScheme.onSurface
        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(cellHeight)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .padding(top = 1.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(onPrimary)
            ) {
                Text(
                    text = date.dayOfMonth.toString(),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    color = onPrimaryVariant,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            Text(
                text = date.dayOfMonth.toString(),
                modifier = Modifier.padding(top = 2.dp),
                color = textColor,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center
            )
        }

        if (hasDiary) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .align(Alignment.BottomCenter)
                    .offset(y = (-6).dp)
                    .clip(CircleShape)
                    .background(if (selected) onPrimary else MaterialTheme.colorScheme.primary)
            )
        }
    }
}

/* ================== List Diary ================== */
@Composable
private fun DiaryListForDate(
    date: LocalDate,
    entries: List<DiaryEntry>,
    onEdit: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(64.dp)
        ) {
            Text(date.dayOfMonth.toString(), style = MaterialTheme.typography.headlineSmall)
            Text(
                date.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                date.year.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            if (entries.isEmpty()) {
                val label = date.format(DateTimeFormatter.ofPattern("d MMM"))
                Text(
                    "No diary on $label",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(entries) { e -> DiaryCardItem(e, onEdit) }
                }
            }
        }
    }
}

@Composable
private fun DiaryCardItem(
    e: DiaryEntry,
    onEdit: (Int) -> Unit
) {
    val timeFormatted = Instant.ofEpochMilli(e.timestamp)
        .atZone(ZoneId.systemDefault())
        .toLocalTime()
        .format(DateTimeFormatter.ofPattern("h:mm a"))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onEdit(e.id) }
            .padding(start = 12.dp, top = 0.dp, end = 12.dp, bottom = 12.dp)
    ) {
        Text(
            timeFormatted,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            e.title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 2.dp)
        )

        if (!e.content.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                e.content,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/* ================== Picker Dialog ================== */
@Composable
private fun DayMonthYearPickerDialog(
    initial: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    var pickedYear by remember { mutableStateOf(initial.year) }
    var pickedMonth by remember { mutableStateOf(initial.month.value) }
    var pickedDay by remember { mutableStateOf(initial.dayOfMonth) }

    fun clampDay() {
        val max = YearMonth.of(pickedYear, pickedMonth).lengthOfMonth()
        if (pickedDay > max) pickedDay = max
        if (pickedDay < 1) pickedDay = 1
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                clampDay()
                onConfirm(LocalDate.of(pickedYear, pickedMonth, pickedDay))
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Select date") },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Day Picker
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.widthIn(min = 64.dp)
                ) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "▲",
                        fontSize = 18.sp,
                        modifier = Modifier.clickable { pickedDay += 1; clampDay() })
                    Spacer(Modifier.height(4.dp))
                    Text(pickedDay.toString(), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "▼",
                        fontSize = 18.sp,
                        modifier = Modifier.clickable { pickedDay -= 1; clampDay() })
                    Spacer(Modifier.height(16.dp))
                }

                // Month Picker
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.widthIn(min = 72.dp)
                ) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "▲",
                        fontSize = 18.sp,
                        modifier = Modifier.clickable {
                            pickedMonth = (pickedMonth % 12) + 1; clampDay()
                        })
                    Spacer(Modifier.height(4.dp))
                    Text(
                        Month.of(pickedMonth).getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "▼",
                        fontSize = 18.sp,
                        modifier = Modifier.clickable {
                            pickedMonth = if (pickedMonth == 1) 12 else pickedMonth - 1; clampDay()
                        })
                    Spacer(Modifier.height(16.dp))
                }

                // Year Picker
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.widthIn(min = 84.dp)
                ) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "▲",
                        fontSize = 18.sp,
                        modifier = Modifier.clickable { pickedYear += 1; clampDay() })
                    Spacer(Modifier.height(4.dp))
                    Text(pickedYear.toString(), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "▼",
                        fontSize = 18.sp,
                        modifier = Modifier.clickable { pickedYear -= 1; clampDay() })
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    )
}
