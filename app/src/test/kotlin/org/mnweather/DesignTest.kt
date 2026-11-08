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
        assertTrue(DesignStyle.CARDBOARD.availableWith(AppTheme.LIGHT))
        assertFalse(DesignStyle.CARDBOARD.availableWith(AppTheme.OLED))
        AppTheme.entries.forEach {
            assertTrue(DesignStyle.MATERIAL3.availableWith(it))
            assertTrue(DesignStyle.RETRO.availableWith(it))
        }
    }

    @Test fun switchingThemeDropsAnUnsupportedDesign() {
        val linear = AppSettings(theme = AppTheme.OLED, design = DesignStyle.LINEAR)
        assertEquals(DesignStyle.MATERIAL3, linear.withTheme(AppTheme.LIGHT).design)
        val retro = AppSettings(theme = AppTheme.OLED, design = DesignStyle.RETRO)
        assertEquals(DesignStyle.RETRO, retro.withTheme(AppTheme.LIGHT).design)
    }

    @Test fun unsupportedDesignIsIgnored() {
        val dark = AppSettings(theme = AppTheme.DARK)
        assertEquals(DesignStyle.MATERIAL3, dark.withDesign(DesignStyle.CARDBOARD).design)
        val light = AppSettings(theme = AppTheme.LIGHT)
        assertEquals(DesignStyle.CARDBOARD, light.withDesign(DesignStyle.CARDBOARD).design)
    }
}
