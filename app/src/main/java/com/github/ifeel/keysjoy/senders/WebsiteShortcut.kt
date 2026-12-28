package com.github.ifeel.keysjoy.senders

import android.view.KeyEvent
import com.github.ifeel.keysjoy.reports.KeyboardReport

/** Type just the hostname so ABNT2 needs no shifted punctuation. */
class WebsiteShortcut(val label: String, val url: String) {
    private val host = url.removePrefix("https://")
    val keys = IntArray(host.length) { index ->
        val event = when (val ch = host[index]) {
            in 'a'..'z' -> KeyEvent.KEYCODE_A + (ch - 'a')
            '.' -> KeyEvent.KEYCODE_PERIOD
            else -> error("Unsupported shortcut character")
        }
        KeyboardReport.KeyEventMap.getValue(event)
    }

    companion object {
        val sites = listOf(WebsiteShortcut("YT", "https://www.youtube.com"))
    }
}
