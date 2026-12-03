package com.mrskillfull.gelatostock.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mrskillfull.gelatostock.data.local.dao.FlavorDao
import com.mrskillfull.gelatostock.data.local.entity.FlavorEntity
import com.mrskillfull.gelatostock.data.local.entity.ProductionSessionEntity
import com.mrskillfull.gelatostock.data.local.entity.ProductionItemEntity
import com.mrskillfull.gelatostock.data.local.entity.StockMovementEntity
import com.mrskillfull.gelatostock.data.local.dao.ProductionDao
import com.mrskillfull.gelatostock.data.local.dao.StockDao
import com.mrskillfull.gelatostock.data.local.dao.SaleDao
import com.mrskillfull.gelatostock.data.local.dao.HistoryDao
import com.mrskillfull.gelatostock.data.local.entity.SaleEntity
import com.mrskillfull.gelatostock.data.local.entity.SaleItemEntity
import com.mrskillfull.gelatostock.data.local.entity.CorrectionEntity
import com.mrskillfull.gelatostock.data.local.entity.CorrectionItemEntity
import com.mrskillfull.gelatostock.data.local.dao.CorrectionDao

@Database(entities = [com.mrskillfull.gelatostock.data.local.entity.AppSettingsEntity::class, FlavorEntity::class, ProductionSessionEntity::class, ProductionItemEntity::class, StockMovementEntity::class, SaleEntity::class, SaleItemEntity::class, CorrectionEntity::class, CorrectionItemEntity::class], version = 6, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun settingsDao(): com.mrskillfull.gelatostock.data.local.dao.SettingsDao
    abstract fun backupDao(): com.mrskillfull.gelatostock.data.local.dao.BackupDao
    abstract fun correctionDao(): CorrectionDao
    abstract fun historyDao(): HistoryDao
    abstract fun flavorDao(): FlavorDao
    abstract fun productionDao(): ProductionDao
    abstract fun stockDao(): StockDao
    abstract fun saleDao(): SaleDao
}
