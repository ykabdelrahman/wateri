package com.wateri.core.notifications

import androidx.core.graphics.createBitmap
import com.wateri.core.notifications.notification.ReminderSticker

internal val testSticker = ReminderSticker { _, side -> createBitmap(side, side) }
