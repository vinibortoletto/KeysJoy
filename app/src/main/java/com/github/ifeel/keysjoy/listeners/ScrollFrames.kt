package com.github.ifeel.keysjoy.listeners

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt

/** Coalesce two-finger samples and spread bursts over at most three display frames. */
internal class ScrollFrames(
    private val post: (Runnable) -> Unit,
    private val remove: (Runnable) -> Unit,
    private val send: (Int, Int) -> Unit,
    private val now: () -> Long
) : Runnable {
    private var vertical = 0
    private var horizontal = 0
    private var scheduled = false

    private val decayMillis = 220f
    private var remaining = 0f
    private var lastFrame = 0L
    val coasting get() = remaining != 0f

    fun fling(unitsPerSecond: Float) {
        // Exponential decay, with 220 ms time constant and fractional wheel ticks.
        remaining = unitsPerSecond * decayMillis / 1000f
        lastFrame = now()
        schedule()
    }

    private fun schedule() {
        if (scheduled) return
        scheduled = true
        post(this)
    }

    fun add(v: Int, h: Int) {
        vertical += v
        horizontal += h
        schedule()
    }

    // Retain at most two ticks per axis so fast swipes cannot build a long queue.
    private fun portion(delta: Int) = delta - (delta / 2).coerceIn(-2, 2)

    override fun run() {
        if (!scheduled) return
        scheduled = false
        if (coasting) {
            val time = now()
            val elapsed = time - lastFrame
            lastFrame = time
            if (elapsed !in 0..100) {
                remaining = 0f
            } else {
                val next = remaining * exp(-elapsed / decayMillis)
                vertical += remaining.roundToInt() - next.roundToInt()
                remaining = if (abs(next) < 0.5f) 0f else next
            }
        }
        val v = portion(vertical)
        val h = portion(horizontal)
        vertical -= v
        horizontal -= h
        if (v != 0 || h != 0) send(v, h)
        if (vertical != 0 || horizontal != 0 || coasting) schedule()
    }

    fun stop(flush: Boolean) {
        remaining = 0f
        if (scheduled) remove(this)
        scheduled = false
        if (flush && (vertical != 0 || horizontal != 0)) send(vertical, horizontal)
        vertical = 0
        horizontal = 0
    }
}
