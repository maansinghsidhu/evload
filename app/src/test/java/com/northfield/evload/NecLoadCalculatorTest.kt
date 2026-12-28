package com.northfield.evload

import com.northfield.evload.domain.calc.NecLoadCalculator
import com.northfield.evload.domain.model.CalcMethod
import com.northfield.evload.domain.model.EvseAmperage
import com.northfield.evload.domain.model.LoadStatus
import com.northfield.evload.domain.model.PanelSurveyInput
import com.northfield.evload.domain.model.ServiceRating
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NecLoadCalculatorTest {
    @Test
    fun `nec 220_82 evaluates first 10kVA at 100 percent and remainder at 40 percent`() {
        val input = PanelSurveyInput(
            serviceRating = ServiceRating.A200,
            calcMethod = CalcMethod.NEC_220_82,
            homeSqFt = 2000, // 6000 VA
            smallApplianceCircuits = 2, // 3000 VA
            hasLaundryCircuit = true, // 1500 VA
            hasElectricRange = true, // 12000 VA
            hasElectricDryer = true, // 5000 VA
            hasWaterHeater = false,
            hasPoolOrSpa = false,
            hvacCoolingVa = 4800,
            electricHeatVa = 2400, // smaller than cooling, ignored per 220.82(C)
            evseAmperage = EvseAmperage.A48, // 48 * 240 * 1.25 = 14400 VA
            evemsEnabled = false,
        )

        val result = NecLoadCalculator.calculate(input)

        // General subtotal = 6000 + 3000 + 1500 + 12000 + 5000 = 27500 VA
        assertEquals(27_500, result.generalSubtotalVa)
        // After demand = 10000 + (17500 * 0.40) = 17000 VA
        assertEquals(17_000, result.generalAfterDemandVa)
        assertEquals(4800, result.hvacVa)
        assertEquals(14_400, result.effectiveEvseVa)
        assertEquals(36_200, result.totalCalculatedVa)
        assertEquals(150.83, result.totalCalculatedAmps, 0.1)
        assertEquals(LoadStatus.PASS, result.status)
        assertTrue(result.passWithoutEvems)
    }

    @Test
    fun `100A panel triggers EVEMS_REQUIRED and passes once EVEMS is enabled`() {
        val base = PanelSurveyInput(
            serviceRating = ServiceRating.A100,
            homeSqFt = 1600,
            smallApplianceCircuits = 2,
            hasLaundryCircuit = true,
            hasElectricRange = true,
            hasElectricDryer = true,
            hvacCoolingVa = 3600,
            evseAmperage = EvseAmperage.A48,
            evemsEnabled = false,
        )

        val withoutEvems = NecLoadCalculator.calculate(base)
        assertFalse(withoutEvems.passWithoutEvems)
        assertTrue(withoutEvems.passWithEvems)
        assertEquals(LoadStatus.EVEMS_REQUIRED, withoutEvems.status)

        val withEvems = NecLoadCalculator.calculate(base.copy(evemsEnabled = true))
        assertEquals(0, withEvems.effectiveEvseVa)
        assertEquals(LoadStatus.PASS, withEvems.status)
    }

    @Test
    fun `nec 220_87 uses 125 percent of 12-month peak kW demand`() {
        val input = PanelSurveyInput(
            serviceRating = ServiceRating.A200,
            calcMethod = CalcMethod.NEC_220_87,
            historicalPeakKw = 20.0, // 20,000 * 1.25 = 25,000 VA
            evseAmperage = EvseAmperage.A40, // 40 * 240 * 1.25 = 12,000 VA
        )

        val result = NecLoadCalculator.calculate(input)
        assertEquals(25_000, result.existingLoadVa)
        assertEquals(37_000, result.totalCalculatedVa)
        assertEquals(LoadStatus.PASS, result.status)
    }

    @Test
    fun `overloaded 100A existing home requires panel upgrade`() {
        val input = PanelSurveyInput(
            serviceRating = ServiceRating.A100,
            homeSqFt = 3500,
            hasElectricRange = true,
            hasElectricDryer = true,
            hasWaterHeater = true,
            hasPoolOrSpa = true,
            electricHeatVa = 15_000,
            evseAmperage = EvseAmperage.A48,
        )
        val result = NecLoadCalculator.calculate(input)
        assertFalse(result.passWithEvems)
        assertEquals(LoadStatus.PANEL_UPGRADE_REQUIRED, result.status)
    }
}
