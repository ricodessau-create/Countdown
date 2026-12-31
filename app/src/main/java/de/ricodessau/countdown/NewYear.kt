package de.ricodessau.countdown

import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

/** Alles, was die Anzeige zu einem Zeitpunkt wissen muss. */
data class NewYear(
    val currentYear: Int,
    /** Verbleibende Sekunden, aufgerundet: 0 erst genau um Mitternacht. */
    val secondsLeft: Long,
    /** Kalendertage bis zum nächsten 1. Januar. */
    val daysLeft: Long,
    val isNewYearsDay: Boolean,
    /** Feuerwerk in der ersten Stunde des Jahres. */
    val isParty: Boolean,
) {
    val nextYear get() = currentYear + 1

    companion object {
        fun at(now: ZonedDateTime): NewYear {
            val target = LocalDate.of(now.year + 1, 1, 1)
            val millis = Duration.between(now, target.atStartOfDay(now.zone)).toMillis()
            val firstDay = now.dayOfYear == 1
            return NewYear(
                currentYear = now.year,
                secondsLeft = (millis + 999) / 1000,
                daysLeft = ChronoUnit.DAYS.between(now.toLocalDate(), target),
                isNewYearsDay = firstDay,
                isParty = firstDay && now.hour == 0,
            )
        }
    }
}
