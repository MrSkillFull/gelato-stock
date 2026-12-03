package com.mrskillfull.gelatostock.presentation.settings

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mrskillfull.gelatostock.data.local.AppDatabase
import com.mrskillfull.gelatostock.data.repository.RoomSettingsRepository
import com.mrskillfull.gelatostock.data.repository.SharedPreferencesAppearanceRepository
import com.mrskillfull.gelatostock.domain.model.AppFontScale
import com.mrskillfull.gelatostock.domain.model.AppThemeMode
import com.mrskillfull.gelatostock.ui.theme._2LopesTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var db: AppDatabase
    private lateinit var appearanceRepo: SharedPreferencesAppearanceRepository
    private lateinit var viewModel: SettingsViewModel
    private val prefsName = "settings_screen_test_${System.nanoTime()}"

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        appearanceRepo = SharedPreferencesAppearanceRepository(
            context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        )
        viewModel = SettingsViewModel(RoomSettingsRepository(db), appearanceRepo)

        compose.activityRule.scenario.onActivity { activity ->
            activity.setContent {
                val state by viewModel.state.collectAsStateWithLifecycle()
                _2LopesTheme(
                    darkTheme = state.themeMode == AppThemeMode.DARK,
                    fontScale = state.fontScale.multiplier
                ) {
                    SettingsScreen(
                        state = state,
                        onChange = viewModel::change,
                        onSave = viewModel::save,
                        onRetry = viewModel::reload,
                        onThemeChange = viewModel::selectThemeMode,
                        onFontScaleChange = viewModel::selectFontScale
                    )
                }
            }
        }
    }

    @After
    fun tearDown() {
        db.close()
        InstrumentationRegistry.getInstrumentation().targetContext
            .getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun lightThemeAndNormalFontAreDefaultsAndUserCanChangeBoth() {
        compose.onNodeWithTag("theme-light").performScrollTo().assertIsSelected()
        compose.onNodeWithTag("font-scale-normal").performScrollTo().assertIsSelected()

        compose.onNodeWithTag("theme-dark").performScrollTo().performClick()
        compose.onNodeWithTag("font-scale-large").performScrollTo().performClick()

        compose.onNodeWithTag("theme-dark").performScrollTo().assertIsSelected()
        compose.onNodeWithTag("font-scale-large").performScrollTo().assertIsSelected()
        assertEquals(AppThemeMode.DARK, appearanceRepo.settings.value.themeMode)
        assertEquals(AppFontScale.LARGE, appearanceRepo.settings.value.fontScale)
    }
}
