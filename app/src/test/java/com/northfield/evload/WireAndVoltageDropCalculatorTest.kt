package com.northfield.evload

import com.northfield.evload.domain.calc.WireAndVoltageDropCalculator
import com.northfield.evload.domain.model.ConductorMaterial
import com.northfield.evload.domain.model.EvseAmperage
import com.northfield.evload.domain.model.PanelSurveyInput
import com.northfield.evload.domain.model.WiringMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WireAndVoltageDropCalculatorTest {
    @Test
    fun `48A EVSE selects 60A breaker and 6 AWG copper in EMT vs 4 AWG in NM-B`() {
        val emtInput = PanelSurveyInput(
            evseAmperage = EvseAmperage.A48,
            conductorMaterial = ConductorMaterial.COPPER,
            wiringMethod = WiringMethod.EMT_CONDUIT,
            oneWayRunFeet = 40,
        )
        val emtResult = WireAndVoltageDropCalculator.calculate(emtInput)
        assertEquals(60, emtResult.requiredBreakerAmps)
        assertEquals("6 AWG", emtResult.selectedAwg)
        assertEquals("10 AWG", emtResult.groundAwg)
        assertTrue(emtResult.meetsNec3Percent)

        val nmbResult = WireAndVoltageDropCalculator.calculate(
            emtInput.copy(wiringMethod = WiringMethod.NMB_ROMEX),
        )
        assertEquals(60, nmbResult.requiredBreakerAmps)
        assertEquals("4 AWG", nmbResult.selectedAwg)
        assertFalse(nmbResult.upsizedForVoltageDrop)
    }

    @Test
    fun `long 180ft 48A run auto-upsizes to maintain 3 percent voltage drop`() {
        val longRun = PanelSurveyInput(
            evseAmperage = EvseAmperage.A48,
            conductorMaterial = ConductorMaterial.COPPER,
            wiringMethod = WiringMethod.EMT_CONDUIT,
            oneWayRunFeet = 180,
            autoUpsizeForVoltageDrop = true,
        )
        val upsized = WireAndVoltageDropCalculator.calculate(longRun)
        assertTrue(upsized.upsizedForVoltageDrop)
        assertTrue(upsized.meetsNec3Percent)
        assertTrue(upsized.voltageDropPercent <= 3.0)

        val noUpsize = WireAndVoltageDropCalculator.calculate(
            longRun.copy(autoUpsizeForVoltageDrop = false),
        )
        assertEquals("6 AWG", noUpsize.selectedAwg)
        assertFalse(noUpsize.meetsNec3Percent)
    }

    @Test
    fun `nm-b with aluminum safely falls back to copper with trade warning`() {
        val result = WireAndVoltageDropCalculator.calculate(
            PanelSurveyInput(
                evseAmperage = EvseAmperage.A40,
                conductorMaterial = ConductorMaterial.ALUMINUM,
                wiringMethod = WiringMethod.NMB_ROMEX,
                oneWayRunFeet = 35,
            ),
        )
        assertEquals(ConductorMaterial.COPPER, result.conductorMaterial)
        assertNotNull(result.warningNote)
    }
}
