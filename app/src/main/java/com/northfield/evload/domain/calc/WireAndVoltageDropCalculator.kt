package com.northfield.evload.domain.calc

import com.northfield.evload.domain.model.ConductorMaterial
import com.northfield.evload.domain.model.PanelSurveyInput
import com.northfield.evload.domain.model.WireSizingResult
import com.northfield.evload.domain.model.WiringMethod
import kotlin.math.ceil

object WireAndVoltageDropCalculator {
    private data class ConductorSpec(
        val awg: String,
        val circularMils: Double,
        val copper75Amp: Int,
        val copper60Amp: Int,
        val aluminum75Amp: Int,
        val conduitSize: String,
    )

    private val conductorTable = listOf(
        ConductorSpec("12 AWG", 6530.0, 25, 20, 20, "1/2\""),
        ConductorSpec("10 AWG", 10380.0, 35, 30, 30, "1/2\""),
        ConductorSpec("8 AWG", 16510.0, 50, 40, 40, "3/4\""),
        ConductorSpec("6 AWG", 26240.0, 65, 55, 50, "3/4\""),
        ConductorSpec("4 AWG", 41740.0, 85, 70, 65, "1\""),
        ConductorSpec("3 AWG", 52620.0, 100, 85, 75, "1\""),
        ConductorSpec("2 AWG", 66360.0, 115, 95, 90, "1\""),
        ConductorSpec("1 AWG", 83690.0, 130, 110, 100, "1-1/4\""),
        ConductorSpec("1/0 AWG", 105600.0, 150, 125, 120, "1-1/4\""),
        ConductorSpec("2/0 AWG", 133100.0, 175, 145, 135, "1-1/2\""),
    )

    private val standardBreakers = listOf(20, 30, 40, 50, 60, 70, 80, 90, 100)
    private const val VOLTAGE_240 = 240.0
    private const val COPPER_K = 12.9
    private const val ALUMINUM_K = 21.2
    private const val MAX_RECOMMENDED_VD_PERCENT = 3.0

    fun calculate(input: PanelSurveyInput): WireSizingResult {
        val evseAmps = input.evseAmperage.continuousAmps
        val minContinuousAmps = ceil(evseAmps * 1.25).toInt()
        val requiredBreakerAmps = standardBreakers.firstOrNull { it >= minContinuousAmps } ?: 100
        val runFeet = input.oneWayRunFeet.coerceIn(1, 500)

        val effectiveMethod = input.wiringMethod
        val effectiveMaterial = resolveMaterial(effectiveMethod, input.conductorMaterial)
        val warningNote = buildWarningNote(input.wiringMethod, input.conductorMaterial)

        val minIndex = conductorTable.indexOfFirst {
            ampacityOf(it, effectiveMaterial, effectiveMethod) >= requiredBreakerAmps
        }.takeIf { it >= 0 } ?: conductorTable.lastIndex

        val kFactor = if (effectiveMaterial == ConductorMaterial.COPPER) COPPER_K else ALUMINUM_K
        val selectedIndex = selectConductorIndex(
            minIndex = minIndex,
            autoUpsize = input.autoUpsizeForVoltageDrop,
            kFactor = kFactor,
            evseAmps = evseAmps,
            runFeet = runFeet,
        )

        val selectedSpec = conductorTable[selectedIndex]
        val vdVolts = voltageDropVolts(selectedSpec, kFactor, evseAmps, runFeet)
        val vdPercent = (vdVolts / VOLTAGE_240) * 100.0

        return WireSizingResult(
            evseAmps = evseAmps,
            requiredBreakerAmps = requiredBreakerAmps,
            minAmpacityAwg = conductorTable[minIndex].awg,
            selectedAwg = selectedSpec.awg,
            upsizedForVoltageDrop = selectedIndex > minIndex,
            groundAwg = computeGroundAwg(requiredBreakerAmps, effectiveMaterial),
            conduitTradeSize = if (effectiveMethod == WiringMethod.NMB_ROMEX) {
                "NM-B Cable"
            } else {
                selectedSpec.conduitSize
            },
            conductorMaterial = effectiveMaterial,
            wiringMethod = effectiveMethod,
            oneWayRunFeet = runFeet,
            voltageDropVolts = vdVolts,
            voltageDropPercent = vdPercent,
            meetsNec3Percent = vdPercent <= MAX_RECOMMENDED_VD_PERCENT,
            ampacityRatingAmps = ampacityOf(selectedSpec, effectiveMaterial, effectiveMethod),
            warningNote = warningNote,
        )
    }

    private fun resolveMaterial(
        method: WiringMethod,
        requested: ConductorMaterial,
    ): ConductorMaterial = if (method == WiringMethod.NMB_ROMEX) ConductorMaterial.COPPER else requested

    private fun buildWarningNote(
        method: WiringMethod,
        requested: ConductorMaterial,
    ): String? = if (method == WiringMethod.NMB_ROMEX && requested == ConductorMaterial.ALUMINUM) {
        "NM-B branch circuits require Copper conductors; switched to Copper."
    } else {
        null
    }

    private fun ampacityOf(
        spec: ConductorSpec,
        material: ConductorMaterial,
        method: WiringMethod,
    ): Int = when {
        material == ConductorMaterial.ALUMINUM -> spec.aluminum75Amp
        method == WiringMethod.NMB_ROMEX -> spec.copper60Amp
        else -> spec.copper75Amp
    }

    private fun voltageDropVolts(
        spec: ConductorSpec,
        kFactor: Double,
        evseAmps: Int,
        runFeet: Int,
    ): Double = (2.0 * kFactor * evseAmps.toDouble() * runFeet.toDouble()) / spec.circularMils

    private fun selectConductorIndex(
        minIndex: Int,
        autoUpsize: Boolean,
        kFactor: Double,
        evseAmps: Int,
        runFeet: Int,
    ): Int {
        var idx = minIndex
        if (!autoUpsize) return idx
        while (idx < conductorTable.lastIndex) {
            val vdPct = (voltageDropVolts(conductorTable[idx], kFactor, evseAmps, runFeet) / VOLTAGE_240) * 100.0
            if (vdPct <= MAX_RECOMMENDED_VD_PERCENT) break
            idx++
        }
        return idx
    }

    private fun computeGroundAwg(
        requiredBreakerAmps: Int,
        material: ConductorMaterial,
    ): String = when {
        requiredBreakerAmps <= 20 -> if (material == ConductorMaterial.COPPER) "12 AWG" else "10 AWG"
        requiredBreakerAmps <= 60 -> if (material == ConductorMaterial.COPPER) "10 AWG" else "8 AWG"
        else -> if (material == ConductorMaterial.COPPER) "8 AWG" else "6 AWG"
    }
}
