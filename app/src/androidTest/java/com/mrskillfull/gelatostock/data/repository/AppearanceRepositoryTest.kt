package com.mrskillfull.gelatostock.data.repository

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mrskillfull.gelatostock.domain.model.AppFontScale
import com.mrskillfull.gelatostock.domain.model.AppThemeMode
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppearanceRepositoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val prefsName = "test_appearance_${System.nanoTime()}"

    @Before
    fun cleanBefore() {
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun cleanAfter() {
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun defaultsAndPersistenceAcrossInstances() {
        val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val first = SharedPreferencesAppearanceRepository(prefs)
        assertEquals(AppThemeMode.LIGHT, first.settings.value.themeMode)
        assertEquals(AppFontScale.NORMAL, first.settings.value.fontScale)

        first.setThemeMode(AppThemeMode.DARK)
        first.setFontScale(AppFontScale.EXTRA_LARGE)

        val second = SharedPreferencesAppearanceRepository(prefs)
        assertEquals(AppThemeMode.DARK, second.settings.value.themeMode)
        assertEquals(AppFontScale.EXTRA_LARGE, second.settings.value.fontScale)
    }
}
