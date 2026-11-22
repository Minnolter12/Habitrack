package com.minnolter.habitrack

import com.minnolter.habitrack.domain.model.PracticeSession
import com.minnolter.habitrack.domain.model.TimeRange
import com.minnolter.habitrack.util.DateRangeProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class BaselineHoursTest {

    private val dateRangeProvider = DateRangeProvider(ZoneId.of("UTC"))

    private fun PracticeSession.isBaseline(): Boolean =
        (timestamp == Instant.EPOCH) || (note != null && note.startsWith("Historical baseline", ignoreCase = true))

    @Test
    fun baselineSession_excludedFromNonLifetimeRanges() {
        val now = Instant.now()
        val baselineSession = PracticeSession(
            id = 1L,
            habitId = 100L,
            durationMinutes = 6000, // 100 hours initial baseline
            timestamp = Instant.EPOCH,
            note = "Historical baseline foundation"
        )
        val userSessionToday = PracticeSession(
            id = 2L,
            habitId = 100L,
            durationMinutes = 60, // 1 hour logged today
            timestamp = now,
            note = "Logged practice"
        )

        val allSessions = listOf(baselineSession, userSessionToday)
        val userSessionsOnly = allSessions.filter { !it.isBaseline() }

        // Lifetime range should sum all sessions including baseline
        val lifetimeMinutes = allSessions.sumOf { it.durationMinutes }
        assertEquals(6060, lifetimeMinutes)

        // Year/Month/Week/Today range should only calculate from user sessions
        val yearBounds = dateRangeProvider.boundsFor(TimeRange.YEAR, now)
        val yearMinutes = userSessionsOnly.filter {
            it.timestamp.toEpochMilli() in yearBounds.startEpochMillis..yearBounds.endEpochMillis
        }.sumOf { it.durationMinutes }

        assertEquals(60, yearMinutes)
    }
}
