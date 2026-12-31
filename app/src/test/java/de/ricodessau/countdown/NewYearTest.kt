package de.ricodessau.countdown

import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NewYearTest {
    private fun at(y: Int, mo: Int, d: Int, h: Int, mi: Int, s: Int, ms: Int = 0) =
        NewYear.at(ZonedDateTime.of(y, mo, d, h, mi, s, ms * 1_000_000, ZoneId.of("Europe/Berlin")))

    @Test fun letzteSekunde() {
        val s = at(2027, 12, 31, 23, 59, 59, 500)
        assertEquals(1, s.secondsLeft)
        assertEquals(1, s.daysLeft)
        assertFalse(s.isNewYearsDay)
    }

    @Test fun mitternachtStartetFeierUndNeuenCountdown() {
        val s = at(2028, 1, 1, 0, 0, 0)
        assertTrue(s.isParty)
        assertEquals(2028, s.currentYear)
        assertEquals(366, s.daysLeft) // Schaltjahr
        assertEquals(366L * 86400, s.secondsLeft)
    }

    @Test fun feuerwerkEndetNachEinerStunde() {
        val s = at(2027, 1, 1, 1, 0, 0)
        assertTrue(s.isNewYearsDay)
        assertFalse(s.isParty)
        assertFalse(at(2027, 1, 2, 0, 0, 0).isNewYearsDay)
    }
}
