package com.wateri.app.shortcuts

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ShortcutIntentsTest {
    private val token = "install-secret"

    private fun parse(action: String?, cupId: Long, sent: String? = token) =
        ShortcutIntents.parse(action, cupId, sent, token)

    @Test
    fun `a cup shortcut asks to log that cup`() {
        assertThat(parse(ShortcutIntents.ACTION_LOG_CUP, 3L)).isEqualTo(ShortcutRequest.LogCup(3L))
    }

    @Test
    fun `a cup shortcut without a valid id is ignored`() {
        assertThat(parse(ShortcutIntents.ACTION_LOG_CUP, -1L)).isNull()
        assertThat(parse(ShortcutIntents.ACTION_LOG_CUP, 0L)).isNull()
    }

    @Test
    fun `a log request without our token is ignored`() {
        assertThat(parse(ShortcutIntents.ACTION_LOG_CUP, 3L, sent = null)).isNull()
        assertThat(parse(ShortcutIntents.ACTION_LOG_CUP, 3L, sent = "guess")).isNull()
    }

    @Test
    fun `the static shortcut opens Other Drinks without a token`() {
        assertThat(
            parse(ShortcutIntents.ACTION_OTHER_DRINKS, -1L, sent = null),
        ).isEqualTo(ShortcutRequest.OpenOtherDrinks)
    }

    @Test
    fun `ordinary launches are not shortcuts`() {
        assertThat(parse("android.intent.action.MAIN", 3L)).isNull()
        assertThat(parse(null, 3L)).isNull()
    }
}
