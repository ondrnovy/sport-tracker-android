package com.ondrnovy.sporttracker.core.ui.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.time.Duration

private val dateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

/** "1 h 30 min", "45 min", "30 s" – compact, human-friendly duration. */
fun Duration.formatHuman(): String {
    if (this <= Duration.ZERO) return "0 min"
    return toComponents { hours, minutes, seconds, _ ->
        buildList {
            if (hours > 0) add("${hours} h")
            if (minutes > 0) add("${minutes} min")
            if (seconds > 0 && hours == 0L) add("${seconds} s")
        }.joinToString(" ").ifEmpty { "0 min" }
    }
}

/**
 * The activity date is stored as the UTC-midnight epoch millis of the chosen day – the
 * same convention Material's date picker uses – so it is converted back with [ZoneOffset.UTC]
 * to recover the exact calendar day the user selected, regardless of their time zone.
 */
fun Long.toActivityLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

/** Localised date, e.g. "11 Jun 2026" – used in the date field. */
fun Long.formatAsDate(): String = toActivityLocalDate().format(dateFormatter)

/** Section label for grouping: "Today", "Yesterday" or a localised date. */
fun LocalDate.asDateHeaderLabel(): String = when (this) {
    LocalDate.now() -> "Today"
    LocalDate.now().minusDays(1) -> "Yesterday"
    else -> format(dateFormatter)
}

/** UTC-midnight millis of the current local day – the default for a new activity. */
fun todayUtcMillis(): Long =
    LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
