package com.technova.mobile.data.repository

import android.content.Context
import com.technova.mobile.data.local.TechnovaDatabase
import com.technova.mobile.data.local.dao.CalculationHistoryDao
import com.technova.mobile.data.local.entity.CalculationHistoryEntity
import com.technova.mobile.data.model.ApplianceItem
import com.technova.mobile.data.model.ElectricalCalculationResult
import com.technova.mobile.data.preference.SessionManager
import com.technova.mobile.utils.ElectricalCalculator
import com.technova.mobile.utils.ValidationUtils
import kotlinx.coroutines.flow.Flow

/**
 * Repository untuk mengelola logika perhitungan Electrical Calculator dan
 * penyimpanan riwayat perhitungan ke Room Database.
 */
class CalculatorRepository(
    context: Context,
    private val historyDao: CalculationHistoryDao = TechnovaDatabase.getInstance(context).calculationHistoryDao(),
    private val sessionManager: SessionManager = SessionManager(context)
) {

    /**
     * validasi seluruh daftar peralatan sebelum dihitung.
     */
    fun validateInputs(items: List<ApplianceItem>): ValidationUtils.ValidationResult {
        return ElectricalCalculator.validateApplianceList(items)
    }

    /**
     * menghitung total beban daya dan energi harian tanpa menyimpan ke database.
     */
    fun calculate(items: List<ApplianceItem>): ElectricalCalculationResult {
        return ElectricalCalculator.calculate(items)
    }

    /**
     * menjalankan perhitungan dan menyimpan hasilnya ke Room Database.
     */
    suspend fun calculateAndSave(
        items: List<ApplianceItem>,
        title: String = "Perhitungan Daya Rumah"
    ): Pair<ElectricalCalculationResult, Long> {
        val result = ElectricalCalculator.calculate(items)
        val insertedId = saveResult(result, title)
        return result to insertedId
    }

    /**
     * menyimpan hasil perhitungan ElectricalCalculationResult ke Room Database.
     */
    suspend fun saveResult(
        result: ElectricalCalculationResult,
        title: String = "Perhitungan Daya Rumah"
    ): Long {
        val cleanTitle = title.trim().ifEmpty { "Perhitungan Daya Rumah" }
        val entity = CalculationHistoryEntity(
            title = cleanTitle,
            appliancesSummary = ElectricalCalculator.buildHumanReadableSummary(result.items),
            appliancesPayload = ElectricalCalculator.ApplianceSerializer.serialize(result.items),
            applianceCount = result.items.size,
            totalPowerWatt = result.totalPowerWatt,
            totalPowerKw = result.totalPowerKw,
            dailyEnergyWh = result.dailyEnergyWh,
            dailyEnergyKwh = result.dailyEnergyKwh,
            safetyPowerVa = result.safetyPowerVa,
            recommendedPlnPower = result.recommendedPlnPower,
            userEmail = sessionManager.getUserEmail()
        )
        return historyDao.insert(entity)
    }

    /**
     * mengamati riwayat perhitungan secara reaktif (terbaru di atas).
     */
    fun getAllHistory(): Flow<List<CalculationHistoryEntity>> {
        return historyDao.getAllHistory()
    }

    /**
     * mengamati riwayat perhitungan milik pengguna yang sedang login,
     * atau seluruh riwayat jika sesi email belum tersedia.
     */
    fun getCurrentUserHistory(): Flow<List<CalculationHistoryEntity>> {
        val email = sessionManager.getUserEmail()
        return if (!email.isNullOrBlank()) {
            historyDao.getHistoryByUser(email)
        } else {
            historyDao.getAllHistory()
        }
    }

    /**
     * mengambil satu entitas riwayat berdasarkan ID.
     */
    suspend fun getHistoryById(id: Long): CalculationHistoryEntity? {
        return historyDao.getHistoryById(id)
    }

    /**
     * memulihkan daftar ApplianceItem dari entri riwayat agar pengguna bisa memuat
     * ulang input perhitungan sebelumnya tanpa mengetik ulang dari awal.
     */
    fun restoreAppliances(history: CalculationHistoryEntity): List<ApplianceItem> {
        return ElectricalCalculator.ApplianceSerializer.deserialize(history.appliancesPayload)
    }

    suspend fun deleteHistory(history: CalculationHistoryEntity) {
        historyDao.delete(history)
    }

    suspend fun deleteHistoryById(id: Long) {
        historyDao.deleteById(id)
    }

    suspend fun clearAllHistory() {
        historyDao.deleteAll()
    }
}
