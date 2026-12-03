package com.mrskillfull.gelatostock.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeLowStockThreshold(): Flow<Long>
    suspend fun setLowStockThreshold(value: Long)
}
