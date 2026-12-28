package com.github.ifeel.keysjoy.listeners

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import com.github.ifeel.keysjoy.senders.KeyboardSender
import com.github.ifeel.keysjoy.senders.RelativeMouseSender

class ViewListener(
    private val view: View,
    private val mouse: RelativeMouseSender,
    private val keyboard: KeyboardSender,
    private val haptics: () -> Boolean
) : View.OnTouchListener, Touchpad.Output {
    private val handler = Handler(Looper.getMainLooper())
    private val config = ViewConfiguration.get(view.context)
    private val pad = Touchpad(
        slop = config.scaledTouchSlop,
        tapTimeout = ViewConfiguration.getDoubleTapTimeout().toLong(),
        doubleTimeout = ViewConfiguration.getDoubleTapTimeout().toLong(),
        doubleSlop = config.scaledDoubleTapSlop,
        output = this
    )
    private var lastTouchTime = -2000L
    private val scrollFrames = ScrollFrames(
        { view.postOnAnimation(it) }, { view.removeCallbacks(it) }, mouse::sendScroll, SystemClock::uptimeMillis
    )
    private val hold = Runnable { pad.hold() }
    private var wheel = false
    private var leftHeld = false
    private var rightHeld = false
    private val button get() = leftHeld || rightHeld
    var mouseSpeed: Float
        get() = pad.mouseSpeed
        set(value) { pad.mouseSpeed = value }
    var scrollSpeed: Float
        get() = pad.scrollSpeed
        set(value) { pad.scrollSpeed = value }

    fun reset() {
        cancel()
        wheel = false
        leftHeld = false
        rightHeld = false
    }

    fun setButtonHeld(held: Boolean, left: Boolean) {
        cancel()
        if (left) leftHeld = held else rightHeld = held
    }

    fun setWheelMode(enabled: Boolean) {
        cancel()
        wheel = enabled
    }

    private fun cancel() {
        handler.removeCallbacks(hold)
        scrollFrames.stop(flush = false)
        pad.cancel()
        keyboard.cancelBackgroundTab()
    }

    override fun onTouch(v: View, event: MotionEvent): Boolean {
        val action = event.actionMasked
        if (action == MotionEvent.ACTION_CANCEL) {
            cancel()
            return true
        }
        if (action == MotionEvent.ACTION_DOWN) keyboard.cancelBackgroundTab()
        val index = event.actionIndex
        val down = action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN
        val braking = action == MotionEvent.ACTION_DOWN && scrollFrames.coasting
        if (down) scrollFrames.stop(flush = false)
        if (action != MotionEvent.ACTION_MOVE) handler.removeCallbacks(hold)
        for (i in 0 until event.pointerCount) {
            if (!down || i != index) pad.sample(event.getPointerId(i), event.getX(i), event.getY(i))
        }
        when (action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                if (action == MotionEvent.ACTION_DOWN && !wheel && !button) {
                    // Avoid queueing empty reports ahead of motion on an active link.
                    if (event.eventTime - lastTouchTime >= 2000L) mouse.sendMouseMove(0, 0)
                    handler.postAtTime(hold, event.eventTime + ViewConfiguration.getLongPressTimeout())
                }
                pad.down(event.getPointerId(index), event.getX(index), event.getY(index),
                    event.eventTime, wheel, button, braking)
            }
            MotionEvent.ACTION_MOVE -> pad.move(event.eventTime)
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val canceled = event.flags and MotionEvent.FLAG_CANCELED != 0
                scrollFrames.stop(flush = !canceled)
                pad.up(event.eventTime, event.getPointerId(index), canceled)
            }
        }
        lastTouchTime = event.eventTime
        return true
    }

    override fun click(fingers: Int) {
        when (fingers) {
            1 -> mouse.sendTestClick()
            2 -> mouse.sendRightClick()
            3 -> {
                keyboard.openBackgroundTab(mouse)
                if (haptics()) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
        }
    }

    override fun drag(held: Boolean) {
        if (held) {
            mouse.sendLeftClickOn()
            if (haptics()) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        } else mouse.sendLeftClickOff()
    }

    override fun move(x: Int, y: Int) = mouse.sendMouseMove(x, y)
    override fun scroll(vertical: Int, horizontal: Int) {
        if (wheel) mouse.sendScroll(vertical, horizontal) else scrollFrames.add(vertical, horizontal)
    }
    override fun fling(unitsPerSecond: Float) = scrollFrames.fling(unitsPerSecond)
    override fun zoom(steps: Int) = keyboard.zoom(mouse, steps)
}
