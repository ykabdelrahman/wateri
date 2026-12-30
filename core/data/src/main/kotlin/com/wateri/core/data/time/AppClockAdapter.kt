package com.wateri.core.data.time

import com.wateri.core.common.time.AppClock
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

/**
 * Exposes [AppClock] as the `java.time.Clock` that pure domain code takes. Without [fixedZone] the zone is
 * re-read from [AppClock] on every call, so device time-zone changes apply immediately.
 */
class AppClockAdapter(private val appClock: AppClock, private val fixedZone: ZoneId? = null) : Clock() {
    override fun getZone(): ZoneId = fixedZone ?: appClock.zone()

    override fun withZone(zone: ZoneId): Clock = AppClockAdapter(appClock, zone)

    override fun instant(): Instant = appClock.now()
}
