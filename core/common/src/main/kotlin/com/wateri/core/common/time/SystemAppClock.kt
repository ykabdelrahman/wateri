package com.wateri.core.common.time

import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

/** Wall clock in the device's current time zone (re-read on every call, so zone changes apply). */
class SystemAppClock @Inject constructor() : AppClock {
    override fun now(): Instant = Instant.now()

    override fun zone(): ZoneId = ZoneId.systemDefault()
}
