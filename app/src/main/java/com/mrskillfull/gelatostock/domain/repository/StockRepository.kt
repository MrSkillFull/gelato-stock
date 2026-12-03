package com.mrskillfull.gelatostock.domain.repository

import com.mrskillfull.gelatostock.domain.model.FlavorStock
import kotlinx.coroutines.flow.Flow

interface StockRepository {
    fun observeAll(): Flow<List<FlavorStock>>
    fun observeQuantity(flavorId: Long): Flow<Long>
}
