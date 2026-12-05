package com.technova.mobile.utils

import com.technova.mobile.data.model.ApplianceItem
import com.technova.mobile.data.model.ElectricalCalculationResult
import java.util.Locale

/**
 * logika perhitungan untuk Electrical Calculator.
 */
object ElectricalCalculator {

    const val SAFETY_FACTOR = 1.2
    const val MIN_DURATION_HOURS = 0.0
    const val MAX_DURATION_HOURS = 24.0

    /**
     * daftar template peralatan listrik rumah tangga.
     */
    val PRESET_APPLIANCES: List<ApplianceItem> = listOf(
        ApplianceItem(name = "Lampu LED", powerWatt = 10.0, quantity = 5, durationHoursPerDay = 10.0),
        ApplianceItem(name = "AC 1/2 PK", powerWatt = 400.0, quantity = 1, durationHoursPerDay = 8.0),
        ApplianceItem(name = "Kulkas", powerWatt = 150.0, quantity = 1, durationHoursPerDay = 24.0),
        ApplianceItem(name = "TV LED", powerWatt = 80.0, quantity = 1, durationHoursPerDay = 5.0),
        ApplianceItem(name = "Kipas Angin", powerWatt = 50.0, quantity = 1, durationHoursPerDay = 8.0),
        ApplianceItem(name = "Setrika Listrik", powerWatt = 350.0, quantity = 1, durationHoursPerDay = 1.0),
        ApplianceItem(name = "Rice Cooker", powerWatt = 400.0, quantity = 1, durationHoursPerDay = 2.0),
        ApplianceItem(name = "Mesin Cuci", powerWatt = 350.0, quantity = 1, durationHoursPerDay = 1.5)
    )

    /**
     * memvalidasi satu baris item peralatan listrik.
     */
    fun validateApplianceItem(item: ApplianceItem, index: Int? = null): ValidationUtils.ValidationResult {
        val label = if (index != null) "Peralatan #${index + 1}" else "Peralatan"
        if (item.name.isBlank()) {
            return ValidationUtils.ValidationResult(false, "Nama $label tidak boleh kosong.")
        }
        if (item.effectivePowerWatt <= 0.0) {
            return ValidationUtils.ValidationResult(false, "Daya listrik $label harus lebih dari 0 Watt.")
        }
        if (item.quantity < 1) {
            return ValidationUtils.ValidationResult(false, "Jumlah unit $label minimal 1.")
        }
        if (item.durationHoursPerDay < MIN_DURATION_HOURS || item.durationHoursPerDay > MAX_DURATION_HOURS) {
            return ValidationUtils.ValidationResult(
                false,
                "Durasi pemakaian $label harus berada di antara 0 hingga 24 jam/hari."
            )
        }
        return ValidationUtils.ValidationResult(true)
    }

    /**
     * memvalidasi seluruh daftar peralatan sebelum dilakukan perhitungan.
     */
    fun validateApplianceList(items: List<ApplianceItem>): ValidationUtils.ValidationResult {
        if (items.isEmpty()) {
            return ValidationUtils.ValidationResult(false, "Masukkan minimal satu peralatan listrik.")
        }
        items.forEachIndexed { index, item ->
            val itemResult = validateApplianceItem(item, index)
            if (!itemResult.isValid) {
                return itemResult
            }
        }
        return ValidationUtils.ValidationResult(true)
    }

    /**
     * menjalankan fungsi loop untuk menghitung total daya beban terpasang (P_total),
     * konsumsi energi harian (E_harian), dan rekomendasi batas daya PLN.
     */
    fun calculate(items: List<ApplianceItem>): ElectricalCalculationResult {
        var pTotal = 0.0
        var eHarian = 0.0

        for (item in items) {
            val daya = item.effectivePowerWatt
            val jumlah = item.quantity
            val durasi = item.durationHoursPerDay

            pTotal += (daya * jumlah)
            eHarian += (daya * jumlah * durasi)
        }

        val totalPowerKw = pTotal / 1000.0
        val dailyEnergyKwh = eHarian / 1000.0
        val safetyPowerVa = pTotal * SAFETY_FACTOR
        val recommendedPln = determinePlnRecommendation(pTotal)

        val formattedSummary = buildString {
            appendLine("Total Daya Beban: ${formatNumber(pTotal)} Watt (${formatDecimal(totalPowerKw)} kW)")
            appendLine("Total Energi Harian: ${formatNumber(eHarian)} Wh/hari (${formatDecimal(dailyEnergyKwh)} kWh/hari)")
            append("Daya Listrik PLN Disarankan: $recommendedPln")
        }

        return ElectricalCalculationResult(
            items = items,
            totalPowerWatt = pTotal,
            totalPowerKw = totalPowerKw,
            dailyEnergyWh = eHarian,
            dailyEnergyKwh = dailyEnergyKwh,
            safetyPowerVa = safetyPowerVa,
            recommendedPlnPower = recommendedPln,
            formattedSummary = formattedSummary
        )
    }

    /**
     * menentukan rekomendasi batas daya langganan PLN berdasarkan total beban + safety factor 20%.
     */
    fun determinePlnRecommendation(totalPowerWatt: Double): String {
        val pSafety = totalPowerWatt * SAFETY_FACTOR
        return when {
            pSafety <= 450.0 -> "450 VA"
            pSafety <= 900.0 -> "900 VA"
            pSafety <= 1300.0 -> "1300 VA"
            else -> "2200 VA / lebih"
        }
    }

    /**
     * membentuk ringkasan teks daftar peralatan yang mudah dibaca pada daftar riwayat.
     */
    fun buildHumanReadableSummary(items: List<ApplianceItem>): String {
        if (items.isEmpty()) return "-"
        return items.joinToString(separator = ", ") { item ->
            val wattStr = formatNumber(item.effectivePowerWatt)
            val jamStr = formatNumber(item.durationHoursPerDay)
            "${item.name.trim()} (${item.quantity}x @ ${wattStr}W, ${jamStr}j)"
        }
    }

    private fun formatNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }

    private fun formatDecimal(value: Double): String {
        return String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
    }

    /**
     * serializer ringan tanpa dependensi framework Android untuk menyimpan dan memulihkan
     * daftar ApplianceItem ke/dari kolom String di Room Database.
     */
    object ApplianceSerializer {
        private const val FIELD_SEPARATOR = '|'
        private const val LINE_SEPARATOR = '\n'

        fun serialize(items: List<ApplianceItem>): String {
            return items.joinToString(separator = LINE_SEPARATOR.toString()) { item ->
                listOf(
                    escape(item.name),
                    item.powerWatt.toString(),
                    item.quantity.toString(),
                    item.durationHoursPerDay.toString(),
                    item.voltageVolt?.toString().orEmpty(),
                    item.currentAmpere?.toString().orEmpty()
                ).joinToString(separator = FIELD_SEPARATOR.toString())
            }
        }

        fun deserialize(payload: String): List<ApplianceItem> {
            if (payload.isBlank()) return emptyList()
            val lines = splitEscaped(payload, LINE_SEPARATOR)
            return lines.mapNotNull { line ->
                if (line.isEmpty()) return@mapNotNull null
                val parts = splitEscaped(line, FIELD_SEPARATOR)
                if (parts.size < 4) return@mapNotNull null

                val name = unescape(parts[0])
                val powerWatt = parts[1].toDoubleOrNull() ?: 0.0
                val quantity = parts[2].toIntOrNull() ?: 1
                val duration = parts[3].toDoubleOrNull() ?: 0.0
                val voltage = parts.getOrNull(4)?.takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                val current = parts.getOrNull(5)?.takeIf { it.isNotEmpty() }?.toDoubleOrNull()

                ApplianceItem(
                    name = name,
                    powerWatt = powerWatt,
                    quantity = quantity,
                    durationHoursPerDay = duration,
                    voltageVolt = voltage,
                    currentAmpere = current
                )
            }
        }

        private fun escape(raw: String): String {
            val sb = StringBuilder(raw.length)
            for (ch in raw) {
                when (ch) {
                    '\\' -> sb.append("\\\\")
                    '|' -> sb.append("\\|")
                    '\n' -> sb.append("\\n")
                    '\r' -> sb.append("\\r")
                    else -> sb.append(ch)
                }
            }
            return sb.toString()
        }

        private fun unescape(escaped: String): String {
            val sb = StringBuilder(escaped.length)
            var i = 0
            while (i < escaped.length) {
                val ch = escaped[i]
                if (ch == '\\' && i + 1 < escaped.length) {
                    when (val next = escaped[i + 1]) {
                        '\\' -> sb.append('\\')
                        '|' -> sb.append('|')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        else -> sb.append(next)
                    }
                    i += 2
                } else {
                    sb.append(ch)
                    i++
                }
            }
            return sb.toString()
        }

        private fun splitEscaped(input: String, delimiter: Char): List<String> {
            val result = mutableListOf<String>()
            val current = StringBuilder()
            var isEscaped = false

            for (ch in input) {
                if (isEscaped) {
                    current.append('\\').append(ch)
                    isEscaped = false
                } else if (ch == '\\') {
                    isEscaped = true
                } else if (ch == delimiter) {
                    result.add(current.toString())
                    current.clear()
                } else {
                    current.append(ch)
                }
            }
            if (isEscaped) {
                current.append('\\')
            }
            result.add(current.toString())
            return result
        }
    }
}
