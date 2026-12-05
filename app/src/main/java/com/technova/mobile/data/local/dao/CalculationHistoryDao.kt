package com.technova.mobile.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.technova.mobile.data.local.entity.CalculationHistoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object untuk operasi CRUD riwayat perhitungan daya listrik.
 */
@Dao
interface CalculationHistoryDao {

    @Query("SELECT * FROM calculation_history ORDER BY createdAt DESC")
    fun getAllHistory(): Flow<List<CalculationHistoryEntity>>

    @Query("SELECT * FROM calculation_history WHERE userEmail = :email ORDER BY createdAt DESC")
    fun getHistoryByUser(email: String): Flow<List<CalculationHistoryEntity>>

    @Query("SELECT * FROM calculation_history WHERE id = :id LIMIT 1")
    suspend fun getHistoryById(id: Long): CalculationHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: CalculationHistoryEntity): Long

    @Delete
    suspend fun delete(history: CalculationHistoryEntity)

    @Query("DELETE FROM calculation_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM calculation_history")
    suspend fun deleteAll()
}
