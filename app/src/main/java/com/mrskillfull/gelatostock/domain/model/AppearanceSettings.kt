package com.mrskillfull.gelatostock.domain.model

enum class AppThemeMode(val key: String, val label: String) {
    LIGHT("light", "Claro"),
    DARK("dark", "Escuro"),
    SYSTEM("system", "Seguir sistema");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

enum class AppFontScale(val key: String, val label: String, val multiplier: Float) {
    SMALL("small", "Pequeno", 0.85f),
    NORMAL("normal", "Padrão", 1.0f),
    LARGE("large", "Grande", 1.15f),
    EXTRA_LARGE("extra_large", "Muito grande", 1.30f),
    MAXIMUM("maximum", "Máximo", 1.45f);

    companion object {
        fun fromKey(key: String?): AppFontScale =
            entries.firstOrNull { it.key == key } ?: NORMAL
    }
}

data class AppearanceSettings(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val fontScale: AppFontScale = AppFontScale.NORMAL,
)
