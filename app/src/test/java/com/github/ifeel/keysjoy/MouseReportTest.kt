package com.github.ifeel.keysjoy

import com.github.ifeel.keysjoy.reports.ScrollableTrackpadMouseReport
import com.github.ifeel.keysjoy.senders.RelativeMouseSender
import org.junit.Assert.*
import org.junit.Test

class MouseReportTest {
    @Test fun independentButtonsAndAxes() {
        val report = ScrollableTrackpadMouseReport()
        report.leftButton = true
        report.rightButton = true
        report.middleButton = true
        assertEquals(7, report.bytes[0].toInt())
        report.leftButton = false
        report.rightButton = false
        report.dxLsb = 1
        report.dxMsb = 2
        report.dyLsb = 3
        report.dyMsb = 4
        report.vScroll = -5
        report.hScroll = 6
        assertArrayEquals(byteArrayOf(4, 1, 2, 3, 4, -5, 6), report.bytes)
        report.middleButton = false
        assertEquals(0, report.bytes[0].toInt())
    }

    @Test fun activeDescriptorHas56MouseBits() {
        val bytes = DescriptorCollection.MOUSE_KEYBOARD_COMBO
        var id = 0
        var size = 0
        var count = 0
        var maximum = 0
        var i = 0
        val fields = mutableListOf<Int>()
        while (i < bytes.size) {
            val tag = bytes[i++].toInt() and 255
            val length = intArrayOf(0, 1, 2, 4)[tag and 3]
            val value = if (length > 0) bytes[i].toInt() and 255 else 0
            when (tag) {
                0x85 -> id = value
                0x75 -> size = value
                0x95 -> count = value
                0x29 -> maximum = value
                0x81 -> if (id == ScrollableTrackpadMouseReport.ID) {
                    if (fields.isEmpty()) assertEquals(3, maximum)
                    fields.add(size * count)
                }
            }
            i += length
        }
        assertEquals(4, ScrollableTrackpadMouseReport.ID)
        assertEquals(listOf(3, 5, 32, 8, 8), fields)
    }

    @Test fun senderPreservesButtonsClearsMotionAndRetriesRelease() {
        val reports = mutableListOf<ByteArray>()
        val mouse = RelativeMouseSender { id, bytes ->
            assertEquals(4, id)
            reports += bytes.copyOf()
            reports.size != 7
        }
        mouse.sendLeftClickOn()
        mouse.sendRightClickOn()
        mouse.sendMouseMove(-2, 257)
        mouse.sendScroll(140, -150)
        mouse.sendRightClickOff()
        mouse.sendMiddleClick()
        mouse.releaseButtons()
        assertEquals(listOf(1, 3, 3, 3, 1, 5, 1, 1, 0), reports.map { it[0].toInt() })
        assertArrayEquals(byteArrayOf(3, -2, -1, 1, 1, 0, 0), reports[2])
        assertArrayEquals(byteArrayOf(3, 0, 0, 0, 0, 127, -127), reports[3])
        assertArrayEquals(ByteArray(7), reports.last())
    }
}
