package com.technova.mobile.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.technova.mobile.data.local.dao.CalculationHistoryDao
import com.technova.mobile.data.local.entity.CalculationHistoryEntity

/**
 * Konfigurasi utama Room Database untuk aplikasi TECHNOVA Mobile.
 */
@Database(
    entities = [CalculationHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TechnovaDatabase : RoomDatabase() {

    abstract fun calculationHistoryDao(): CalculationHistoryDao

    companion object {
        private const val DATABASE_NAME = "technova_mobile.db"

        @Volatile
        private var INSTANCE: TechnovaDatabase? = null

        fun getInstance(context: Context): TechnovaDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    TechnovaDatabase::class.java,
                    DATABASE_NAME
                ).build().also { INSTANCE = it }
            }
        }
    }
}
