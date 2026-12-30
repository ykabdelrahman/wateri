package com.wateri.feature.log

import com.wateri.core.domain.hydration.HydrationMath
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import java.time.LocalDate
import java.time.LocalTime

enum class LogMode { NEW, EDIT }

/** What the log sheet closed with; `:app` maps it to navigation. */
sealed interface LogOutcome {
    /** A drink was added; [newAchievements] are `AchievementId` names for the celebration sheet. */
    data class Added(val newAchievements: List<String>) : LogOutcome

    data object Saved : LogOutcome

    data object Deleted : LogOutcome
}

/**
 * State of the Other Drinks / Edit Drink sheet. [drinks] is already filtered by [query];
 * [digits] are typed in [padUnit] (see [AmountInput]). In edit mode [editTypeId] / [editFactor] are the log's own
 * drink type and stored factor, which the log keeps while its drink is not changed.
 */
data class LogUiState(
    val mode: LogMode = LogMode.NEW,
    val loading: Boolean = true,
    val notFound: Boolean = false,
    val drinks: List<DrinkType> = emptyList(),
    val selected: DrinkType? = null,
    val query: String = "",
    val searchOpen: Boolean = false,
    val digits: String = "",
    val replaceOnType: Boolean = true,
    val padUnit: VolumeUnit = VolumeUnit.ML,
    val date: LocalDate = LocalDate.MIN,
    val time: LocalTime = LocalTime.MIDNIGHT,
    val today: LocalDate = LocalDate.MIN,
    val saving: Boolean = false,
    val outcome: LogOutcome? = null,
    val editTypeId: Long? = null,
    val editFactor: HydrationFactor? = null,
) {
    val amount: Milliliters? get() = AmountInput.toMilliliters(digits, padUnit)

    val canSubmit: Boolean get() = !loading && !saving && selected != null && amount != null

    /**
     * The factor the drink will be saved with: the log's own while editing without changing the drink, else the
     * selected drink's (capped at 1.0 for a new log, as LogDrinkUseCase does).
     */
    val factor: HydrationFactor?
        get() {
            val drink = selected ?: return null
            return when {
                editFactor != null && drink.id == editTypeId -> editFactor
                mode == LogMode.NEW -> drink.hydrationFactor.capped()
                else -> drink.hydrationFactor
            }
        }

    /** What [amount] will count toward the goal, or null when it counts as its full volume (or nothing is typed). */
    val countedAmount: Milliliters?
        get() {
            val volume = amount ?: return null
            val factor = factor?.takeIf { it.differsFromVolume } ?: return null
            return HydrationMath.hydrated(volume, factor)
        }
}
