package com.wateri.core.notifications.alarm

/**
 * ROMs whose power managers kill or freeze background apps and hold their alarms even with the exact-alarm grant
 * (dontkillmyapp.com), but still deliver `setAlarmClock` alarms on time. With `AlarmClockMode.AUTO` (the default)
 * only these arm reminders as alarm clocks; everywhere else they are plain exact alarms.
 *
 * Transsion (Infinix, Tecno, itel) is deliberately not here because an application id containing "alarm" already makes XOS / HiOS Hiber release our
 * plain exact alarms on time (research/OEM_FREEZING.md, research/screens/phone/s14/REPORT.md). Samsung and
 * stock-like ROMs are not here either; users on any phone can still choose `AlarmClockMode.ALWAYS`.
 */
object AlarmClockOems {
    /** Lower-case substrings of `Build.MANUFACTURER` / `Build.BRAND`. */
    val KEYWORDS: List<String> = listOf(
        // MIUI / HyperOS: battery saver and "autostart" off by default kill the process and drop its alarms.
        "xiaomi",
        "redmi",
        "poco",
        // EMUI / MagicOS: PowerGenie and "App launch" stop apps that are not manually managed.
        "huawei",
        "honor",
        // ColorOS / realme UI / OxygenOS 12+: "Battery optimisation" and auto-launch restrictions freeze apps.
        "oppo",
        "realme",
        "oneplus",
        // Funtouch OS / OriginOS: background power management freezes apps without "High background power usage".
        "vivo",
        "iqoo",
    )

    fun matches(manufacturer: String?, brand: String?): Boolean =
        listOfNotNull(manufacturer, brand).map { it.lowercase() }.any { name -> KEYWORDS.any { it in name } }
}
