package com.github.ifeel.keysjoy

import com.github.ifeel.keysjoy.listeners.Touchpad
import org.junit.Assert.assertEquals
import org.junit.Test

class TouchpadTest {
    private val flings = mutableListOf<Float>()
    private val events = mutableListOf<String>()
    private val pad = Touchpad(5, 300, 300, 50, object : Touchpad.Output {
        override fun click(fingers: Int) { events += "click $fingers" }
        override fun drag(held: Boolean) { events += "drag $held" }
        override fun move(x: Int, y: Int) { events += "move $x $y" }
        override fun scroll(vertical: Int, horizontal: Int) { events += "scroll $vertical $horizontal" }
        override fun fling(unitsPerSecond: Float) { flings += unitsPerSecond }
        override fun zoom(steps: Int) { events += "zoom $steps" }
    })

    private fun start(wheel: Boolean = false, held: Boolean = false) =
        pad.down(7, 0f, 0f, 0, wheel, held)
    private fun second() = pad.down(3, 100f, 0f, 25, false, false)

    @Test fun axesMatchWheelAndAccumulateFractions() {
        pad.scrollSpeed = SpeedLevel.forLevel(1).scroll
        for (wheel in listOf(true, false)) {
            start(wheel)
            if (!wheel) second()
            for (i in 10..13) {
                val distance = i * if (wheel) 1f else 10f / 1.15f
                if (!wheel) pad.sample(3, 100f + distance, -distance * 2)
                pad.sample(7, distance, -distance * 2)
                pad.move(400L + i)
            }
            if (!wheel) pad.up(420, 3)
            pad.sample(7, 200f, 100f)
            if (!wheel) pad.move(430)
            pad.up(440, 7)
            assertEquals(listOf("scroll 8 -4", "scroll 1 0", "scroll 1 -1"), events)
            events.clear()
        }
    }

    @Test fun twoFingerScrollIsFineAndDoesNotAccelerate() {
        pad.scrollSpeed = 1f
        start()
        second()
        for (i in 1..20) {
            pad.sample(7, 0f, i.toFloat())
            pad.sample(3, 100f, i.toFloat())
            pad.move(30L + i * 30)
        }
        pad.up(650, 3)
        pad.up(680, 7)
        assertEquals(listOf("scroll -1 0", "scroll -1 0"), events)
    }

    @Test fun finalLiftOnly() {
        start()
        second()
        pad.up(40, 3)
        pad.move(45)
        assertEquals(emptyList<String>(), events)
        pad.up(50, 7)
        pad.up(51, 7)
        assertEquals(listOf("click 2"), events)
    }

    @Test fun noTapAfterCancelTimeoutOrMovement() {
        start()
        second()
        pad.cancel()
        pad.up(50, 7)
        start()
        second()
        pad.up(100, 3)
        pad.up(350, 7)
        start()
        second()
        pad.sample(3, 110f, 0f)
        pad.up(50, 3)
        pad.up(60, 7)
        assertEquals(emptyList<String>(), events)
    }

    @Test fun staggeredThreeFingerLiftTriggersOnce() {
        start()
        second()
        pad.down(12, 50f, 20f, 40, false, false)
        pad.up(50, 12)
        pad.move(55)
        pad.up(60, 3)
        pad.up(70, 7)
        assertEquals(listOf("click 3"), events)
    }

    @Test fun pinchLocksUntilLiftAndDoesNotClick() {
        start()
        second()
        pad.sample(7, -10f, 0f)
        pad.sample(3, 110f, 0f)
        pad.move(60)
        pad.sample(7, 0f, 20f)
        pad.sample(3, 100f, 20f)
        pad.move(80)
        pad.up(100, 3)
        pad.up(120, 7)
        assertEquals(listOf("zoom 2", "zoom -2"), events)
    }

    @Test fun firstSmallMovementAfterRightClickIsSentImmediately() {
        start()
        second()
        pad.up(55, 3)
        pad.up(60, 7)
        pad.down(7, 50f, 50f, 70, false, false)
        pad.sample(7, 53f, 50f)
        pad.move(78)
        assertEquals(listOf("click 2", "move 1 0"), events)
        pad.up(90, 7)
        assertEquals(2, events.size)
    }

    @Test fun tinyJitterStillAllowsThreeFingerTap() {
        start()
        pad.sample(7, 2f, 0f)
        pad.move(15)
        second()
        pad.down(12, 50f, 20f, 40, false, false)
        pad.up(70, 12)
        pad.up(85, 3)
        pad.up(90, 7)
        assertEquals(listOf("click 3"), events)
    }

    @Test fun tapsAndDragRelease() {
        start()
        pad.up(30, 7)
        pad.down(7, 0f, 0f, 100, false, false)
        pad.up(130, 7)
        start()
        pad.hold()
        pad.sample(7, 10f, 0f)
        pad.move(600)
        pad.cancel()
        start(held = true)
        pad.hold()
        pad.up(40, 7)
        assertEquals(listOf("click 1", "click 1", "drag true", "move 4 0", "drag false"), events)
    }

    @Test fun doubleTapDragEndsOnLift() {
        start()
        pad.up(30, 7)
        pad.down(7, 0f, 0f, 100, false, false)
        pad.sample(7, 10f, 0f)
        pad.move(140)
        pad.up(180, 7)
        assertEquals(listOf("click 1", "drag true", "move 4 0", "drag false"), events)
    }

    @Test fun presetsAndMovementAfterScroll() {
        for (level in SpeedLevel.LEVELS) {
            pad.mouseSpeed = level.mouse
            pad.scrollSpeed = level.scroll
            start()
            second()
            pad.sample(7, 100f, 0f)
            pad.sample(3, 200f, 0f)
            pad.move(400)
            pad.up(410, 3)
            pad.up(420, 7)
            start()
            pad.sample(7, 0f, 10f)
            pad.move(400)
            pad.up(410, 7)
            val amount = level.level * 2 + 2
            val scrollAmount = listOf(5, 7, 9, 11, 14)[level.level - 1]
            assertEquals(listOf("scroll 0 -$scrollAmount", "move 0 $amount"), events)
            events.clear()
        }
    }

    @Test fun pinchWithStationaryAnchor() {
        start()
        second()
        pad.sample(3, 120f, 0f)
        pad.move(60)
        pad.cancel()
        assertEquals(listOf("zoom 2"), events)
    }

    @Test fun jitterDoesNotSendOppositeTicksButIntentionalReversalWorks() {
        pad.scrollSpeed = 1f
        start()
        second()
        for (y in listOf(6f, 4f, 6f, 4f, 6f, -1f)) {
            pad.sample(7, 0f, y)
            pad.sample(3, 100f, y)
            pad.move(80)
        }
        assertEquals(listOf("scroll -1 0", "scroll 1 0"), events)
    }

    @Test fun scrollResumesWhenSecondFingerReturnsWithoutLiftingFirst() {
        pad.scrollSpeed = 1f
        start()
        second()
        pad.sample(7, 0f, 10f)
        pad.sample(3, 100f, 10f)
        pad.move(50)
        pad.up(60, 3)
        pad.sample(7, 0f, 45f)
        pad.move(65)
        pad.down(11, 160f, 100f, 75, false, false)
        pad.move(80)
        pad.sample(7, 0f, 55f)
        pad.sample(11, 160f, 110f)
        pad.move(95)
        pad.up(110, 11)
        pad.up(115, 7)
        assertEquals(listOf("scroll -1 0", "scroll -1 0"), events)
    }

    @Test fun briefExtraFingerDoesNotEndScrollOrTriggerClick() {
        pad.scrollSpeed = 1f
        start()
        second()
        pad.sample(7, 0f, 10f)
        pad.sample(3, 100f, 10f)
        pad.move(45)
        pad.down(11, 160f, 100f, 50, false, false)
        pad.up(60, 11)
        pad.sample(7, 0f, 20f)
        pad.sample(3, 100f, 20f)
        pad.move(80)
        pad.up(90, 3)
        pad.up(95, 7)
        assertEquals(listOf("scroll -1 0", "scroll -1 0"), events)
    }

    @Test fun canceledPrimaryContactCanBeReplacedWithoutJumpOrClick() {
        pad.scrollSpeed = 1f
        start()
        second()
        pad.sample(7, 10f, 0f)
        pad.sample(3, 110f, 0f)
        pad.move(45)
        pad.up(50, 7, canceled = true)
        pad.sample(3, 130f, 5f)
        pad.down(22, 400f, 80f, 60, false, false)
        pad.move(70)
        pad.sample(3, 140f, 5f)
        pad.sample(22, 410f, 80f)
        pad.move(80)
        pad.up(90, 3)
        pad.up(100, 22)
        assertEquals(listOf("scroll 0 -1", "scroll 0 -1"), events)
    }

    @Test fun fifteenPercentIncreaseOverLongSwipe() {
        pad.scrollSpeed = 1f
        start()
        second()
        pad.sample(7, 0f, 200f)
        pad.sample(3, 100f, 200f)
        pad.move(400)
        assertEquals(listOf("scroll -23 0"), events)
    }

    @Test fun rollingOffOneContactKeepsScrollingWithSurvivingFinger() {
        pad.scrollSpeed = 1f
        start()
        second()
        pad.sample(7, 0f, 10f)
        pad.sample(3, 100f, 10f)
        pad.move(50)
        pad.up(60, 7, canceled = true)
        pad.sample(3, 100f, 13f)
        pad.move(76)
        pad.sample(3, 100f, 23f)
        pad.move(130)
        pad.sample(3, 100f, 33f)
        pad.move(150)
        pad.up(180, 3)
        assertEquals(listOf("scroll -1 0", "scroll -1 0", "scroll -1 0"), events)
    }

    @Test fun shortContactChangesKeepFractionalMotion() {
        pad.scrollSpeed = 0.4f
        start()
        second()
        pad.sample(7, 0f, 7f)
        pad.sample(3, 100f, 7f)
        pad.move(50)
        pad.up(55, 3)
        pad.down(9, 80f, 100f, 65, false, false)
        pad.sample(7, 0f, 14f)
        pad.sample(9, 80f, 107f)
        pad.move(80)
        pad.up(90, 9)
        pad.up(95, 7)
        assertEquals(listOf("scroll -1 0"), events)
    }

    @Test fun liftJitterAndCancellationDoNotLeakIntoNextGesture() {
        pad.scrollSpeed = 1f
        start()
        second()
        pad.sample(7, 0f, 10f)
        pad.sample(3, 100f, 10f)
        pad.move(50)
        pad.up(60, 3)
        pad.sample(7, 0f, 25f)
        pad.move(75)
        pad.sample(7, 0f, 28f)
        pad.move(150)
        pad.cancel()
        pad.move(180)
        pad.down(7, 0f, 0f, 200, false, false)
        pad.sample(7, 10f, 0f)
        pad.move(400)
        pad.up(410, 7)
        assertEquals(listOf("scroll -1 0", "move 4 0"), events)
    }

    private fun swipe(dy: Float, dx: Float = 0f) {
        start()
        second()
        for (i in 1..4) {
            pad.sample(7, i * dx, i * dy)
            pad.sample(3, 100f + i * dx, i * dy)
            pad.move(25L + i * 20)
        }
        pad.up(110, 3)
    }

    @Test fun verticalSwipeCoastsAfterFinalLiftInEitherDirection() {
        pad.scrollSpeed = 1f
        swipe(-10f)
        assertEquals(emptyList<Float>(), flings)
        pad.up(125, 7)
        swipe(10f)
        pad.up(125, 7)
        assertEquals(2, flings.size)
        assertEquals(57.5f, flings.first(), 0.01f)
        assertEquals(-57.5f, flings.last(), 0.01f)
    }

    @Test fun noCoastAfterPauseSlowSwipeHorizontalMotionOrCancellation() {
        swipe(10f)
        pad.up(220, 7)
        swipe(1.5f)
        pad.up(125, 7)
        swipe(2f, 12f)
        pad.up(125, 7)
        swipe(-10f)
        pad.up(125, 7, canceled = true)
        swipe(10f)
        pad.cancel()
        pad.up(125, 7)
        assertEquals(emptyList<Float>(), flings)
    }

    @Test fun brakingTouchDoesNotClickOrDrag() {
        pad.down(7, 0f, 0f, 100, false, false, braking = true)
        pad.hold()
        pad.up(150, 7)
        assertEquals(emptyList<String>(), events)
    }
}
