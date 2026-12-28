package com.github.ifeel.keysjoy

import com.github.ifeel.keysjoy.ui.*
import org.junit.Assert.*
import org.junit.Test

class LayoutTest {
    private val panels = listOf(KeyLayouts.LEFT_PANEL, KeyLayouts.RIGHT_PANEL)

    @Test fun categoriesUseBaseKeys() {
        val keys = panels.flatten().flatten()
        assertEquals(26, keys.count { it.category == KeyCategory.LETTER })
        assertEquals(10, keys.count { it.category == KeyCategory.NUMBER })
        assertEquals(6, keys.count { it.category == KeyCategory.NAVIGATION })
        assertTrue(keys.filter { it.isModifier }.all { it.category == KeyCategory.MODIFIER })
        assertEquals(KeyCategory.ESCAPE, keys.first { it.label == "Esc" }.category)
        assertEquals(2, keys.count { it.category == KeyCategory.SPACE })
    }

    @Test fun gridAndStickySuper() {
        for (panel in panels) {
            assertEquals(6, panel.size)
            for (row in panel) assertEquals(6, row.sumOf { it.colSpan })
        }
        assertEquals(listOf("Space", "Super", "YT", "70%", "🖱️", "👋"),
            KeyLayouts.LEFT_PANEL.last().map { it.label })
        val state = ModifierState()
        val gui = KeyLayouts.LEFT_PANEL[4][1]
        state.toggle(gui.modifierId)
        state.toggle(ModifierState.HID_MOD_SHIFT)
        assertEquals(0x08 or 0x02, state.toModifierByte())
        state.toggle(gui.modifierId)
        assertEquals(2, state.toModifierByte())
    }

    @Test fun capsAndStickyHighlightsAreIndependent() {
        val modifiers = panels.flatten().flatten().filter { it.isModifier }
        val state = ModifierState(leftShift = true, leftAlt = true)
        assertEquals(listOf("Shift", "Alt", "⌥"),
            modifiers.filter { it.highlighted(state, false) }.map { it.label })
        state.leftShift = false
        state.leftAlt = false
        assertEquals("Caps", modifiers.single { it.highlighted(state, true) }.label)
        assertTrue(modifiers.none { it.highlighted(state, false) })
    }
}
