package com.paulfvt.liftapp.core.domain

import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow

private const val MAX_WAIT_MILLIS = 60_000L

// Jour affiché par l'horloge du téléphone, réémis quand il change. L'attente est coupée en minutes au lieu de viser
// minuit d'un coup : delay ne compte pas le temps de veille du téléphone, et le fuseau peut changer en route.
fun currentDay(clock: Clock, zone: () -> ZoneId = ZoneId::systemDefault): Flow<LocalDate> = flow {
    while (true) {
        val now = clock.instant().atZone(zone())
        val today = now.toLocalDate()
        emit(today)
        val untilMidnight = Duration.between(now, today.plusDays(1).atStartOfDay(now.zone)).toMillis()
        delay(untilMidnight.coerceIn(1, MAX_WAIT_MILLIS))
    }
}.distinctUntilChanged()
