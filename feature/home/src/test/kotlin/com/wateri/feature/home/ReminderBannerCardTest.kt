package com.wateri.feature.home

import android.content.Context
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertWithMessage
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.home.banner.ReminderBanner
import com.wateri.feature.home.banner.ReminderBannerCard
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Owner feedback (December 2026): the "Allow alarms" and "Battery settings" buttons sat too close (on a phone-width
 * card they stack, and used to touch). They keep a 12 dp gap side by side or stacked, 48 dp touch targets, and wrap
 * instead of being cut off at large text and in Arabic. Native graphics so text has real font metrics.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ReminderBannerCardTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private fun show(fontScale: Float, direction: LayoutDirection, width: Dp) = compose.setContent {
        val density = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, fontScale),
            LocalLayoutDirection provides direction,
        ) {
            WateriTheme {
                ReminderBannerCard(
                    ReminderBanner(exactAlarmsOff = true, batteryOptimised = true),
                    onFixExactAlarms = {},
                    onFixBattery = {},
                    onDismiss = {},
                    modifier = Modifier.width(width).testTag(CARD),
                )
            }
        }
    }

    private fun button(label: String): DpRect = compose.onNode(hasText(label) and hasClickAction()).getBoundsInRoot()

    private fun assertComfortable(scale: Float, direction: LayoutDirection, width: Dp = PHONE) {
        show(scale, direction, width)
        val case = "font $scale, $direction, $width"
        val card = compose.onNodeWithTag(CARD).getBoundsInRoot()
        val exactLabel = context.getString(R.string.home_banner_fix_exact)
        val batteryLabel = context.getString(R.string.home_banner_fix_battery)
        val exact = button(exactLabel)
        val battery = button(batteryLabel)

        listOf(exact, battery).forEach {
            assertWithMessage("$case: 48 dp touch target").that(it.bottom - it.top).isAtLeast(MIN_TOUCH)
            assertWithMessage("$case: inside the card").that(it.left).isAtLeast(card.left)
            assertWithMessage("$case: inside the card").that(it.right).isAtMost(card.right)
        }
        val sameLine = exact.top == battery.top
        if (width >= WIDE) assertWithMessage("$case: side by side on a wide card").that(sameLine).isTrue()
        val gap = if (sameLine) {
            maxOf(battery.left - exact.right, exact.left - battery.right)
        } else {
            battery.top - exact.bottom
        }
        assertWithMessage("$case: gap between the buttons (same line: $sameLine)").that(gap).isAtLeast(MIN_GAP)
        if (sameLine && direction == LayoutDirection.Rtl) {
            assertWithMessage("$case: first button on the right").that(exact.left).isGreaterThan(battery.left)
        }
        if (direction == LayoutDirection.Rtl) {
            val firstAtStart = if (sameLine) exact.left > battery.left else exact.right == battery.right
            assertWithMessage("$case: buttons start on the right").that(firstAtStart).isTrue()
        }
        listOf(exactLabel to exact, batteryLabel to battery).forEach { (label, bounds) ->
            val text = compose.onNodeWithText(label, useUnmergedTree = true)
            val results = mutableListOf<TextLayoutResult>()
            text.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results)
            val layout = results.single()
            val ellipsized = (0 until layout.lineCount).any(layout::isLineEllipsized)
            assertWithMessage("$case: '$label' is not cut off").that(ellipsized).isFalse()
            val textBounds = text.getBoundsInRoot()
            assertWithMessage("$case: '$label' inside its button").that(textBounds.top).isAtLeast(bounds.top)
            assertWithMessage("$case: '$label' inside its button").that(textBounds.bottom).isAtMost(bounds.bottom)
        }
    }

    @Test
    fun `buttons keep a comfortable gap at normal text`() = assertComfortable(1f, LayoutDirection.Ltr)

    @Test
    @Config(qualifiers = "w600dp-h900dp")
    fun `buttons sit side by side with a gap on a wide card`() = assertComfortable(1f, LayoutDirection.Ltr, WIDE)

    @Test
    @Config(qualifiers = "ar-w600dp-h900dp")
    fun `arabic buttons sit side by side right to left on a wide card`() =
        assertComfortable(1f, LayoutDirection.Rtl, WIDE)

    @Test
    fun `buttons keep a comfortable gap at font scale 1_3`() = assertComfortable(1.3f, LayoutDirection.Ltr)

    @Test
    fun `buttons wrap with a gap and do not clip at font scale 2`() = assertComfortable(2f, LayoutDirection.Ltr)

    @Test
    @Config(qualifiers = "ar")
    fun `arabic buttons keep a gap right to left`() = assertComfortable(1f, LayoutDirection.Rtl)

    @Test
    @Config(qualifiers = "ar")
    fun `arabic buttons wrap with a gap at font scale 2`() = assertComfortable(2f, LayoutDirection.Rtl)

    private companion object {
        const val CARD = "banner"

        /** Home's card on a 360 dp phone (Infinix X6531) after the 20 dp screen margins. */
        val PHONE = 320.dp
        val WIDE = 480.dp
        val MIN_TOUCH = 48.dp
        val MIN_GAP = 12.dp
    }
}
