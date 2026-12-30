package com.wateri.feature.log

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.log.component.AmountDisplay
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Switching between water and coffee must not move the drink chips: the counts-as line always keeps its height. */
@RunWith(AndroidJUnit4::class)
class AmountDisplayLayoutTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `amount block is as tall without a counts-as line as with one`() {
        var coffee by mutableStateOf(false)
        compose.setContent {
            WateriTheme {
                Box(Modifier.testTag(TAG)) {
                    AmountDisplay(
                        "250",
                        VolumeUnit.ML,
                        DrinkCatalog.byId(if (coffee) DrinkCatalog.COFFEE_ID else DrinkCatalog.WATER_ID),
                        counted = if (coffee) Milliliters(225.0) else null,
                    )
                }
            }
        }
        val waterHeight = compose.onNodeWithTag(TAG).getBoundsInRoot().height
        coffee = true
        compose.waitForIdle()
        val coffeeHeight = compose.onNodeWithTag(TAG).getBoundsInRoot().height
        assertThat(waterHeight).isEqualTo(coffeeHeight)
    }

    private companion object {
        const val TAG = "amount"
    }
}
