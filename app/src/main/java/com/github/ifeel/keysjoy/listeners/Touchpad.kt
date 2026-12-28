package com.github.ifeel.keysjoy.listeners

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

/** Coordinates are updated by pointer ID before each transition, including lifts. */
internal class Touchpad(
    private val slop: Int,
    private val tapTimeout: Long,
    private val doubleTimeout: Long,
    private val doubleSlop: Int,
    private val output: Output
) {
    interface Output {
        fun click(fingers: Int)
        fun drag(held: Boolean)
        fun move(x: Int, y: Int)
        fun scroll(vertical: Int, horizontal: Int)
        fun zoom(steps: Int)
        fun fling(unitsPerSecond: Float)
    }

    var mouseSpeed = 0.4f
    var scrollSpeed = 0.33f
    // Scale only the two-finger gesture, leaving held Wheel and pointer speeds alone.
    private val scrollUnitsPerPixel = 1.15f / (2f * slop)
    private enum class Mode { WAIT, MOVE, DRAG, SCROLL, ZOOM, IGNORE }
    private var mode = Mode.WAIT
    private val x = FloatArray(32)
    private val y = FloatArray(32)
    private val startX = FloatArray(32)
    private val startY = FloatArray(32)
    private val ids = IntArray(32)
    private val first get() = ids[0]
    private val second get() = ids[1]
    private var scrolling = false
    private var contactLostAt = 0L
    private var lastSample = 0L
    private var velocity = 0f
    private var movingSamples = 0
    private var count = 0
    private var peak = 0
    private var started = 0L
    private var tap = false
    private var lastTap = -1L
    private var tapX = 0f
    private var tapY = 0f
    private var lastX = 0f
    private var lastY = 0f
    private var span = 0f
    private var remainderX = 0f
    private var remainderY = 0f
    private var wheel = false
    private var button = false
    private var repeatTap = false
    private var lastScrollX = 0
    private var lastScrollY = 0

    fun sample(id: Int, px: Float, py: Float) {
        x[id] = px
        y[id] = py
        if (tap && hypot(px - startX[id], py - startY[id]) > slop) tap = false
    }

    fun down(
        id: Int, px: Float, py: Float, time: Long, wheelMode: Boolean, held: Boolean,
        braking: Boolean = false
    ) {
        lastSample = time
        velocity = 0f
        movingSamples = 0
        if (count == 0) {
            scrolling = false
            started = time
            wheel = wheelMode
            button = held
            tap = !wheel && !button && !braking
            repeatTap = tap && lastTap >= 0 && time - lastTap in 0..doubleTimeout &&
                hypot(px - tapX, py - tapY) <= doubleSlop
            lastTap = -1
            mode = if (wheel) Mode.SCROLL else Mode.WAIT
        } else {
            if (count < peak) tap = false
            if (mode == Mode.DRAG) output.drag(false)
            mode = when {
                count != 1 || wheel || button || mode == Mode.DRAG -> Mode.IGNORE
                scrolling -> Mode.SCROLL
                else -> Mode.WAIT
            }
        }
        ids[count++] = id
        peak = maxOf(peak, count)
        startX[id] = px
        startY[id] = py
        sample(id, px, py)
        resetBaseline()
    }

    private fun resetBaseline() {
        lastX = if (count == 2) (x[first] + x[second]) / 2 else x[first]
        lastY = if (count == 2) (y[first] + y[second]) / 2 else y[first]
        if (count == 2) span = separation()
        // Rebase positions when contacts change, but keep sub-tick scroll distance.
        if (scrolling) return
        remainderX = 0f
        remainderY = 0f
        lastScrollX = 0
        lastScrollY = 0
    }

    private fun separation() = hypot(x[first] - x[second], y[first] - y[second])

    fun hold() {
        if (count == 1 && peak == 1 && tap && mode == Mode.WAIT) {
            tap = false
            mode = Mode.DRAG
            output.drag(true)
        }
    }

    fun move(time: Long) {
        if (count == 0) return
        if (mode == Mode.IGNORE) {
            if (!scrolling || count != 1) return
            // Ignore lift jitter. A deliberate continued swipe stays in scroll mode
            // until the last finger lifts, even if Android drops the other contact.
            if (time - contactLostAt < 50L) {
                resetBaseline()
                return
            }
            if (hypot(x[first] - lastX, y[first] - lastY) <= slop) return
            mode = Mode.SCROLL
        }
        val px = if (count == 2) (x[first] + x[second]) / 2 else x[first]
        val py = if (count == 2) (y[first] + y[second]) / 2 else y[first]
        val dx = px - lastX
        val dy = py - lastY
        val distance = hypot(dx, dy)
        val currentSpan = if (count == 2) separation() else 0f
        if (mode == Mode.WAIT) {
            // Start ordinary pointer motion sooner, retaining full slop for pinch and drag.
            val threshold = if (count == 1 && !repeatTap) slop * 0.5f else slop.toFloat()
            when {
                count == 2 && abs(currentSpan - span) > maxOf(2f * slop, 1.5f * distance) ->
                    mode = Mode.ZOOM
                distance <= threshold -> return
                count == 2 -> {
                    scrolling = true
                    mode = Mode.SCROLL
                }
                repeatTap -> {
                    mode = Mode.DRAG
                    output.drag(true)
                }
                else -> mode = Mode.MOVE
            }
            tap = false
        }
        if (mode == Mode.ZOOM) {
            remainderY += (currentSpan - span) / (2f * slop)
            val steps = remainderY.roundToInt()
            if (steps != 0) output.zoom(steps)
            remainderY -= steps
            span = currentSpan
        } else {
            val speed = when {
                wheel -> -scrollSpeed
                mode == Mode.SCROLL -> -scrollSpeed * scrollUnitsPerPixel
                button || mode == Mode.DRAG -> mouseSpeed
                else -> mouseSpeed * (0.5f + 0.5f * (time - started).coerceIn(0, 160) / 160f)
            }
            remainderX += dx * speed
            remainderY += dy * speed
            val fineScroll = mode == Mode.SCROLL && !wheel
            val sx = if (fineScroll) scrollUnits(remainderX, lastScrollX) else remainderX.roundToInt()
            val sy = if (fineScroll) scrollUnits(remainderY, lastScrollY) else remainderY.roundToInt()
            if (fineScroll) {
                if (count == 2) trackSwipe(dx, dy, time) else movingSamples = 0
                if (sx != 0) lastScrollX = sx
                if (sy != 0) lastScrollY = sy
            }
            if (sx != 0 || sy != 0) {
                if (mode == Mode.SCROLL) output.scroll(sy, sx) else output.move(sx, sy)
                remainderX -= sx
                remainderY -= sy
            }
        }
        lastX = px
        lastY = py
    }

    // Estimate vertical speed from unrounded midpoint motion, before frame pacing.
    private fun trackSwipe(dx: Float, dy: Float, time: Long) {
        val elapsed = time - lastSample
        if (elapsed <= 0) return
        lastSample = time
        if (elapsed > 80 || abs(dx) > abs(dy)) {
            movingSamples = 0
            velocity = 0f
            return
        }
        val rate = -dy * scrollUnitsPerPixel * 1000f / elapsed
        if (rate * velocity < 0) movingSamples = 0
        val weight = if (movingSamples == 0) 1f else elapsed / (35f + elapsed)
        velocity += (rate - velocity) * weight
        if (dy != 0f) movingSamples++
    }

    // A small tremor around a rounding boundary must not reverse the last wheel tick.
    private fun scrollUnits(value: Float, previous: Int): Int =
        if (value * previous < 0 && abs(value) < 1f) 0 else value.roundToInt()

    fun up(time: Long, id: Int, canceled: Boolean = false) {
        val index = ids.indexOf(id)
        if (index < 0 || index >= count) return
        if (canceled) {
            tap = false
            movingSamples = 0
        }
        if (mode == Mode.DRAG) output.drag(false)
        ids[index] = ids[--count]
        mode = Mode.IGNORE
        if (scrolling && count in 1..2) {
            resetBaseline()
            if (count == 2) mode = Mode.SCROLL else contactLostAt = time
        }
        if (count != 0) return
        // Wait for both fingers. A pause before lift means the user stopped deliberately.
        if (scrolling && movingSamples >= 2 && time - lastSample in 0..75 && abs(velocity) >= 10f) {
            output.fling((velocity * scrollSpeed).coerceIn(-90f, 90f))
        }
        if (tap && peak <= 3 && time - started in 0..tapTimeout) {
            output.click(peak)
            if (peak == 1 && !repeatTap) {
                lastTap = time
                tapX = x[first]
                tapY = y[first]
            }
        }
        peak = 0
        tap = false
    }

    fun cancel() {
        if (mode == Mode.DRAG) output.drag(false)
        mode = Mode.IGNORE
        count = 0
        peak = 0
        tap = false
        lastTap = -1
    }
}
