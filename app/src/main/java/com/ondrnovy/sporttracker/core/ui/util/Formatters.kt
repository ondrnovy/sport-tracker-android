package com.ondrnovy.sporttracker.core.ui.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.time.Duration

private val dateTimeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)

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

/** Epoch millis formatted in the device's locale and time zone. */
fun Long.formatAsDateTime(): String =
    Instant.ofEpochMilli(this)
        .atZone(ZoneId.systemDefault())
        .format(dateTimeFormatter)
