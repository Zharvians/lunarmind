package id.antasari.lunarmind.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Entity(tableName = "diary_entries")
data class DiaryEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String, // ex: "Gratitude Journal"
    val content: String, // ex: "What am I thankful for today? ..."
    val mood: String, // ex: "Happy", "Sad"
    val timestamp: Long // System.currentTimeMillis()
) {
    // helper buat dapetin tanggal dari timestamp
    val date: LocalDate
        get() = Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
}
