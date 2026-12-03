package com.mrskillfull.gelatostock.di

import android.content.Context
import androidx.room.Room
import com.mrskillfull.gelatostock.data.local.AppDatabase
import com.mrskillfull.gelatostock.data.local.MIGRATION_1_2
import com.mrskillfull.gelatostock.data.local.MIGRATION_2_3
import com.mrskillfull.gelatostock.data.local.MIGRATION_3_4
import com.mrskillfull.gelatostock.data.local.MIGRATION_4_5
import com.mrskillfull.gelatostock.domain.repository.CorrectionRepository
import com.mrskillfull.gelatostock.data.repository.RoomCorrectionRepository
import com.mrskillfull.gelatostock.data.repository.RoomSaleRepository
import com.mrskillfull.gelatostock.domain.repository.SaleRepository
import com.mrskillfull.gelatostock.data.repository.RoomProductionRepository
import com.mrskillfull.gelatostock.data.repository.RoomStockRepository
import com.mrskillfull.gelatostock.domain.repository.ProductionRepository
import com.mrskillfull.gelatostock.domain.repository.StockRepository
import com.mrskillfull.gelatostock.data.local.dao.FlavorDao
import com.mrskillfull.gelatostock.data.repository.RoomFlavorRepository
import com.mrskillfull.gelatostock.domain.repository.FlavorRepository
import com.mrskillfull.gelatostock.domain.repository.HistoryRepository
import com.mrskillfull.gelatostock.data.repository.RoomHistoryRepository

class AppContainer(context: Context) {
    private val applicationContext = context.applicationContext

    val database: AppDatabase by lazy {
        Room.databaseBuilder(applicationContext, AppDatabase::class.java, "2lopes.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, com.mrskillfull.gelatostock.data.local.MIGRATION_5_6)
            .build()
    }

    val flavorDao: FlavorDao by lazy { database.flavorDao() }
    val settingsRepository: com.mrskillfull.gelatostock.domain.repository.SettingsRepository by lazy { com.mrskillfull.gelatostock.data.repository.RoomSettingsRepository(database) }
    val appearanceRepository: com.mrskillfull.gelatostock.domain.repository.AppearanceRepository by lazy { com.mrskillfull.gelatostock.data.repository.SharedPreferencesAppearanceRepository(applicationContext) }
    val flavorRepository: FlavorRepository by lazy { RoomFlavorRepository(database) }
    val productionRepository: ProductionRepository by lazy { RoomProductionRepository(database) }
    val stockRepository: StockRepository by lazy { RoomStockRepository(database) }
    val saleRepository: SaleRepository by lazy { RoomSaleRepository(database) }
    val historyRepository: HistoryRepository by lazy { RoomHistoryRepository(database) }
    val correctionRepository: CorrectionRepository by lazy { RoomCorrectionRepository(database) }
    val backupRepository: com.mrskillfull.gelatostock.domain.repository.BackupRepository by lazy { com.mrskillfull.gelatostock.data.backup.RoomBackupRepository(database) }
}
