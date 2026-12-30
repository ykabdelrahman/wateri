package com.wateri.core.domain.testing

import java.time.Clock
import java.time.Instant
import java.time.ZoneId

/** A settable [Clock] in [TEST_ZONE]. */
class TestClock(var now: Instant = instantAt("2026-10-21T12:00")) : Clock() {
    override fun getZone(): ZoneId = TEST_ZONE

    override fun withZone(zone: ZoneId?): Clock = this

    override fun instant(): Instant = now
}
