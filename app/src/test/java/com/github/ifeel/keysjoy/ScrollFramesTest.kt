package com.github.ifeel.keysjoy

import com.github.ifeel.keysjoy.listeners.ScrollFrames
import org.junit.Assert.*
import org.junit.Test

class ScrollFramesTest {
    private var time = 0L
    private var pending: Runnable? = null
    private val sent = mutableListOf<Pair<Int, Int>>()
    private val frames = ScrollFrames(
        { assertNull(pending); pending = it },
        { assertSame(pending, it); pending = null },
        { v, h -> sent += v to h },
        { time }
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

    @Test fun coastSlowsAndStopsAtSameDistanceAcrossFrameRates() {
        for (interval in listOf(8L, 16L, 32L)) {
            sent.clear()
            frames.fling(60f)
            val start = time
            while (pending != null && time - start < 224) {
                time += interval
                frame()
            }
            val initial = sent.sumOf { it.first }
            while (pending != null && time - start < 1200) {
                time += interval
                frame()
            }
            assertNull(pending)
            assertFalse(frames.coasting)
            assertTrue(sent.all { it.first > 0 && it.second == 0 })
            assertEquals(13, sent.sumOf { it.first })
            assertTrue(initial > 13 - initial)
        }
    }

    @Test fun cancellationAndStalledFramesDropMomentum() {
        frames.fling(-80f)
        val stale = requireNotNull(pending)
        frames.stop(flush = false)
        stale.run()
        assertNull(pending)
        frames.fling(80f)
        time += 500
        frame()
        assertNull(pending)
        assertFalse(frames.coasting)
        assertTrue(sent.isEmpty())
    }
}
