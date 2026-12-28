package com.northfield.evload.domain.calc

import com.northfield.evload.domain.model.CalcMethod
import com.northfield.evload.domain.model.LoadStatus
import com.northfield.evload.domain.model.PanelLoadResult
import com.northfield.evload.domain.model.PanelSurveyInput
import kotlin.math.roundToInt

object NecLoadCalculator {
    private const val LINE_TO_LINE_VOLTAGE = 240.0
    private const val VA_PER_SQ_FT = 3
    private const val SMALL_APPLIANCE_VA = 1500
    private const val LAUNDRY_VA = 1500
    private const val FIRST_TIER_VA = 10_000
    private const val REMAINDER_DEMAND_FACTOR = 0.40
    private const val CONTINUOUS_DUTY_FACTOR = 1.25
    private const val CONTINUOUS_BUS_RATIO = 0.80

    fun calculate(input: PanelSurveyInput): PanelLoadResult {
        val clampedSqFt = input.homeSqFt.coerceIn(0, 25_000)
        val clampedSmallApp = input.smallApplianceCircuits.coerceIn(0, 10)
        val rangeVa = if (input.hasElectricRange) input.electricRangeVa.coerceIn(0, 25_000) else 0
        val dryerVa = if (input.hasElectricDryer) input.electricDryerVa.coerceIn(0, 15_000) else 0
        val waterVa = if (input.hasWaterHeater) input.waterHeaterVa.coerceIn(0, 15_000) else 0
        val poolVa = if (input.hasPoolOrSpa) input.poolSpaVa.coerceIn(0, 25_000) else 0
        val customVa = input.customApplianceVa.coerceIn(0, 40_000)

        val generalSubtotalVa = (clampedSqFt * VA_PER_SQ_FT) +
            (clampedSmallApp * SMALL_APPLIANCE_VA) +
            (if (input.hasLaundryCircuit) LAUNDRY_VA else 0) +
            rangeVa +
            dryerVa +
            waterVa +
            poolVa +
            customVa

        val firstTier = minOf(generalSubtotalVa, FIRST_TIER_VA)
        val remainder = (generalSubtotalVa - FIRST_TIER_VA).coerceAtLeast(0)
        val generalAfterDemandVa = firstTier + (remainder * REMAINDER_DEMAND_FACTOR).roundToInt()

        val hvacVa = maxOf(
            input.hvacCoolingVa.coerceIn(0, 50_000),
            input.electricHeatVa.coerceIn(0, 50_000),
        )

        val existingLoadVa = when (input.calcMethod) {
            CalcMethod.NEC_220_82 -> generalAfterDemandVa + hvacVa
            CalcMethod.NEC_220_87 -> {
                val peakWatts = input.historicalPeakKw.coerceIn(0.0, 250.0) * 1000.0
                (peakWatts * CONTINUOUS_DUTY_FACTOR).roundToInt()
            }
        }
        val existingLoadAmps = existingLoadVa / LINE_TO_LINE_VOLTAGE

        val evseNameplateVa = (input.evseAmperage.continuousAmps * LINE_TO_LINE_VOLTAGE).roundToInt()
        val evseContinuousVa = (evseNameplateVa * CONTINUOUS_DUTY_FACTOR).roundToInt()
        val effectiveEvseVa = if (input.evemsEnabled) 0 else evseContinuousVa

        val totalWithoutEvemsVa = existingLoadVa + evseContinuousVa
        val totalWithoutEvemsAmps = totalWithoutEvemsVa / LINE_TO_LINE_VOLTAGE

        val totalCalculatedVa = existingLoadVa + effectiveEvseVa
        val totalCalculatedAmps = totalCalculatedVa / LINE_TO_LINE_VOLTAGE

        val serviceAmps = input.serviceRating.amps
        val continuousThresholdAmps = serviceAmps * CONTINUOUS_BUS_RATIO
        val utilizationPercent = (totalCalculatedAmps / serviceAmps.toDouble()) * 100.0
        val remainingHeadroomAmps = serviceAmps.toDouble() - totalCalculatedAmps

        val passWithoutEvems = totalWithoutEvemsAmps <= serviceAmps.toDouble()
        val passWithEvems = existingLoadAmps <= serviceAmps.toDouble()

        val status = when {
            passWithoutEvems -> LoadStatus.PASS
            passWithEvems && input.evemsEnabled -> LoadStatus.PASS
            passWithEvems -> LoadStatus.EVEMS_REQUIRED
            else -> LoadStatus.PANEL_UPGRADE_REQUIRED
        }

        val necCitation = buildString {
            append(
                if (input.calcMethod == CalcMethod.NEC_220_82) {
                    "NEC 220.82(B)/(C)"
                } else {
                    "NEC 220.87 (125% Peak)"
                },
            )
            append(" + NEC 625.41")
            if (input.evemsEnabled) {
                append(" / 625.42 EVEMS")
            }
        }

        return PanelLoadResult(
            serviceAmps = serviceAmps,
            continuousThresholdAmps = continuousThresholdAmps,
            calcMethod = input.calcMethod,
            generalSubtotalVa = generalSubtotalVa,
            generalAfterDemandVa = generalAfterDemandVa,
            hvacVa = hvacVa,
            existingLoadVa = existingLoadVa,
            existingLoadAmps = existingLoadAmps,
            evseNameplateVa = evseNameplateVa,
            evseContinuousVa = evseContinuousVa,
            effectiveEvseVa = effectiveEvseVa,
            totalCalculatedVa = totalCalculatedVa,
            totalCalculatedAmps = totalCalculatedAmps,
            utilizationPercent = utilizationPercent,
            remainingHeadroomAmps = remainingHeadroomAmps,
            passWithoutEvems = passWithoutEvems,
            passWithEvems = passWithEvems,
            evemsEnabled = input.evemsEnabled,
            status = status,
            necCitation = necCitation,
        )
    }
}
