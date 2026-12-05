package com.technova.mobile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity Room Database untuk menyimpan riwayat perhitungan Electrical Calculator.
 * Menyimpan hasil sekaligus payload peralatan terstruktur agar pengguna
 * dapat membuka kembali atau memuat ulang perhitungan tanpa mengetik dari awal.
 */
@Entity(tableName = "calculation_history")
data class CalculationHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val appliancesSummary: String,
    val appliancesPayload: String,
    val applianceCount: Int,
    val totalPowerWatt: Double,
    val totalPowerKw: Double,
    val dailyEnergyWh: Double,
    val dailyEnergyKwh: Double,
    val safetyPowerVa: Double,
    val recommendedPlnPower: String,
    val userEmail: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
