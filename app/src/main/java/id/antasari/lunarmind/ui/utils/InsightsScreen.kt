package id.antasari.lunarmind.util

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.antasari.lunarmind.data.DiaryEntry
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

// ============================================================================
//  ████  INSIGHT UTILS — semua logika insight dalam 1 object
// ============================================================================

object InsightUtils {

    // --- 1. Total tulisan hari ini ---
    fun entriesToday(entries: List<DiaryEntry>): Int {
        val today = LocalDate.now()
        return entries.count { it.date == today }
    }

    // --- 2. Mood paling sering ---
    fun mostCommonMood(entries: List<DiaryEntry>): String? {
        if (entries.isEmpty()) return null
        return entries
            .groupingBy { it.mood }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key
    }

    // --- 3. Hari tersibuk menulis ---
    fun busiestDayOfWeek(entries: List<DiaryEntry>): String? {
        if (entries.isEmpty()) return null

        val locale = Locale("id", "ID")

        return entries
            .groupingBy { it.date.dayOfWeek }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key
            ?.getDisplayName(TextStyle.FULL, locale)
    }

    // --- 4. Rata-rata tulisan per hari ---
    fun averageEntriesPerDay(entries: List<DiaryEntry>): Double {
        if (entries.isEmpty()) return 0.0

        val uniqueDays = entries.map { it.date }.toSet().size
        return entries.size.toDouble() / uniqueDays
    }

    // --- 5. Ringkasan Insight untuk UI ---
    fun insightSummary(entries: List<DiaryEntry>): List<String> {
        val today = entriesToday(entries)
        val busiest = busiestDayOfWeek(entries)
        val mood = mostCommonMood(entries)
        val avg = averageEntriesPerDay(entries)

        val list = mutableListOf<String>()

        // Insight 1
        if (today > 0) {
            list.add("Hari ini kamu menulis $today kali.")
        } else {
            list.add("Belum ada tulisan hari ini. Yuk tulis sesuatu ✨")
        }

        // Insight 2
        busiest?.let {
            list.add("Hari paling produktifmu: $it.")
        }

        // Insight 3
        mood?.let {
            list.add("Mood yang paling sering muncul: $it.")
        }

        // Insight 4
        if (avg > 0) {
            list.add("Rata-rata menulis: ${"%.1f".format(avg)} kali/hari.")
        }

        return list
    }
}


// ============================================================================
//  ████  INSIGHT CARD UI — Tampilan mirip referensi (tapi isi dinamis)
// ============================================================================

@Composable
fun InsightCard(
    entries: List<DiaryEntry>,
    modifier: Modifier = Modifier
) {
    val insights = InsightUtils.insightSummary(entries)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(20.dp)
    ) {
        Text(
            text = "Insight Hari Ini",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(12.dp))

        insights.forEach {
            InsightItem(text = it)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun InsightItem(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
