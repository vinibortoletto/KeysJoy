package com.github.ifeel.keysjoy

import com.github.ifeel.keysjoy.listeners.ScrollFrames
import org.junit.Assert.*
import org.junit.Test

class ScrollFramesTest {
    private var pending: Runnable? = null
    private val sent = mutableListOf<Pair<Int, Int>>()
    private val frames = ScrollFrames(
        { assertNull(pending); pending = it },
        { assertSame(pending, it); pending = null },
        { v, h -> sent += v to h }
    )

    private fun frame() {
        val task = requireNotNull(pending)
        pending = null
        task.run()
    }

    @Test fun coalescesAndPacesBothAxesWithoutLosingDistance() {
        frames.add(1, -1)
        frames.add(3, -1)
        repeat(3) { frame() }
        assertEquals(listOf(2 to -1, 1 to -1, 1 to 0), sent)
        assertNull(pending)
    }

    @Test fun liftFlushesAndCancellationDropsRemainder() {
        frames.add(3, 0)
        frame()
        frames.stop(flush = true)
        assertNull(pending)
        frames.add(0, 5)
        val stale = requireNotNull(pending)
        frames.stop(flush = false)
        stale.run()
        assertEquals(listOf(2 to 0, 1 to 0), sent)
        assertNull(pending)
    }

    @Test fun fastSwipeCannotLeaveLongQueue() {
        frames.add(-51, 20)
        repeat(3) { frame() }
        assertEquals(-51, sent.sumOf { it.first })
        assertEquals(20, sent.sumOf { it.second })
        assertNull(pending)
    }
}
