package com.mrskillfull.gelatostock.data.repository

import com.mrskillfull.gelatostock.data.local.AppDatabase
import com.mrskillfull.gelatostock.domain.repository.StockRepository

class RoomStockRepository(database: AppDatabase) : StockRepository {
    private val dao = database.stockDao()
    override fun observeAll() = dao.observeAll()
    override fun observeQuantity(flavorId: Long) = dao.observeQuantity(flavorId)
}
