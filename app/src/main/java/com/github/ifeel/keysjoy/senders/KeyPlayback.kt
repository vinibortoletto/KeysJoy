package com.github.ifeel.keysjoy.senders

/** Main-thread owner of synthetic keyboard presses and their matching releases. */
internal class KeyPlayback(
    private val send: (Int, Int) -> Boolean,
    private val schedule: (Runnable, Long) -> Unit,
    private val remove: (Runnable) -> Unit
) {
    private var held = false
    private var site: WebsiteShortcut? = null
    private var index = 0
    private val releaseKey: Runnable = Runnable {
        val current = site
        if (!release() || current == null || index > current.keys.size) {
            site = null
        } else {
            // Give Chromium time to create the tab and focus the address bar.
            schedule(nextKey, if (index == 0) 350 else 25)
        }
    }
    private val nextKey: Runnable = Runnable {
        val current = site ?: return@Runnable
        val code = current.keys.getOrNull(index++) ?: 0x28 // Enter
        if (down(0, code)) schedule(releaseKey, 50) else site = null
    }

    fun openWebsite(shortcut: WebsiteShortcut): Boolean {
        if (site != null || !cancel() || !down(0x01, 0x17)) return false // Ctrl+T
        site = shortcut
        index = 0
        schedule(releaseKey, 50)
        return true
    }

    fun press(modifier: Int, code: Int): Boolean {
        if (!cancel() || !down(modifier, code)) return false
        schedule(releaseKey, 50)
        return true
    }

    fun superKey() = press(0x08, 0)

    // Allow the host to process keyboard and pointer events on separate input devices.
    private enum class TabStep { PRESS, RELEASE, FINISH }
    private var tabMouse: RelativeMouseSender? = null
    private var tabStep = TabStep.PRESS
    private val tabAction = object : Runnable {
        override fun run() {
            val mouse = tabMouse ?: return
            when (tabStep) {
                TabStep.PRESS -> {
                    mouse.sendLeftClickOn()
                    tabStep = TabStep.RELEASE
                    schedule(this, 32)
                }
                TabStep.RELEASE -> {
                    mouse.sendLeftClickOff()
                    tabStep = TabStep.FINISH
                    schedule(this, 60)
                }
                TabStep.FINISH -> cancelBackgroundTab()
            }
        }
    }

    fun openBackgroundTab(mouse: RelativeMouseSender) {
        if (!cancel() || !down(0x01, 0)) return
        tabMouse = mouse
        tabStep = TabStep.PRESS
        schedule(tabAction, 60)
    }

    fun cancelBackgroundTab(): Boolean {
        val mouse = tabMouse ?: return true
        remove(tabAction)
        tabMouse = null
        if (tabStep == TabStep.RELEASE) mouse.sendLeftClickOff()
        return release()
    }

    inline fun withCtrl(action: () -> Unit) {
        if (!cancel() || !down(0x01, 0)) return
        try {
            action()
        } finally {
            release()
        }
    }

    private fun down(modifier: Int, code: Int): Boolean {
        held = true
        if (send(modifier, code)) return true
        release()
        return false
    }

    private fun release(): Boolean {
        if (!held) return true
        held = !send(0, 0)
        if (held) {
            held = !send(0, 0)
            return false
        }
        return true
    }

    fun cancel(): Boolean {
        site = null
        remove(nextKey)
        remove(releaseKey)
        return if (tabMouse != null) cancelBackgroundTab() else release()
    }
}
