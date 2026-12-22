package com.paulfvt.liftapp.core.domain

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CurrentDayTest {
    private val paris = ZoneId.of("Europe/Paris")
    private val december22 = LocalDate.of(2026, 12, 22)

    // Horloge qui suit le temps virtuel du test ; asleepMillis : temps passé en veille, que delay ne voit pas.
    private class VirtualClock(private val scope: TestScope, private val start: Instant) : Clock() {
        var asleepMillis = 0L

        override fun instant(): Instant = start.plusMillis(scope.currentTime + asleepMillis)
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = this
    }

    private fun TestScope.collectDays(clock: Clock, zone: () -> ZoneId): List<LocalDate> {
        val days = mutableListOf<LocalDate>()
        backgroundScope.launch { currentDay(clock, zone).toList(days) }
        runCurrent()
        return days
    }

    @Test
    fun `le jour change a minuit heure du telephone`() = runTest {
        // 22 h 59 min 30 s UTC : 23 h 59 min 30 s à Paris.
        val days = collectDays(VirtualClock(this, Instant.parse("2026-12-22T22:59:30Z"))) { paris }
        advanceTimeBy(29_999)
        assertEquals(listOf(december22), days)
        advanceTimeBy(2)
        assertEquals(listOf(december22, december22.plusDays(1)), days)
    }

    @Test
    fun `le meme jour n'est emis qu'une fois`() = runTest {
        val days = collectDays(VirtualClock(this, Instant.parse("2026-12-22T08:00:00Z"))) { paris }
        advanceTimeBy(3_600_000)
        assertEquals(listOf(december22), days)
    }

    @Test
    fun `une nuit en veille est rattrapee en une minute au plus`() = runTest {
        val clock = VirtualClock(this, Instant.parse("2026-12-22T20:00:00Z"))
        val days = collectDays(clock) { paris }
        clock.asleepMillis = 10 * 3_600_000L
        advanceTimeBy(60_001)
        assertEquals(listOf(december22, december22.plusDays(1)), days)
    }

    @Test
    fun `un changement de fuseau change le jour`() = runTest {
        var zone: ZoneId = paris
        val days = collectDays(VirtualClock(this, Instant.parse("2026-12-22T20:00:00Z"))) { zone }
        zone = ZoneId.of("Asia/Tokyo")
        advanceTimeBy(60_001)
        assertEquals(listOf(december22, december22.plusDays(1)), days)
    }
}
