package com.northfield.evload.domain.calc

import com.northfield.evload.domain.model.BidLineItem
import com.northfield.evload.domain.model.BidQuoteOption
import com.northfield.evload.domain.model.ConductorMaterial
import com.northfield.evload.domain.model.EvBidResult
import com.northfield.evload.domain.model.LoadStatus
import com.northfield.evload.domain.model.PanelLoadResult
import com.northfield.evload.domain.model.PanelSurveyInput
import com.northfield.evload.domain.model.QuoteOptionType
import com.northfield.evload.domain.model.WireSizingResult
import com.northfield.evload.domain.model.WiringMethod
import kotlin.math.roundToInt

object EvBidEstimator {
    private fun wireCostPerFoot(awg: String, material: ConductorMaterial, method: WiringMethod): Double {
        val baseCuPerConductor = when (awg) {
            "12 AWG" -> 0.55
            "10 AWG" -> 0.85
            "8 AWG" -> 1.45
            "6 AWG" -> 2.35
            "4 AWG" -> 3.60
            "3 AWG" -> 4.45
            "2 AWG" -> 5.40
            "1 AWG" -> 6.80
            "1/0 AWG" -> 8.20
            else -> 9.80
        }
        val adjustedConductor = if (material == ConductorMaterial.ALUMINUM) {
            baseCuPerConductor * 0.55
        } else {
            baseCuPerConductor
        }
        // Two hot conductors + 1 ground (plus neutral allowance for NEMA 14-50 style runs)
        val wireMultiplier = if (method == WiringMethod.NMB_ROMEX) 2.6 else 2.5
        val racewayPerFoot = when (method) {
            WiringMethod.EMT_CONDUIT -> 2.95
            WiringMethod.PVC_CONDUIT -> 2.25
            WiringMethod.NMB_ROMEX -> 0.45
        }
        return (adjustedConductor * wireMultiplier) + racewayPerFoot
    }

    fun calculate(
        input: PanelSurveyInput,
        loadResult: PanelLoadResult,
        wireResult: WireSizingResult,
    ): EvBidResult {
        val runFeet = input.oneWayRunFeet.coerceIn(1, 500)
        val wireAndConduitCost = roundCents(
            runFeet * wireCostPerFoot(
                wireResult.selectedAwg,
                wireResult.conductorMaterial,
                wireResult.wiringMethod,
            ),
        )
        val breakerAndHardwareCost = roundCents(
            when {
                wireResult.requiredBreakerAmps >= 80 -> 185.0
                wireResult.requiredBreakerAmps >= 60 -> 115.0
                else -> 85.0
            } + 65.0, // connectors, straps, junction box
        )
        val evemsModuleCost = if (input.evemsEnabled) 440.0 else 0.0
        val panelUpgradeCost = if (input.includePanelUpgradeAllowance) 2850.0 else 0.0

        val subtotalMaterialsUsd = roundCents(
            wireAndConduitCost + breakerAndHardwareCost + evemsModuleCost + panelUpgradeCost,
        )
        val laborUsd = roundCents(
            input.laborHours.coerceIn(0.5, 40.0) * input.hourlyLaborRate.coerceIn(25.0, 450.0),
        )
        val permitUsd = roundCents(input.permitFee.coerceIn(0.0, 2500.0))
        val markupUsd = roundCents(
            subtotalMaterialsUsd * (input.materialMarkupPercent.coerceIn(0.0, 100.0) / 100.0),
        )
        val totalBidUsd = roundCents(subtotalMaterialsUsd + laborUsd + permitUsd + markupUsd)

        val lineItems = buildList {
            add(
                BidLineItem(
                    labelKey = "wire_raceway",
                    detail = "${runFeet}ft ${wireResult.selectedAwg} (${wireResult.conduitTradeSize})",
                    amountUsd = wireAndConduitCost,
                ),
            )
            add(
                BidLineItem(
                    labelKey = "breaker_hardware",
                    detail = "${wireResult.requiredBreakerAmps}A 2-Pole + Junction Hardware",
                    amountUsd = breakerAndHardwareCost,
                ),
            )
            if (evemsModuleCost > 0.0) {
                add(
                    BidLineItem(
                        labelKey = "evems_hardware",
                        detail = "NEC 625.42 CT Load Management Module",
                        amountUsd = evemsModuleCost,
                    ),
                )
            }
            if (panelUpgradeCost > 0.0) {
                add(
                    BidLineItem(
                        labelKey = "panel_upgrade",
                        detail = "Service Heavy-Up Allowance",
                        amountUsd = panelUpgradeCost,
                    ),
                )
            }
            add(
                BidLineItem(
                    labelKey = "labor",
                    detail = "${input.laborHours}h @ $${input.hourlyLaborRate.roundToInt()}/hr",
                    amountUsd = laborUsd,
                ),
            )
            add(
                BidLineItem(
                    labelKey = "permit",
                    detail = "AHJ Electrical Permit & Inspection",
                    amountUsd = permitUsd,
                ),
            )
            add(
                BidLineItem(
                    labelKey = "markup",
                    detail = "${input.materialMarkupPercent.roundToInt()}% Material Handling",
                    amountUsd = markupUsd,
                ),
            )
        }

        val hardwiredBase = roundCents(totalBidUsd - evemsModuleCost)
        val nema1450Total = roundCents(hardwiredBase + 165.0) // 50A GFCI breaker + industrial 14-50R
        val evemsTotal = roundCents(hardwiredBase + 440.0 + 95.0) // EVEMS module + CT install

        val quoteMatrix = listOf(
            BidQuoteOption(
                type = QuoteOptionType.HARDWIRED,
                totalUsd = hardwiredBase,
                recommended = loadResult.passWithoutEvems,
            ),
            BidQuoteOption(
                type = QuoteOptionType.NEMA_14_50,
                totalUsd = nema1450Total,
                recommended = false,
            ),
            BidQuoteOption(
                type = QuoteOptionType.EVEMS_MANAGED,
                totalUsd = evemsTotal,
                recommended = !loadResult.passWithoutEvems && loadResult.status != LoadStatus.PANEL_UPGRADE_REQUIRED,
            ),
        )

        return EvBidResult(
            lineItems = lineItems,
            subtotalMaterialsUsd = subtotalMaterialsUsd,
            laborUsd = laborUsd,
            permitUsd = permitUsd,
            markupUsd = markupUsd,
            totalBidUsd = totalBidUsd,
            quoteMatrix = quoteMatrix,
        )
    }

    private fun roundCents(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
