package com.wateri.core.notifications

import com.google.common.truth.Truth.assertThat
import com.wateri.core.notifications.notification.QuickLogLabels
import org.junit.Test

class QuickLogLabelsTest {
    private fun cup(id: Long, volume: String, name: String) = QuickLogLabels.Cup(id, volume, name, "$volume $name")

    private fun labels(vararg cups: QuickLogLabels.Cup) = QuickLogLabels.of(cups.toList()).map { it.label }

    @Test
    fun `distinct volumes show the volume alone`() {
        assertThat(labels(cup(1, "250 ml", "Water"), cup(2, "180 ml", "Tea"), cup(3, "420 ml", "Smoothie")))
            .containsExactly("250 ml", "180 ml", "420 ml").inOrder()
    }

    @Test
    fun `shared volumes add the first word of the name`() {
        assertThat(labels(cup(1, "250 ml", "Water"), cup(2, "250 ml", "Green tea")))
            .containsExactly("250 ml Water", "250 ml Green").inOrder()
    }

    @Test
    fun `labels never exceed twelve characters`() {
        val result = labels(cup(1, "1,000 ml", "Smoothie"), cup(2, "1,000 ml", "Water"), cup(3, "33.8 fl oz", "Big"))
        assertThat(result).containsExactly("1,000 ml Smo", "1,000 ml Wat", "33.8 fl oz B").inOrder()
        assertThat(result.all { it.length <= QuickLogLabels.MAX_LABEL_LENGTH }).isTrue()
    }

    @Test
    fun `a volume with no room for a name stays alone`() {
        assertThat(labels(cup(1, "1,000.5 fl oz", "Jug"), cup(2, "1,000.5 fl oz", "Jug"))).containsExactly(
            "1,000.5 fl oz",
            "1,000.5 fl oz",
        )
    }

    @Test
    fun `full text is kept as the description`() {
        val action = QuickLogLabels.of(listOf(cup(7, "250 ml", "Water"))).single()
        assertThat(action.cupId).isEqualTo(7)
        assertThat(action.description).isEqualTo("250 ml Water")
    }
}
