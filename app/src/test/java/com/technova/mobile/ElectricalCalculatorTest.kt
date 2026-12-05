package com.technova.mobile

import com.technova.mobile.data.model.ApplianceItem
import com.technova.mobile.utils.ElectricalCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ElectricalCalculatorTest {

    @Test
    fun calculate_pdfHouseholdExample_matchesExpectedOutput() {
        val items = listOf(
            ApplianceItem(name = "Lampu LED", powerWatt = 10.0, quantity = 5, durationHoursPerDay = 10.0),
            ApplianceItem(name = "AC 1/2 PK", powerWatt = 400.0, quantity = 1, durationHoursPerDay = 8.0),
            ApplianceItem(name = "Kulkas", powerWatt = 150.0, quantity = 1, durationHoursPerDay = 24.0)
        )

        val result = ElectricalCalculator.calculate(items)

        assertEquals(600.0, result.totalPowerWatt, 0.001)
        assertEquals(0.6, result.totalPowerKw, 0.001)
        assertEquals(7300.0, result.dailyEnergyWh, 0.001)
        assertEquals(7.3, result.dailyEnergyKwh, 0.001)
        assertEquals(720.0, result.safetyPowerVa, 0.001)
        assertEquals("900 VA", result.recommendedPlnPower)
    }

    @Test
    fun applianceFromVoltageAndCurrent_calculatesEffectivePowerCorrectly() {
        val item = ApplianceItem.fromVoltageAndCurrent(
            name = "Pompa Air",
            voltageVolt = 220.0,
            currentAmpere = 2.5,
            quantity = 1,
            durationHoursPerDay = 2.0
        )

        assertEquals(550.0, item.effectivePowerWatt, 0.001)
        assertEquals(1100.0, item.dailyEnergyWh, 0.001)
        assertEquals(1.1, item.dailyEnergyKwh, 0.001)

        val directFromViOnly = ApplianceItem(
            name = "Alat DC",
            powerWatt = 0.0,
            quantity = 2,
            durationHoursPerDay = 4.0,
            voltageVolt = 12.0,
            currentAmpere = 5.0
        )
        assertEquals(60.0, directFromViOnly.effectivePowerWatt, 0.001)
        assertEquals(120.0, directFromViOnly.totalPowerWatt, 0.001)
    }

    @Test
    fun determinePlnRecommendation_allThresholds_returnsExpectedPlnTier() {
        // 375 * 1.2 = 450 VA -> 450 VA
        assertEquals("450 VA", ElectricalCalculator.determinePlnRecommendation(375.0))
        // 750 * 1.2 = 900 VA -> 900 VA
        assertEquals("900 VA", ElectricalCalculator.determinePlnRecommendation(750.0))
        // 1000 * 1.2 = 1200 VA -> 1300 VA
        assertEquals("1300 VA", ElectricalCalculator.determinePlnRecommendation(1000.0))
        // 1100 * 1.2 = 1320 VA -> 2200 VA / lebih
        assertEquals("2200 VA / lebih", ElectricalCalculator.determinePlnRecommendation(1100.0))
    }

    @Test
    fun validateApplianceList_invalidInputs_returnsFailure() {
        assertFalse(ElectricalCalculator.validateApplianceList(emptyList()).isValid)

        val blankName = listOf(ApplianceItem(name = " ", powerWatt = 100.0, quantity = 1, durationHoursPerDay = 2.0))
        assertFalse(ElectricalCalculator.validateApplianceList(blankName).isValid)

        val zeroPower = listOf(ApplianceItem(name = "Lampu", powerWatt = 0.0, quantity = 1, durationHoursPerDay = 2.0))
        assertFalse(ElectricalCalculator.validateApplianceList(zeroPower).isValid)

        val invalidDuration = listOf(ApplianceItem(name = "Lampu", powerWatt = 10.0, quantity = 1, durationHoursPerDay = 25.0))
        assertFalse(ElectricalCalculator.validateApplianceList(invalidDuration).isValid)

        val valid = listOf(ApplianceItem(name = "Lampu", powerWatt = 10.0, quantity = 1, durationHoursPerDay = 10.0))
        assertTrue(ElectricalCalculator.validateApplianceList(valid).isValid)
    }

    @Test
    fun applianceSerializer_roundTripWithSpecialCharacters_preservesAllFields() {
        val original = listOf(
            ApplianceItem(name = "AC | Kamar 1\\Utama", powerWatt = 400.0, quantity = 1, durationHoursPerDay = 8.0),
            ApplianceItem.fromVoltageAndCurrent(
                name = "Adaptor\nLab",
                voltageVolt = 220.0,
                currentAmpere = 1.5,
                quantity = 2,
                durationHoursPerDay = 3.5
            )
        )

        val payload = ElectricalCalculator.ApplianceSerializer.serialize(original)
        val restored = ElectricalCalculator.ApplianceSerializer.deserialize(payload)

        assertEquals(original, restored)
    }
}
