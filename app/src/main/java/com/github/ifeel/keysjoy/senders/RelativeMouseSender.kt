package com.github.ifeel.keysjoy.senders

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.util.Log
import com.github.ifeel.keysjoy.BluetoothController
import com.github.ifeel.keysjoy.reports.ScrollableTrackpadMouseReport

class RelativeMouseSender internal constructor(private val send: (Int, ByteArray) -> Boolean) {
    constructor(hidDevice: BluetoothHidDevice, host: BluetoothDevice) :
        this(BluetoothController.Input(hidDevice, host)::send)

    val mouseReport = ScrollableTrackpadMouseReport()
    private fun sendMouse(releasing: Boolean = false) {
        val sent = send(ScrollableTrackpadMouseReport.ID, mouseReport.bytes)
        // Retry only button releases. Replaying a delta would duplicate movement.
        if (!sent && !(releasing && send(ScrollableTrackpadMouseReport.ID, mouseReport.bytes))) {
            Log.e(TAG, "Report wasn't sent")
        }
        // Zero movement/scroll fields after send; preserve button state for drag support
        mouseReport.dxLsb = 0
        mouseReport.dxMsb = 0
        mouseReport.dyLsb = 0
        mouseReport.dyMsb = 0
        mouseReport.vScroll = 0
        mouseReport.hScroll = 0
    }

    fun releaseButtons() {
        if (mouseReport.bytes[0].toInt() != 0) {
            mouseReport.reset()
            sendMouse(releasing = true)
        }
    }

    fun sendTestClick() {
        sendLeftClickOn()
        sendLeftClickOff()
    }

    fun sendDoubleTapClick() {
        sendTestClick()
        sendTestClick()
    }

    fun sendLeftClickOn() {
        mouseReport.leftButton = true
        sendMouse()
    }

    fun sendLeftClickOff() {
        mouseReport.leftButton = false
        sendMouse(releasing = true)
    }

    fun sendRightClickOn() {
        mouseReport.rightButton = true
        sendMouse()
    }

    fun sendRightClickOff() {
        mouseReport.rightButton = false
        sendMouse(releasing = true)
    }

    fun sendRightClick() {
        sendRightClickOn()
        sendRightClickOff()
    }

    fun sendMiddleClick() {
        mouseReport.middleButton = true
        sendMouse()
        mouseReport.middleButton = false
        sendMouse(releasing = true)
    }

    fun sendMouseMove(dx: Int, dy: Int) {
        val x = dx.coerceIn(-2047, 2047)
        val y = dy.coerceIn(-2047, 2047)
        mouseReport.dxMsb = (x shr 8).toByte()
        mouseReport.dxLsb = x.toByte()
        mouseReport.dyMsb = (y shr 8).toByte()
        mouseReport.dyLsb = y.toByte()
        sendMouse()
    }

    fun sendScroll(vscroll: Int, hscroll: Int) {
        mouseReport.vScroll = vscroll.coerceIn(-127, 127).toByte()
        mouseReport.hScroll = hscroll.coerceIn(-127, 127).toByte()
        sendMouse()
    }

    companion object {
        const val TAG = "TrackPadSender"
    }

}