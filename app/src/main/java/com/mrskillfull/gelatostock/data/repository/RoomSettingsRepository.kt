package com.mrskillfull.gelatostock.data.repository

import com.mrskillfull.gelatostock.data.local.AppDatabase
import com.mrskillfull.gelatostock.data.local.entity.AppSettingsEntity
import com.mrskillfull.gelatostock.domain.model.DEFAULT_LOW_STOCK_THRESHOLD
import com.mrskillfull.gelatostock.domain.model.SettingsRules
import com.mrskillfull.gelatostock.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged

class RoomSettingsRepository(private val database: AppDatabase) : SettingsRepository {
    override fun observeLowStockThreshold() = database.settingsDao().observe()
        .map { (it ?: DEFAULT_LOW_STOCK_THRESHOLD).also(SettingsRules::validateThreshold) }.distinctUntilChanged()

    override suspend fun setLowStockThreshold(value: Long) {
        SettingsRules.validateThreshold(value)
        database.settingsDao().write(AppSettingsEntity(lowStockThreshold = value))
    }
}
