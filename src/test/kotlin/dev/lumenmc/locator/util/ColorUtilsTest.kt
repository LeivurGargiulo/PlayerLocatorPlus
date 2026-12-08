package dev.lumenmc.locator.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ColorUtilsTest {
    @Test
    fun primaryColorsStayInTheirChannel() {
        assertEquals(0xFF0000, ColorUtils.hslToColor(0f, 1f, 0.5f))
        assertEquals(0x00FF00, ColorUtils.hslToColor(120f, 1f, 0.5f))
        assertEquals(0x0000FF, ColorUtils.hslToColor(240f, 1f, 0.5f))
    }
}
