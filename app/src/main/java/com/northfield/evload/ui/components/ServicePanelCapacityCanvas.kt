package com.northfield.evload.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.evload.R
import com.northfield.evload.domain.model.LoadStatus
import com.northfield.evload.domain.model.PanelLoadResult
import com.northfield.evload.domain.model.PanelSurveyInput
import com.northfield.evload.domain.model.ServiceRating
import com.northfield.evload.ui.theme.BrandAmberCaution
import com.northfield.evload.ui.theme.BrandGaugeDarkBg
import com.northfield.evload.ui.theme.BrandGaugeGrid
import com.northfield.evload.ui.theme.BrandVoltCobalt
import com.northfield.evload.ui.theme.BrandVoltGreen
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ServicePanelCapacityCanvas(
    survey: PanelSurveyInput,
    loadResult: PanelLoadResult,
    onSelectServiceRating: (ServiceRating) -> Unit,
    onToggleRange: () -> Unit,
    onToggleDryer: () -> Unit,
    onToggleWaterHeater: () -> Unit,
    onToggleEvems: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val targetFraction = (loadResult.utilizationPercent / 120.0).toFloat().coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "needle_fraction",
    )

    val statusColor by animateColorAsState(
        targetValue = when (loadResult.status) {
            LoadStatus.PASS -> BrandVoltGreen
            LoadStatus.EVEMS_REQUIRED -> BrandAmberCaution
            LoadStatus.PANEL_UPGRADE_REQUIRED -> Color(0xFFFF5252)
        },
        label = "status_color",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("panel_capacity_hud"),
        shape = RoundedCornerShape(20.dp),
        color = BrandGaugeDarkBg,
        tonalElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            CapacityHeaderRow(loadResult = loadResult, statusColor = statusColor)
            Spacer(modifier = Modifier.height(6.dp))
            CapacityArcGauge(
                loadResult = loadResult,
                animatedFraction = animatedFraction,
                statusColor = statusColor,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ServiceBusSelectorRow(
                selectedRating = survey.serviceRating,
                onSelectServiceRating = onSelectServiceRating,
            )
            Spacer(modifier = Modifier.height(8.dp))
            QuickApplianceShedRow(
                survey = survey,
                onToggleRange = onToggleRange,
                onToggleDryer = onToggleDryer,
                onToggleWaterHeater = onToggleWaterHeater,
                onToggleEvems = onToggleEvems,
            )
        }
    }
}

@Composable
private fun CapacityHeaderRow(
    loadResult: PanelLoadResult,
    statusColor: Color,
) {
    val statusText = when (loadResult.status) {
        LoadStatus.PASS -> stringResource(R.string.status_nec_pass)
        LoadStatus.EVEMS_REQUIRED -> stringResource(R.string.status_evems_needed)
        LoadStatus.PANEL_UPGRADE_REQUIRED -> stringResource(R.string.status_upgrade_needed)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.gauge_calculated_label),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFA8BEB4),
            )
            Text(
                text = stringResource(R.string.gauge_amps_format, loadResult.totalCalculatedAmps),
                style = MaterialTheme.typography.headlineMedium,
                color = statusColor,
                modifier = Modifier.testTag("txt_total_calculated_amps"),
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(statusColor.copy(alpha = 0.16f))
                .border(1.dp, statusColor.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("badge_load_status"),
        ) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = statusColor,
            )
        }
    }
}

@Composable
private fun CapacityArcGauge(
    loadResult: PanelLoadResult,
    animatedFraction: Float,
    statusColor: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 128.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
                .testTag("canvas_capacity_gauge"),
        ) {
            val strokePx = 14.dp.toPx()
            val diameter = minOf(size.width * 0.72f, size.height * 1.65f)
            val topLeft = Offset((size.width - diameter) / 2f, size.height - diameter * 0.62f)
            val arcSize = Size(diameter, diameter)
            val startAngle = 165f
            val sweepTotal = 210f

            for (i in 1..3) {
                val yPos = size.height * (i / 4f)
                drawLine(BrandGaugeGrid, Offset(0f, yPos), Offset(size.width, yPos), 1.dp.toPx())
            }

            drawArc(
                color = Color(0xFF23352D),
                startAngle = startAngle,
                sweepAngle = sweepTotal,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            val fillSweep = sweepTotal * animatedFraction
            drawArc(
                color = statusColor,
                startAngle = startAngle,
                sweepAngle = fillSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            val center = Offset(topLeft.x + diameter / 2f, topLeft.y + diameter / 2f)
            val radius = diameter / 2f
            val continuousRad = Math.toRadians((startAngle + sweepTotal * (80f / 120f)).toDouble())
            drawLine(
                color = BrandAmberCaution,
                start = Offset(
                    center.x + (radius - strokePx * 0.85f) * cos(continuousRad).toFloat(),
                    center.y + (radius - strokePx * 0.85f) * sin(continuousRad).toFloat(),
                ),
                end = Offset(
                    center.x + (radius + strokePx * 0.85f) * cos(continuousRad).toFloat(),
                    center.y + (radius + strokePx * 0.85f) * sin(continuousRad).toFloat(),
                ),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )

            val needleRad = Math.toRadians((startAngle + fillSweep).toDouble())
            drawLine(
                color = Color(0xFFE8F3EE),
                start = center,
                end = Offset(
                    center.x + (radius - strokePx * 0.35f) * cos(needleRad).toFloat(),
                    center.y + (radius - strokePx * 0.35f) * sin(needleRad).toFloat(),
                ),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(color = statusColor, radius = 6.dp.toPx(), center = center)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = stringResource(R.string.gauge_limit_80_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandAmberCaution,
                )
                Text(
                    text = "${loadResult.continuousThresholdAmps.toInt()}A",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFE8F3EE),
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.gauge_headroom_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFA8BEB4),
                )
                Text(
                    text = stringResource(R.string.gauge_headroom_format, loadResult.remainingHeadroomAmps),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (loadResult.remainingHeadroomAmps >= 0) BrandVoltGreen else Color(0xFFFF6E6E),
                    modifier = Modifier.testTag("txt_headroom_amps"),
                )
            }
        }
    }
}

@Composable
private fun ServiceBusSelectorRow(
    selectedRating: ServiceRating,
    onSelectServiceRating: (ServiceRating) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.gauge_service_rating_label),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFA8BEB4),
        )
        Spacer(modifier = Modifier.width(2.dp))
        ServiceRating.entries.forEach { rating ->
            val selected = selectedRating == rating
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) BrandVoltCobalt else Color(0xFF1A2722))
                    .border(
                        width = 1.dp,
                        color = if (selected) Color(0xFF8BB2FF) else Color(0xFF2B3E36),
                        shape = RoundedCornerShape(8.dp),
                    )
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectServiceRating(rating)
                    }
                    .testTag("btn_bus_${rating.amps}"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${rating.amps}A",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) Color.White else Color(0xFFCDE0D6),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickApplianceShedRow(
    survey: PanelSurveyInput,
    onToggleRange: () -> Unit,
    onToggleDryer: () -> Unit,
    onToggleWaterHeater: () -> Unit,
    onToggleEvems: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HudLoadToggleChip(
            label = stringResource(R.string.toggle_range),
            active = survey.hasElectricRange,
            accent = BrandVoltCobalt,
            onToggle = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleRange()
            },
            modifier = Modifier.testTag("hud_toggle_range"),
        )
        HudLoadToggleChip(
            label = stringResource(R.string.toggle_dryer),
            active = survey.hasElectricDryer,
            accent = BrandVoltCobalt,
            onToggle = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleDryer()
            },
            modifier = Modifier.testTag("hud_toggle_dryer"),
        )
        HudLoadToggleChip(
            label = stringResource(R.string.toggle_water),
            active = survey.hasWaterHeater,
            accent = BrandVoltCobalt,
            onToggle = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleWaterHeater()
            },
            modifier = Modifier.testTag("hud_toggle_water"),
        )
        HudLoadToggleChip(
            label = stringResource(R.string.toggle_evems),
            active = survey.evemsEnabled,
            accent = BrandVoltGreen,
            onToggle = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleEvems()
            },
            modifier = Modifier.testTag("hud_toggle_evems"),
        )
    }
}

@Composable
private fun HudLoadToggleChip(
    label: String,
    active: Boolean,
    accent: Color,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var dragAccum = 0f
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (active) accent.copy(alpha = 0.22f) else Color(0xFF16221D))
            .border(
                width = 1.dp,
                color = if (active) accent else Color(0xFF2D4238),
                shape = RoundedCornerShape(9.dp),
            )
            .pointerInput(active) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccum += dragAmount
                    },
                    onDragEnd = {
                        if (kotlin.math.abs(dragAccum) > 24f) {
                            onToggle()
                        }
                    },
                )
            }
            .clickable(onClick = onToggle)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) Color(0xFFE8F3EE) else Color(0xFF8CA398),
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
        )
    }
}
