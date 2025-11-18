package id.antasari.lunarmind.ui.extrascreen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.antasari.lunarmind.data.DiaryEntry
import id.antasari.lunarmind.data.DiaryRepository
import id.antasari.lunarmind.data.MindaDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt


/* ===================== Helper tanggal & mood ===================== */

private val dateHeaderFormatter = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy")

private fun formatDateHeader(date: LocalDate): String = date.format(dateHeaderFormatter)

private fun calcCurrentStreak(dates: Set<LocalDate>): Int {
    if (dates.isEmpty()) return 0
    var streak = 0
    var cursor = LocalDate.now()
    while (cursor in dates) {
        streak++
        cursor = cursor.minusDays(1)
    }
    return streak
}

private fun calcLongestStreak(dates: Set<LocalDate>): Int {
    if (dates.isEmpty()) return 0
    val sorted = dates.sorted()
    var best = 1
    var run = 1
    for (i in 1 until sorted.size) {
        if (sorted[i] == sorted[i - 1].plusDays(1)) {
            run++
        } else {
            best = maxOf(best, run)
            run = 1
        }
    }
    return maxOf(best, run)
}

@Composable
private fun moodColor(mood: String): Color = when (mood.lowercase()) {
    "happy" -> Color(0xFFF4CA50)
    "calm" -> Color(0xFF42A5F5)
    "sad" -> Color(0xFFEF5350)
    "angry" -> Color(0xFFF70404)
    "tired" -> Color(0xFFAB47BC)
    "cool" -> Color(0xFF26A69A)
    else -> MaterialTheme.colorScheme.primary
}

@Composable
private fun moodLabel(mood: String): String = when (mood.lowercase()) {
    "happy" -> "Happy"
    "calm" -> "Calm"
    "sad" -> "Sad"
    "angry" -> "Angry"
    "tired" -> "Tired"
    "cool" -> "Cool"
    else -> mood
}

/* ===================== CALENDAR (Screen 6) ===================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen() {
    val context = LocalContext.current
    val db = remember { MindaDatabase.getInstance(context) }
    val repo = remember { DiaryRepository(db.diaryDao()) }

    var groupedEntries by remember { mutableStateOf<Map<LocalDate, List<DiaryEntry>>>(emptyMap()) }

    LaunchedEffect(key1 = Unit) {
        val allEntries: List<DiaryEntry> = withContext(Dispatchers.IO) {
            repo.allEntries()
        }

        val result = allEntries
            .groupBy { entry -> entry.date }
            .toSortedMap { d1, d2 -> d2.compareTo(d1) }

        groupedEntries = result

    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Calendar",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors()
            )
        }
    ) { innerPadding ->
        if (groupedEntries.isEmpty()) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No entries yet.",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Your calendar will light up as you start journaling.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            val dateGroups = groupedEntries.entries.toList()

            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                dateGroups.forEach { entry ->
                    val date = entry.key
                    val entriesOnDate = entry.value

                    item(key = "header-$date") {
                        Text(
                            text = formatDateHeader(date),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }

                    items(
                        items = entriesOnDate,
                        key = { it.id }
                    ) { entry ->
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = "${entry.mood} ${entry.title}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = entry.content.take(80),
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

/* ===================== INSIGHTS (Screen 7) ===================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(onTryTemplates: () -> Unit) {
    val context = LocalContext.current
    val db = remember { MindaDatabase.getInstance(context) }
    val repo = remember { DiaryRepository(db.diaryDao()) }

    var entries by remember { mutableStateOf<List<DiaryEntry>>(emptyList()) }
    LaunchedEffect(Unit) {
        entries = withContext(Dispatchers.IO) { repo.allEntries() }
    }

    val totalEntries = entries.size
    val distinctMoods = entries.map { it.mood }.toSet().size

    val datesSet = remember(entries) { entries.map { it.date }.toSet() }
    val currentStreak = remember(datesSet) { calcCurrentStreak(datesSet) }
    val longestStreak = remember(datesSet) { calcLongestStreak(datesSet) }

    val moodCounts = remember(entries) {
        entries.groupBy { it.mood }
            .mapValues { it.value.size } // Map<String, Int>
    }

    val totalForPercent = moodCounts.values.sum().coerceAtLeast(1)

    val trendData = remember(moodCounts) {
        moodCounts.entries
            .sortedBy { it.key }
            .map { (mood, count) ->
                mood to (count.toFloat() / totalForPercent.toFloat())
            }
    }


    val today = LocalDate.now()
    val last7 = remember(entries) { (0..6).map { today.minusDays((6 - it).toLong()) } }
    val hasEntryOn = remember(entries) { last7.associateWith { it in datesSet } }

    @Composable
    fun BorderedCard(content: @Composable ColumnScope.() -> Unit) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    0.8.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    RoundedCornerShape(20.dp)
                ),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            content = content
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Insights",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors()
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                BorderedCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SummaryColumn(number = totalEntries, label = "Entries")
                        SummaryColumn(number = distinctMoods, label = "Moods")
                        SummaryColumn(number = currentStreak, label = "Streak")
                    }
                }
            }

            item {
                BorderedCard {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = "Diary Streak",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            last7.forEach { d ->
                                DayCheck(
                                    date = d,
                                    checked = hasEntryOn[d] == true,
                                    size = 34.dp
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "🔥 Longest chain: ",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = longestStreak.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "No ideas to write about?",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Try out the writing templates!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(
                            onClick = onTryTemplates,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Try it")
                        }
                    }
                }
            }

            item {
                BorderedCard {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            text = "Trends",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                        if (trendData.isEmpty()) {
                            Text(
                                text = "No mood data yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val donutCols = trendData.map { (mood, _) -> moodColor(mood) }
                                    DonutChart(
                                        fractions = trendData.map { it.second },
                                        colors = donutCols,
                                        size = 92.dp,
                                        thickness = 22.dp
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val donutCols = trendData.map { (mood, _) -> moodColor(mood) }
                                    trendData.forEachIndexed { idx, (mood, frac) ->
                                        LegendRowTight(
                                            dotColor = donutCols[idx],
                                            label = moodLabel(mood),
                                            percent = (frac * 100f)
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
}

/* ===================== SETTINGS (Screen 8) ===================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(userName: String?) {
    val displayName = userName ?: "Anonymous"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors()
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // PERSONAL
            item { SectionHeader("PERSONAL") }
            item { SettingsItem(Icons.Filled.Person, "Your name") }
            item { SettingsItem(Icons.Filled.Lock, "Password (PIN)") }
            item { SettingsItem(Icons.Filled.Palette, "Themes") }

            // MY DATA
            item { SectionHeader("MY DATA") }
            item { SettingsItem(Icons.Filled.Cloud, "Backup & Restore") }
            item { SettingsItem(Icons.Filled.Delete, "Delete app data") }

            // REMINDERS
            item { SectionHeader("REMINDERS") }
            item { SettingsItem(Icons.Filled.Notifications, "Daily logging reminder") }

            // OTHER
            item { SectionHeader("OTHER") }
            item { SettingsItem(Icons.Filled.Share, "Share with friends") }
            item { SettingsItem(Icons.Filled.Help, "Help and Feedback") }
            item { SettingsItem(Icons.Filled.Star, "Rate app") }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        ),
        modifier = Modifier.padding(vertical = 6.dp)
    )
}

@Composable
private fun SettingsItem(
    leading: ImageVector,
    label: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 0.8.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = leading,
            contentDescription = null,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Icon(
            Icons.Filled.ChevronRight,
            contentDescription = "next"
        )
    }
}


@Composable
private fun SummaryColumn(number: Int, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.widthIn(min = 90.dp)
    ) {
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DayCheck(date: LocalDate, checked: Boolean, size: Dp) {
    val monthFmt = remember { DateTimeFormatter.ofPattern("MMM") }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (checked) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "checked",
                    tint = Color.White
                )
            } else {
                Text(
                    text = "-",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(text = "${date.dayOfMonth}", style = MaterialTheme.typography.bodySmall)
        Text(
            text = date.format(monthFmt),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DonutChart(
    fractions: List<Float>,
    colors: List<Color>,
    size: Dp,
    thickness: Dp
) {
    val normalized = fractions.ifEmpty { listOf(1f) }
    val total = normalized.sum()
    val parts = normalized.map { it / total }
    val fallbackColor = MaterialTheme.colorScheme.primary
    Canvas(modifier = Modifier.size(size)) {
        var start = -90f
        parts.forEachIndexed { idx, p ->
            drawArc(
                color = colors.getOrElse(idx) { fallbackColor },
                startAngle = start,
                sweepAngle = p * 360f,
                useCenter = false,
                style = Stroke(width = thickness.toPx(), cap = StrokeCap.Round)
            )
            start += p * 360f
        }
    }
}

@Composable
private fun LegendRowTight(dotColor: Color, label: String, percent: Float) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${percent.roundToInt()}%",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


