package com.northfield.evload.domain.model

import kotlinx.serialization.Serializable

enum class WorkbenchMode {
    LOAD_CALC,
    WIRE_DROP,
    EV_BID,
}

enum class ServiceRating(val amps: Int) {
    A100(100),
    A150(150),
    A200(200),
    A400(400),
    ;

    fun next(): ServiceRating {
        val values = entries
        return values[(ordinal + 1) % values.size]
    }
}

enum class EvseAmperage(val continuousAmps: Int, val nominalKw: Double) {
    A16(16, 3.8),
    A24(24, 5.8),
    A32(32, 7.7),
    A40(40, 9.6),
    A48(48, 11.5),
    A64(64, 15.4),
    A80(80, 19.2),
}

enum class ConductorMaterial {
    COPPER,
    ALUMINUM,
}

enum class WiringMethod {
    EMT_CONDUIT,
    PVC_CONDUIT,
    NMB_ROMEX,
}

enum class LoadStatus {
    PASS,
    EVEMS_REQUIRED,
    PANEL_UPGRADE_REQUIRED,
}

enum class CalcMethod {
    NEC_220_82,
    NEC_220_87,
}

enum class QuoteOptionType {
    HARDWIRED,
    NEMA_14_50,
    EVEMS_MANAGED,
}

@Serializable
data class PanelSurveyInput(
    val id: String = "default-survey",
    val projectName: String = "Oakridge 200A EV Survey",
    val address: String = "742 Evergreen Terrace",
    val serviceRating: ServiceRating = ServiceRating.A200,
    val calcMethod: CalcMethod = CalcMethod.NEC_220_82,
    val homeSqFt: Int = 2200,
    val smallApplianceCircuits: Int = 2,
    val hasLaundryCircuit: Boolean = true,
    val hasElectricRange: Boolean = true,
    val electricRangeVa: Int = 12000,
    val hasElectricDryer: Boolean = true,
    val electricDryerVa: Int = 5000,
    val hasWaterHeater: Boolean = false,
    val waterHeaterVa: Int = 4500,
    val hasPoolOrSpa: Boolean = false,
    val poolSpaVa: Int = 6000,
    val customApplianceVa: Int = 0,
    val hvacCoolingVa: Int = 4800,
    val electricHeatVa: Int = 0,
    val historicalPeakKw: Double = 14.5,
    val evseAmperage: EvseAmperage = EvseAmperage.A48,
    val evemsEnabled: Boolean = false,
    val conductorMaterial: ConductorMaterial = ConductorMaterial.COPPER,
    val wiringMethod: WiringMethod = WiringMethod.EMT_CONDUIT,
    val oneWayRunFeet: Int = 45,
    val autoUpsizeForVoltageDrop: Boolean = true,
    val laborHours: Double = 4.5,
    val hourlyLaborRate: Double = 135.0,
    val permitFee: Double = 185.0,
    val materialMarkupPercent: Double = 22.0,
    val includePanelUpgradeAllowance: Boolean = false,
    val notes: String = "",
    val updatedAtEpochMs: Long = 0L,
)

data class PanelLoadResult(
    val serviceAmps: Int,
    val continuousThresholdAmps: Double,
    val calcMethod: CalcMethod,
    val generalSubtotalVa: Int,
    val generalAfterDemandVa: Int,
    val hvacVa: Int,
    val existingLoadVa: Int,
    val existingLoadAmps: Double,
    val evseNameplateVa: Int,
    val evseContinuousVa: Int,
    val effectiveEvseVa: Int,
    val totalCalculatedVa: Int,
    val totalCalculatedAmps: Double,
    val utilizationPercent: Double,
    val remainingHeadroomAmps: Double,
    val passWithoutEvems: Boolean,
    val passWithEvems: Boolean,
    val evemsEnabled: Boolean,
    val status: LoadStatus,
    val necCitation: String,
)

data class WireSizingResult(
    val evseAmps: Int,
    val requiredBreakerAmps: Int,
    val minAmpacityAwg: String,
    val selectedAwg: String,
    val upsizedForVoltageDrop: Boolean,
    val groundAwg: String,
    val conduitTradeSize: String,
    val conductorMaterial: ConductorMaterial,
    val wiringMethod: WiringMethod,
    val oneWayRunFeet: Int,
    val voltageDropVolts: Double,
    val voltageDropPercent: Double,
    val meetsNec3Percent: Boolean,
    val ampacityRatingAmps: Int,
    val warningNote: String? = null,
)

data class BidLineItem(
    val labelKey: String,
    val detail: String,
    val amountUsd: Double,
)

data class BidQuoteOption(
    val type: QuoteOptionType,
    val totalUsd: Double,
    val recommended: Boolean,
)

data class EvBidResult(
    val lineItems: List<BidLineItem>,
    val subtotalMaterialsUsd: Double,
    val laborUsd: Double,
    val permitUsd: Double,
    val markupUsd: Double,
    val totalBidUsd: Double,
    val quoteMatrix: List<BidQuoteOption>,
)
