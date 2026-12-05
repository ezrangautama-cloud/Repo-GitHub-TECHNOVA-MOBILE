package com.technova.mobile.data.model

/**
 * representasi satu baris peralatan listrik pada Electrical Calculator.
 */
data class ApplianceItem(
    val name: String,
    val powerWatt: Double = 0.0,
    val quantity: Int = 1,
    val durationHoursPerDay: Double = 0.0,
    val voltageVolt: Double? = null,
    val currentAmpere: Double? = null
) {
    /**
     * Daya efektif per unit alat dalam Watt.
     */
    val effectivePowerWatt: Double
        get() = when {
            powerWatt > 0.0 -> powerWatt
            voltageVolt != null && currentAmpere != null -> voltageVolt * currentAmpere
            else -> 0.0
        }

    /**
     * Total daya terpasang untuk item ini: Daya (Watt) x Jumlah Unit.
     */
    val totalPowerWatt: Double
        get() = effectivePowerWatt * quantity

    /**
     * Estimasi konsumsi energi harian untuk item ini dalam Wh/hari
     */
    val dailyEnergyWh: Double
        get() = effectivePowerWatt * quantity * durationHoursPerDay

    /**
     * Estimasi konsumsi energi harian untuk item ini dalam kWh/hari.
     */
    val dailyEnergyKwh: Double
        get() = dailyEnergyWh / 1000.0

    companion object {
        /**
         * Membuat item peralatan menggunakan Tegangan (Volt) dan Arus (Ampere).
         */
        fun fromVoltageAndCurrent(
            name: String,
            voltageVolt: Double,
            currentAmpere: Double,
            quantity: Int = 1,
            durationHoursPerDay: Double
        ): ApplianceItem {
            return ApplianceItem(
                name = name,
                powerWatt = voltageVolt * currentAmpere,
                quantity = quantity,
                durationHoursPerDay = durationHoursPerDay,
                voltageVolt = voltageVolt,
                currentAmpere = currentAmpere
            )
        }
    }
}

/**
 * Hasil perhitungan beban daya listrik dan estimasi konsumsi energi harian rumah tangga.
 */
data class ElectricalCalculationResult(
    val items: List<ApplianceItem>,
    val totalPowerWatt: Double,
    val totalPowerKw: Double,
    val dailyEnergyWh: Double,
    val dailyEnergyKwh: Double,
    val safetyPowerVa: Double,
    val recommendedPlnPower: String,
    val formattedSummary: String
)
