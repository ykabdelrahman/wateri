package com.wateri.app.shortcuts

import android.content.Context
import android.content.Intent
import com.wateri.MainActivity

/** What a launcher shortcut asked for. */
sealed interface ShortcutRequest {
    data class LogCup(val cupId: Long) : ShortcutRequest

    data object OpenOtherDrinks : ShortcutRequest
}

/** Builds and parses the intents behind Wateri's launcher shortcuts (both target [MainActivity]). */
object ShortcutIntents {
    const val ACTION_LOG_CUP = "com.wateri.action.SHORTCUT_LOG_CUP"

    /** The "Log a drink" shortcut (Other drinks sheet). */
    const val ACTION_OTHER_DRINKS = "com.wateri.action.SHORTCUT_OTHER_DRINKS"
    const val EXTRA_CUP_ID = "com.wateri.extra.CUP_ID"
    const val EXTRA_TOKEN = "com.wateri.extra.SHORTCUT_TOKEN"
    private const val NO_CUP = -1L

    fun logCup(context: Context, cupId: Long, token: String): Intent = Intent(ACTION_LOG_CUP)
        .setClass(context, MainActivity::class.java)
        .putExtra(EXTRA_CUP_ID, cupId)
        .putExtra(EXTRA_TOKEN, token)

    fun otherDrinks(context: Context): Intent = Intent(ACTION_OTHER_DRINKS).setClass(context, MainActivity::class.java)

    /** [expectedToken] is read from disk, so an ordinary launch (any other action) never asks for it. */
    fun parse(intent: Intent?, expectedToken: () -> String): ShortcutRequest? = intent?.let {
        val token = if (it.action == ACTION_LOG_CUP) expectedToken() else ""
        parse(it.action, it.getLongExtra(EXTRA_CUP_ID, NO_CUP), it.getStringExtra(EXTRA_TOKEN), token)
    }

    /**
     * Pure core of [parse]: unknown actions, invalid cup ids and log requests without our [expectedToken] yield null
     * (MainActivity is exported, so other apps can send these actions). Opening Other Drinks changes no data.
     */
    fun parse(action: String?, cupId: Long, token: String?, expectedToken: String): ShortcutRequest? = when (action) {
        ACTION_LOG_CUP -> if (cupId > 0 && token == expectedToken) ShortcutRequest.LogCup(cupId) else null
        ACTION_OTHER_DRINKS -> ShortcutRequest.OpenOtherDrinks
        else -> null
    }
}
