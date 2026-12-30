package com.wateri.core.designsystem.component

import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test

/** S27 (W1): the sheet never moves above its resting place, so a finger held at the top cannot make it jitter. */
@OptIn(ExperimentalCoroutinesApi::class)
class SheetDragTest {
    private val frames = object : MonotonicFrameClock {
        override suspend fun <R> withFrameNanos(onFrame: (Long) -> R): R {
            delay(16)
            return onFrame(System.nanoTime())
        }
    }
    private var dismissed = 0

    private fun TestScope.newDrag() = SheetDrag(
        scope = TestScope(testScheduler + frames),
        dismissDistance = 200f,
        dismissVelocity = 2000f,
        onDismiss = { dismissed++ },
    )

    @Test
    fun `pushing up past the top and wobbling there never moves the sheet`() = runTest {
        val drag = newDrag()
        repeat(30) { drag.drag(-10f) }
        repeat(20) { drag.drag(if (it % 2 == 0) 3f else -3f) }
        assertThat(drag.offset).isEqualTo(0f)
    }

    @Test
    fun `after pushing up the finger must come back before the sheet follows it down`() = runTest {
        val drag = newDrag()
        drag.drag(-100f)
        drag.drag(80f)
        assertThat(drag.offset).isEqualTo(0f)
        assertThat(drag.drag(50f)).isEqualTo(30f)
        assertThat(drag.offset).isEqualTo(30f)
    }

    @Test
    fun `a short pull springs back and does not dismiss`() = runTest {
        val drag = newDrag()
        drag.drag(120f)
        drag.release(velocity = 0f)
        advanceUntilIdle()
        assertThat(drag.offset).isEqualTo(0f)
        assertThat(dismissed).isEqualTo(0)
    }

    @Test
    fun `a long pull or a downward fling dismisses`() = runTest {
        val far = newDrag()
        far.drag(250f)
        far.release(velocity = 0f)
        val flung = newDrag()
        flung.drag(20f)
        flung.release(velocity = 3000f)
        advanceUntilIdle()
        assertThat(dismissed).isEqualTo(2)
    }

    @Test
    fun `releasing a sheet that was never pulled down does nothing`() = runTest {
        val drag = newDrag()
        drag.drag(-300f)
        drag.release(velocity = 5000f)
        advanceUntilIdle()
        assertThat(dismissed).isEqualTo(0)
    }

    @Test
    fun `content scroll pulls the sheet down only with what the content could not use`() = runTest {
        val drag = newDrag()
        val connection = drag.connection
        // Content at its top: a downward pull it could not scroll moves the sheet.
        val post = connection.onPostScroll(Offset.Zero, Offset(0f, 40f), NestedScrollSource.UserInput)
        assertThat(post.y).isEqualTo(40f)
        assertThat(drag.offset).isEqualTo(40f)
        // Pulling back up lifts the sheet first, then the rest goes to the content.
        val pre = connection.onPreScroll(Offset(0f, -60f), NestedScrollSource.UserInput)
        assertThat(pre.y).isEqualTo(-40f)
        assertThat(drag.offset).isEqualTo(0f)
        // An upward pull the content could not use is dropped: nothing moves or stretches.
        val up = connection.onPostScroll(Offset.Zero, Offset(0f, -30f), NestedScrollSource.UserInput)
        assertThat(up).isEqualTo(Offset.Zero)
        assertThat(drag.offset).isEqualTo(0f)
        assertThat(connection.onPreFling(Velocity(0f, -500f))).isEqualTo(Velocity.Zero)
    }

    @Test
    fun `a touch while the sheet slides away does not cancel the dismiss`() = runTest {
        val drag = SheetDrag(
            scope = TestScope(testScheduler + frames),
            dismissDistance = 200f,
            dismissVelocity = 2000f,
            onDismiss = {
                delay(300) // stands in for sheetState.hide()
                dismissed++
            },
        )
        drag.drag(250f)
        drag.release(velocity = 0f)
        assertThat(drag.dismissing).isTrue()
        // A quick second swipe on the handle and on the content while the hide runs.
        assertThat(drag.drag(10f)).isEqualTo(0f)
        val connection = drag.connection
        assertThat(connection.onPostScroll(Offset.Zero, Offset(0f, 30f), NestedScrollSource.UserInput))
            .isEqualTo(Offset.Zero)
        assertThat(connection.onPreScroll(Offset(0f, -30f), NestedScrollSource.UserInput)).isEqualTo(Offset.Zero)
        assertThat(connection.onPreFling(Velocity(0f, 100f))).isEqualTo(Velocity.Zero)
        drag.release(velocity = 0f)
        advanceUntilIdle()
        assertThat(dismissed).isEqualTo(1)
        assertThat(drag.dismissing).isFalse()
    }
}
