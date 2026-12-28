package com.github.ifeel.keysjoy.listeners

/** Coalesce two-finger samples and spread bursts over at most three display frames. */
internal class ScrollFrames(
    private val post: (Runnable) -> Unit,
    private val remove: (Runnable) -> Unit,
    private val send: (Int, Int) -> Unit
) : Runnable {
    private var vertical = 0
    private var horizontal = 0
    private var scheduled = false

    fun add(v: Int, h: Int) {
        vertical += v
        horizontal += h
        if (!scheduled) {
            scheduled = true
            post(this)
        }
    }

    // Retain at most two ticks per axis so fast swipes cannot build a long queue.
    private fun portion(delta: Int) = delta - (delta / 2).coerceIn(-2, 2)

    override fun run() {
        scheduled = false
        val v = portion(vertical)
        val h = portion(horizontal)
        vertical -= v
        horizontal -= h
        if (v != 0 || h != 0) send(v, h)
        if (vertical != 0 || horizontal != 0) {
            scheduled = true
            post(this)
        }
    }

    fun stop(flush: Boolean) {
        if (scheduled) remove(this)
        scheduled = false
        if (flush && (vertical != 0 || horizontal != 0)) send(vertical, horizontal)
        vertical = 0
        horizontal = 0
    }
}
