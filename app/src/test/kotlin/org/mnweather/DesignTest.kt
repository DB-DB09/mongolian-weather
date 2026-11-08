package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.AppSettings
import org.mnweather.data.AppTheme
import org.mnweather.data.DesignStyle
import org.mnweather.data.withDesign
import org.mnweather.data.withTheme

class DesignTest {
    @Test fun availability() {
        assertTrue(DesignStyle.LINEAR.availableWith(AppTheme.OLED))
        assertFalse(DesignStyle.LINEAR.availableWith(AppTheme.DARK))
        assertFalse(DesignStyle.LINEAR.availableWith(AppTheme.LIGHT))
        AppTheme.entries.forEach {
            assertTrue(DesignStyle.MATERIAL3.availableWith(it))
        }
    }

    @Test fun switchingThemeDropsAnUnsupportedDesign() {
        val linear = AppSettings(theme = AppTheme.OLED, design = DesignStyle.LINEAR)
        assertEquals(DesignStyle.MATERIAL3, linear.withTheme(AppTheme.LIGHT).design)
        val material = AppSettings(theme = AppTheme.OLED, design = DesignStyle.MATERIAL3)
        assertEquals(DesignStyle.MATERIAL3, material.withTheme(AppTheme.LIGHT).design)
    }

    @Test fun unsupportedDesignIsIgnored() {
        val dark = AppSettings(theme = AppTheme.DARK)
        assertEquals(DesignStyle.MATERIAL3, dark.withDesign(DesignStyle.LINEAR).design)
        val oled = AppSettings(theme = AppTheme.OLED)
        assertEquals(DesignStyle.LINEAR, oled.withDesign(DesignStyle.LINEAR).design)
    }
}
