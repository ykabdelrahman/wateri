package com.wateri.core.notifications.notification

/**
 * Short quick-log button labels: notification actions truncate long text (~8 chars per button on a 720 px phone
 * with three buttons). When the cups' volumes differ the volume alone ("250 ml") tells them apart; otherwise the
 * first word of the cup name is added and the whole label is capped at [MAX_LABEL_LENGTH] characters.
 */
object QuickLogLabels {
    const val MAX_LABEL_LENGTH = 12

    /** One cup: its id, formatted volume ("250 ml") and the full "250 ml Water" text. */
    data class Cup(val id: Long, val volume: String, val name: String, val fullText: String)

    fun of(cups: List<Cup>): List<QuickLogAction> {
        val distinctVolumes = cups.map { it.volume }.distinct().size == cups.size
        return cups.map { cup ->
            val label = if (distinctVolumes) cup.volume else withName(cup.volume, cup.name)
            QuickLogAction(cupId = cup.id, label = label, description = cup.fullText)
        }
    }

    private fun withName(volume: String, name: String): String {
        val word = name.trim().substringBefore(' ')
        val room = MAX_LABEL_LENGTH - volume.length - 1
        return if (word.isEmpty() || room <= 0) volume else "$volume ${word.take(room)}"
    }
}
