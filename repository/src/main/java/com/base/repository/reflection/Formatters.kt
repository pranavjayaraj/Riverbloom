package com.base.repository.reflection

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Deterministic formatting shared by the reflection engines — facts, not interpretation. */
object Formatters {

    /** Minutes → "4h 41m" / "22m". */
    fun duration(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }

    /** "00:41" → "12:41 am". */
    fun clock12(hhmm: String): String = runCatching {
        LocalTime.parse(hhmm, DateTimeFormatter.ofPattern("HH:mm"))
            .format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))
            .replace("AM", "am").replace("PM", "pm")
    }.getOrDefault(hhmm)

    /** ISO date → "TUESDAY, JULY 7". */
    fun dateLabel(iso: String): String = runCatching {
        LocalDate.parse(iso)
            .format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.ENGLISH))
            .uppercase(Locale.ENGLISH)
    }.getOrDefault(iso.uppercase(Locale.ENGLISH))
}
