package com.northfield.evload.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.evload.R
import com.northfield.evload.domain.model.BidLineItem
import com.northfield.evload.domain.model.CalcMethod
import com.northfield.evload.domain.model.ConductorMaterial
import com.northfield.evload.domain.model.EvBidResult
import com.northfield.evload.domain.model.EvseAmperage
import com.northfield.evload.domain.model.PanelLoadResult
import com.northfield.evload.domain.model.PanelSurveyInput
import com.northfield.evload.domain.model.QuoteOptionType
import com.northfield.evload.domain.model.WireSizingResult
import com.northfield.evload.domain.model.WiringMethod
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoadCalcPanel(
    survey: PanelSurveyInput,
    loadResult: PanelLoadResult,
    onUpdateSurvey: ((PanelSurveyInput) -> PanelSurveyInput) -> Unit,
    onSetCalcMethod: (CalcMethod) -> Unit,
    onSetEvseAmperage: (EvseAmperage) -> Unit,
    onToggleEvems: () -> Unit,
    onSaveSurvey: () -> Unit,
    onNewSurvey: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        WorkbenchCard(title = stringResource(R.string.section_site_survey)) {
            OutlinedTextField(
                value = survey.projectName,
                onValueChange = { name -> onUpdateSurvey { it.copy(projectName = name.take(120)) } },
                label = { Text(text = stringResource(R.string.field_project_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_project_name"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = survey.address,
                onValueChange = { addr -> onUpdateSurvey { it.copy(address = addr.take(200)) } },
                label = { Text(text = stringResource(R.string.field_site_address)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_site_address"),
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = survey.calcMethod == CalcMethod.NEC_220_82,
                    onClick = { onSetCalcMethod(CalcMethod.NEC_220_82) },
                    label = { Text(text = stringResource(R.string.method_nec_220_82)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_calc_22082"),
                )
                FilterChip(
                    selected = survey.calcMethod == CalcMethod.NEC_220_87,
                    onClick = { onSetCalcMethod(CalcMethod.NEC_220_87) },
                    label = { Text(text = stringResource(R.string.method_nec_220_87)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_calc_22087"),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            if (survey.calcMethod == CalcMethod.NEC_220_82) {
                StepperRow(
                    label = stringResource(R.string.field_home_sqft),
                    valueText = "${survey.homeSqFt}",
                    onDecrement = {
                        onUpdateSurvey { it.copy(homeSqFt = (it.homeSqFt - 250).coerceAtLeast(400)) }
                    },
                    onIncrement = {
                        onUpdateSurvey { it.copy(homeSqFt = (it.homeSqFt + 250).coerceAtMost(15_000)) }
                    },
                    minusTag = "btn_sqft_minus",
                    plusTag = "btn_sqft_plus",
                    valueTag = "txt_home_sqft",
                )
                StepperRow(
                    label = stringResource(R.string.field_small_appliance),
                    valueText = "${survey.smallApplianceCircuits}",
                    onDecrement = {
                        onUpdateSurvey {
                            it.copy(smallApplianceCircuits = (it.smallApplianceCircuits - 1).coerceAtLeast(1))
                        }
                    },
                    onIncrement = {
                        onUpdateSurvey {
                            it.copy(smallApplianceCircuits = (it.smallApplianceCircuits + 1).coerceAtMost(8))
                        }
                    },
                    minusTag = "btn_small_app_minus",
                    plusTag = "btn_small_app_plus",
                    valueTag = "txt_small_app",
                )
                StepperRow(
                    label = stringResource(R.string.field_hvac_cooling),
                    valueText = stringResource(R.string.va_format, survey.hvacCoolingVa),
                    onDecrement = {
                        onUpdateSurvey { it.copy(hvacCoolingVa = (it.hvacCoolingVa - 1200).coerceAtLeast(0)) }
                    },
                    onIncrement = {
                        onUpdateSurvey { it.copy(hvacCoolingVa = (it.hvacCoolingVa + 1200).coerceAtMost(30_000)) }
                    },
                    minusTag = "btn_hvac_minus",
                    plusTag = "btn_hvac_plus",
                    valueTag = "txt_hvac_va",
                )
                StepperRow(
                    label = stringResource(R.string.field_electric_heat),
                    valueText = stringResource(R.string.va_format, survey.electricHeatVa),
                    onDecrement = {
                        onUpdateSurvey { it.copy(electricHeatVa = (it.electricHeatVa - 2400).coerceAtLeast(0)) }
                    },
                    onIncrement = {
                        onUpdateSurvey { it.copy(electricHeatVa = (it.electricHeatVa + 2400).coerceAtMost(36_000)) }
                    },
                    minusTag = "btn_heat_minus",
                    plusTag = "btn_heat_plus",
                    valueTag = "txt_heat_va",
                )
            } else {
                StepperRow(
                    label = stringResource(R.string.field_peak_kw),
                    valueText = String.format(Locale.US, "%.1f kW", survey.historicalPeakKw),
                    onDecrement = {
                        onUpdateSurvey {
                            it.copy(historicalPeakKw = (it.historicalPeakKw - 1.0).coerceAtLeast(1.0))
                        }
                    },
                    onIncrement = {
                        onUpdateSurvey {
                            it.copy(historicalPeakKw = (it.historicalPeakKw + 1.0).coerceAtMost(150.0))
                        }
                    },
                    minusTag = "btn_peak_kw_minus",
                    plusTag = "btn_peak_kw_plus",
                    valueTag = "txt_peak_kw",
                )
            }
        }

        if (survey.calcMethod == CalcMethod.NEC_220_82) {
            WorkbenchCard(title = stringResource(R.string.section_240v_loads)) {
                SwitchRow(
                    label = stringResource(R.string.switch_laundry),
                    checked = survey.hasLaundryCircuit,
                    onCheckedChange = { checked -> onUpdateSurvey { it.copy(hasLaundryCircuit = checked) } },
                    tag = "switch_laundry",
                )
                SwitchRow(
                    label = stringResource(R.string.switch_electric_range),
                    checked = survey.hasElectricRange,
                    onCheckedChange = { checked -> onUpdateSurvey { it.copy(hasElectricRange = checked) } },
                    tag = "switch_range",
                )
                SwitchRow(
                    label = stringResource(R.string.switch_electric_dryer),
                    checked = survey.hasElectricDryer,
                    onCheckedChange = { checked -> onUpdateSurvey { it.copy(hasElectricDryer = checked) } },
                    tag = "switch_dryer",
                )
                SwitchRow(
                    label = stringResource(R.string.switch_water_heater),
                    checked = survey.hasWaterHeater,
                    onCheckedChange = { checked -> onUpdateSurvey { it.copy(hasWaterHeater = checked) } },
                    tag = "switch_water_heater",
                )
                SwitchRow(
                    label = stringResource(R.string.switch_pool_spa),
                    checked = survey.hasPoolOrSpa,
                    onCheckedChange = { checked -> onUpdateSurvey { it.copy(hasPoolOrSpa = checked) } },
                    tag = "switch_pool_spa",
                )
            }
        }

        WorkbenchCard(title = stringResource(R.string.section_evse_charger)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                EvseAmperage.entries.forEach { amp ->
                    FilterChip(
                        selected = survey.evseAmperage == amp,
                        onClick = { onSetEvseAmperage(amp) },
                        label = {
                            Text(
                                text = "${amp.continuousAmps}A",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_evse_${amp.continuousAmps}"),
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            SwitchRow(
                label = stringResource(R.string.switch_evems_load_mgmt),
                subtitle = stringResource(R.string.evems_subtitle),
                checked = survey.evemsEnabled,
                onCheckedChange = { onToggleEvems() },
                tag = "switch_evems",
            )
        }

        WorkbenchCard(title = stringResource(R.string.section_nec_breakdown)) {
            TelemetryPairRow(
                label = stringResource(R.string.row_general_subtotal),
                value = stringResource(R.string.va_format, loadResult.generalSubtotalVa),
            )
            TelemetryPairRow(
                label = stringResource(R.string.row_general_demand),
                value = stringResource(R.string.va_format, loadResult.generalAfterDemandVa),
            )
            TelemetryPairRow(
                label = stringResource(R.string.row_hvac_largest),
                value = stringResource(R.string.va_format, loadResult.hvacVa),
            )
            TelemetryPairRow(
                label = stringResource(R.string.row_evse_demand),
                value = stringResource(R.string.va_format, loadResult.effectiveEvseVa),
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
            TelemetryPairRow(
                label = stringResource(R.string.row_total_calculated),
                value = "${loadResult.totalCalculatedVa} VA (${String.format(Locale.US, "%.1f", loadResult.totalCalculatedAmps)}A)",
                emphasize = true,
            )
            Text(
                text = loadResult.necCitation,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onNewSurvey,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_new_survey"),
            ) {
                Text(
                    text = stringResource(R.string.action_new_survey),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Button(
                onClick = onSaveSurvey,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_survey"),
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_save_survey),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WireAndDropPanel(
    survey: PanelSurveyInput,
    wireResult: WireSizingResult,
    onSetEvseAmperage: (EvseAmperage) -> Unit,
    onSetConductorMaterial: (ConductorMaterial) -> Unit,
    onSetWiringMethod: (WiringMethod) -> Unit,
    onUpdateSurvey: ((PanelSurveyInput) -> PanelSurveyInput) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        WorkbenchCard(title = stringResource(R.string.section_evse_charger)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(EvseAmperage.A32, EvseAmperage.A40, EvseAmperage.A48, EvseAmperage.A80).forEach { amp ->
                    FilterChip(
                        selected = survey.evseAmperage == amp,
                        onClick = { onSetEvseAmperage(amp) },
                        label = {
                            Text(
                                text = "${amp.continuousAmps}A (${amp.nominalKw}kW)",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_wire_evse_${amp.continuousAmps}"),
                    )
                }
            }
        }

        WorkbenchCard(title = stringResource(R.string.section_conductor_spec)) {
            Text(
                text = stringResource(R.string.label_conductor_material),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = survey.conductorMaterial == ConductorMaterial.COPPER,
                    onClick = { onSetConductorMaterial(ConductorMaterial.COPPER) },
                    label = { Text(text = stringResource(R.string.material_copper)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_mat_copper"),
                )
                FilterChip(
                    selected = survey.conductorMaterial == ConductorMaterial.ALUMINUM,
                    onClick = { onSetConductorMaterial(ConductorMaterial.ALUMINUM) },
                    label = { Text(text = stringResource(R.string.material_aluminum)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_mat_aluminum"),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.label_wiring_method),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = survey.wiringMethod == WiringMethod.EMT_CONDUIT,
                    onClick = { onSetWiringMethod(WiringMethod.EMT_CONDUIT) },
                    label = { Text(text = stringResource(R.string.method_emt)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_method_emt"),
                )
                FilterChip(
                    selected = survey.wiringMethod == WiringMethod.PVC_CONDUIT,
                    onClick = { onSetWiringMethod(WiringMethod.PVC_CONDUIT) },
                    label = { Text(text = stringResource(R.string.method_pvc)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_method_pvc"),
                )
                FilterChip(
                    selected = survey.wiringMethod == WiringMethod.NMB_ROMEX,
                    onClick = { onSetWiringMethod(WiringMethod.NMB_ROMEX) },
                    label = { Text(text = stringResource(R.string.method_nmb)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_method_nmb"),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            StepperRow(
                label = stringResource(R.string.field_run_feet),
                valueText = "${survey.oneWayRunFeet} ft",
                onDecrement = {
                    onUpdateSurvey { it.copy(oneWayRunFeet = (it.oneWayRunFeet - 15).coerceAtLeast(5)) }
                },
                onIncrement = {
                    onUpdateSurvey { it.copy(oneWayRunFeet = (it.oneWayRunFeet + 15).coerceAtMost(400)) }
                },
                minusTag = "btn_run_minus",
                plusTag = "btn_run_plus",
                valueTag = "txt_run_feet",
            )
            Slider(
                value = survey.oneWayRunFeet.toFloat(),
                onValueChange = { value ->
                    onUpdateSurvey { it.copy(oneWayRunFeet = value.roundToInt().coerceIn(5, 300)) }
                },
                valueRange = 5f..300f,
                modifier = Modifier.testTag("slider_run_feet"),
            )

            SwitchRow(
                label = stringResource(R.string.switch_auto_upsize),
                checked = survey.autoUpsizeForVoltageDrop,
                onCheckedChange = { enabled ->
                    onUpdateSurvey { it.copy(autoUpsizeForVoltageDrop = enabled) }
                },
                tag = "switch_auto_upsize",
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = wireResult.selectedAwg,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("txt_selected_awg"),
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (wireResult.meetsNec3Percent) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                    ) {
                        Text(
                            text = if (wireResult.meetsNec3Percent) {
                                stringResource(R.string.badge_vd_pass)
                            } else {
                                stringResource(R.string.badge_vd_high)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (wireResult.meetsNec3Percent) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            },
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("badge_vd_status"),
                        )
                    }
                }

                if (wireResult.upsizedForVoltageDrop) {
                    Text(
                        text = stringResource(R.string.badge_upsized),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }

                TelemetryPairRow(
                    label = stringResource(R.string.spec_breaker_label),
                    value = stringResource(R.string.spec_breaker_value, wireResult.requiredBreakerAmps),
                    valueTag = "txt_required_breaker",
                )
                TelemetryPairRow(
                    label = stringResource(R.string.spec_ground_label),
                    value = wireResult.groundAwg,
                )
                TelemetryPairRow(
                    label = stringResource(R.string.spec_raceway_label),
                    value = wireResult.conduitTradeSize,
                )
                TelemetryPairRow(
                    label = stringResource(R.string.spec_vdrop_label),
                    value = stringResource(
                        R.string.spec_vdrop_value,
                        wireResult.voltageDropVolts,
                        wireResult.voltageDropPercent,
                    ),
                    valueTag = "txt_vdrop_summary",
                    emphasize = true,
                )

                wireResult.warningNote?.let { note ->
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }
    }
}

@Composable
fun EvBidPanel(
    survey: PanelSurveyInput,
    bidResult: EvBidResult,
    isProUnlocked: Boolean,
    onUpdateSurvey: ((PanelSurveyInput) -> PanelSurveyInput) -> Unit,
    onOpenExport: () -> Unit,
    onSyncSurvey: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        WorkbenchCard(title = stringResource(R.string.section_bid_inputs)) {
            StepperRow(
                label = stringResource(R.string.field_labor_hours),
                valueText = String.format(Locale.US, "%.1f h", survey.laborHours),
                onDecrement = {
                    onUpdateSurvey { it.copy(laborHours = (it.laborHours - 0.5).coerceAtLeast(1.0)) }
                },
                onIncrement = {
                    onUpdateSurvey { it.copy(laborHours = (it.laborHours + 0.5).coerceAtMost(32.0)) }
                },
                minusTag = "btn_labor_minus",
                plusTag = "btn_labor_plus",
                valueTag = "txt_labor_hours",
            )
            StepperRow(
                label = stringResource(R.string.field_hourly_rate),
                valueText = stringResource(R.string.currency_format, survey.hourlyLaborRate),
                onDecrement = {
                    onUpdateSurvey { it.copy(hourlyLaborRate = (it.hourlyLaborRate - 15.0).coerceAtLeast(45.0)) }
                },
                onIncrement = {
                    onUpdateSurvey { it.copy(hourlyLaborRate = (it.hourlyLaborRate + 15.0).coerceAtMost(350.0)) }
                },
                minusTag = "btn_rate_minus",
                plusTag = "btn_rate_plus",
                valueTag = "txt_hourly_rate",
            )
            StepperRow(
                label = stringResource(R.string.field_permit_fee),
                valueText = stringResource(R.string.currency_format, survey.permitFee),
                onDecrement = {
                    onUpdateSurvey { it.copy(permitFee = (it.permitFee - 25.0).coerceAtLeast(0.0)) }
                },
                onIncrement = {
                    onUpdateSurvey { it.copy(permitFee = (it.permitFee + 25.0).coerceAtMost(1200.0)) }
                },
                minusTag = "btn_permit_minus",
                plusTag = "btn_permit_plus",
                valueTag = "txt_permit_fee",
            )
            StepperRow(
                label = stringResource(R.string.field_markup_pct),
                valueText = "${survey.materialMarkupPercent.roundToInt()}%",
                onDecrement = {
                    onUpdateSurvey {
                        it.copy(materialMarkupPercent = (it.materialMarkupPercent - 5.0).coerceAtLeast(0.0))
                    }
                },
                onIncrement = {
                    onUpdateSurvey {
                        it.copy(materialMarkupPercent = (it.materialMarkupPercent + 5.0).coerceAtMost(80.0))
                    }
                },
                minusTag = "btn_markup_minus",
                plusTag = "btn_markup_plus",
                valueTag = "txt_markup_pct",
            )
            SwitchRow(
                label = stringResource(R.string.switch_panel_heavy_up),
                checked = survey.includePanelUpgradeAllowance,
                onCheckedChange = { checked ->
                    onUpdateSurvey { it.copy(includePanelUpgradeAllowance = checked) }
                },
                tag = "switch_heavy_up",
            )
        }

        WorkbenchCard(title = stringResource(R.string.section_quote_matrix)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                bidResult.quoteMatrix.forEach { option ->
                    val optionLabel = when (option.type) {
                        QuoteOptionType.HARDWIRED -> stringResource(R.string.quote_hardwired)
                        QuoteOptionType.NEMA_14_50 -> stringResource(R.string.quote_nema_1450)
                        QuoteOptionType.EVEMS_MANAGED -> stringResource(R.string.quote_evems)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (option.recommended) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (option.recommended) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = optionLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                if (option.recommended) {
                                    Text(
                                        text = stringResource(R.string.badge_recommended),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.currency_format, option.totalUsd),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        WorkbenchCard(title = stringResource(R.string.section_itemized_bid)) {
            bidResult.lineItems.forEach { item ->
                BidItemRow(item)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.bid_total_label),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.currency_format, bidResult.totalBidUsd),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("txt_bid_total"),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onOpenExport,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_export_packet"),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_export_share),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = onSyncSurvey,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_cloud_sync"),
            ) {
                Icon(Icons.Rounded.CloudUpload, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isProUnlocked) {
                        stringResource(R.string.action_cloud_sync)
                    } else {
                        "${stringResource(R.string.action_cloud_sync)} (${stringResource(R.string.badge_pro_active)})"
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BidItemRow(item: BidLineItem) {
    val label = when (item.labelKey) {
        "wire_raceway" -> stringResource(R.string.bid_item_wire_raceway)
        "breaker_hardware" -> stringResource(R.string.bid_item_breaker_hardware)
        "evems_hardware" -> stringResource(R.string.bid_item_evems_hardware)
        "panel_upgrade" -> stringResource(R.string.bid_item_panel_upgrade)
        "labor" -> stringResource(R.string.bid_item_labor)
        "permit" -> stringResource(R.string.bid_item_permit)
        else -> stringResource(R.string.bid_item_markup)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(
                text = item.detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.currency_format, item.amountUsd),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun WorkbenchCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun StepperRow(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    minusTag: String,
    plusTag: String,
    valueTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onDecrement,
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag(minusTag),
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = stringResource(R.string.cd_decrement))
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .testTag(valueTag),
            )
            IconButton(
                onClick = onIncrement,
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag(plusTag),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_increment))
            }
        }
    }
}

@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
    subtitle: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}

@Composable
private fun TelemetryPairRow(
    label: String,
    value: String,
    valueTag: String? = null,
    emphasize: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = if (emphasize) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (emphasize) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = if (emphasize) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelLarge,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Medium,
            modifier = if (valueTag != null) Modifier.testTag(valueTag) else Modifier,
        )
    }
}
