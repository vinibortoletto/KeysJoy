package com.github.ifeel.keysjoy

import com.github.ifeel.keysjoy.senders.KeyPlayback
import com.github.ifeel.keysjoy.senders.RelativeMouseSender
import com.github.ifeel.keysjoy.senders.WebsiteShortcut
import org.junit.Assert.*
import org.junit.Test

class KeyPlaybackTest {
    private val reports = mutableListOf<Pair<Int, Int>>()
    private var pending: Runnable? = null
    private var delay = 0L
    private var failAt = -1
    private var connected = true
    private val player = KeyPlayback({ mod, code ->
        if (connected) reports += mod to code
        connected && reports.size != failAt
    }, { task, ms ->
        assertNull(pending)
        pending = task
        delay = ms
    }, { if (pending === it) pending = null })

    private fun advance() {
        val task = requireNotNull(pending)
        pending = null
        task.run()
    }

    @Test fun superIsIsolatedFromPreviousCombo() {
        player.press(9, 4)
        player.superKey()
        advance()
        assertEquals(listOf(9 to 4, 0 to 0, 8 to 0, 0 to 0), reports)
    }

    @Test fun backgroundTabUsesCtrlAndOneLeftClickInOrder() {
        val mouse = RelativeMouseSender { id, bytes ->
            assertEquals(4, id)
            reports += -1 to bytes[0].toInt()
            true
        }
        player.openBackgroundTab(mouse)
        assertEquals(listOf(1 to 0), reports)
        assertEquals(60L, delay)
        advance()
        assertEquals(-1 to 1, reports.last())
        assertEquals(32L, delay)
        advance()
        assertEquals(-1 to 0, reports.last())
        assertEquals(60L, delay)
        advance()
        assertEquals(listOf(1 to 0, -1 to 1, -1 to 0, 0 to 0), reports)
        assertNull(pending)
    }

    @Test fun interruptedTabReleasesMouseBeforeCtrlAndDropsQueuedClick() {
        val mouse = RelativeMouseSender { _, bytes ->
            reports += -1 to bytes[0].toInt()
            true
        }
        player.openBackgroundTab(mouse)
        val stale = requireNotNull(pending)
        player.cancelBackgroundTab()
        stale.run()
        assertNull(pending)
        assertEquals(listOf(1 to 0, 0 to 0), reports)
        reports.clear()
        player.openBackgroundTab(mouse)
        advance()
        player.cancel()
        assertEquals(listOf(1 to 0, -1 to 1, -1 to 0, 0 to 0), reports)
        assertNull(pending)
    }

    @Test fun failedCtrlNeverSendsPlainClick() {
        failAt = 1
        player.openBackgroundTab(RelativeMouseSender { _, _ -> error("unexpected mouse report") })
        assertEquals(listOf(1 to 0, 0 to 0), reports)
    }

    @Test fun ctrlReleasedEvenOnInterruptedScroll() {
        try {
            player.withCtrl {
                assertEquals(1 to 0, reports.last())
                error("interrupted")
            }
            fail()
        } catch (_: IllegalStateException) {
            assertEquals(0 to 0, reports.last())
        }
    }

    private val yt = WebsiteShortcut.sites.single { it.label == "YT" }

    @Test fun websiteIsOrderedAndRepeatedTapsIgnored() {
        assertTrue(player.openWebsite(yt))
        assertEquals(50L, delay)
        assertFalse(player.openWebsite(yt))
        advance()
        assertEquals(350L, delay)
        assertFalse(player.openWebsite(yt))
        val expected = mutableListOf(1 to 0x17, 0 to 0)
        for (key in listOf(26,26,26,55,28,18,24,23,24,5,8,55,6,18,16,40)) {
            advance()
            assertEquals(50L, delay)
            advance()
            expected += 0 to key
            expected += 0 to 0
        }
        assertEquals(expected, reports)
        assertNull(pending)
    }

    @Test fun cancelDuringPressAndTabWait() {
        player.openWebsite(yt)
        player.cancel()
        assertEquals(0 to 0, reports.last())
        assertNull(pending)
        player.openWebsite(yt)
        advance()
        player.cancel()
        assertNull(pending)
    }

    @Test fun disconnectedSenderNeverResumes() {
        player.openWebsite(yt)
        advance()
        connected = false
        advance()
        connected = true
        assertNull(pending)
        assertEquals(2, reports.size)
    }

    @Test fun failedReleaseRetriesAndStopsPlayback() {
        failAt = 4
        player.openWebsite(yt)
        repeat(3) { advance() }
        assertEquals(listOf(1 to 23, 0 to 0, 0 to 26, 0 to 0, 0 to 0), reports)
        assertNull(pending)
    }

    @Test fun manualKeyCancelsWebsiteBeforeSending() {
        player.openWebsite(yt)
        player.press(2, 4)
        advance()
        assertNull(pending)
        assertEquals(listOf(1 to 23, 0 to 0, 2 to 4, 0 to 0), reports)
    }

    @Test fun failedKeyDownCancelsEvenWhenConnected() {
        failAt = 3
        player.openWebsite(yt)
        advance()
        advance()
        assertNull(pending)
        assertEquals(0 to 0, reports.last())
    }

    @Test fun switchingHostsDuringDelayDiscardsOldTask() {
        player.openWebsite(yt)
        advance()
        val stale = requireNotNull(pending)
        player.cancel()
        stale.run()
        assertNull(pending)
        assertEquals(listOf(1 to 23, 0 to 0), reports)
    }
}
