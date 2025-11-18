package id.antasari.lunarmind.util

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toLocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// Convert timestamp (Long) -> LocalDate
fun Long.toLocalDate(): LocalDate {
    return Instant.fromEpochMilliseconds(this)
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date
}

// Format LocalDate -> "Senin, 20 Nov 2025"
fun formatDateHeader(date: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern(
        "EEEE, dd MMM yyyy",
        Locale.getDefault()
    )
    return date.toJavaLocalDate().format(formatter)
}

fun formatTimestamp(timestamp: Long): String {
    val date = Instant.fromEpochMilliseconds(timestamp)
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date
    return formatDateHeader(date)
}