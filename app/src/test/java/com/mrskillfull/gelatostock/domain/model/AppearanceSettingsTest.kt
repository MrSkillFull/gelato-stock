package com.mrskillfull.gelatostock.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AppearanceSettingsTest {
    @Test
    fun defaultsAreLightThemeAndNormalFont() {
        val defaults = AppearanceSettings()
        assertEquals(AppThemeMode.LIGHT, defaults.themeMode)
        assertEquals(AppFontScale.NORMAL, defaults.fontScale)
        assertEquals(1.0f, defaults.fontScale.multiplier, 0.0001f)
    }

    @Test
    fun fromKeyResolvesKnownValuesAndFallsBackToDefaults() {
        assertEquals(AppThemeMode.LIGHT, AppThemeMode.fromKey("light"))
        assertEquals(AppThemeMode.DARK, AppThemeMode.fromKey("dark"))
        assertEquals(AppThemeMode.SYSTEM, AppThemeMode.fromKey("system"))
        assertEquals(AppThemeMode.LIGHT, AppThemeMode.fromKey(null))
        assertEquals(AppThemeMode.LIGHT, AppThemeMode.fromKey("unknown"))

        assertEquals(AppFontScale.SMALL, AppFontScale.fromKey("small"))
        assertEquals(AppFontScale.NORMAL, AppFontScale.fromKey("normal"))
        assertEquals(AppFontScale.LARGE, AppFontScale.fromKey("large"))
        assertEquals(AppFontScale.EXTRA_LARGE, AppFontScale.fromKey("extra_large"))
        assertEquals(AppFontScale.MAXIMUM, AppFontScale.fromKey("maximum"))
        assertEquals(AppFontScale.NORMAL, AppFontScale.fromKey(null))
        assertEquals(AppFontScale.NORMAL, AppFontScale.fromKey("unknown"))
    }
}
