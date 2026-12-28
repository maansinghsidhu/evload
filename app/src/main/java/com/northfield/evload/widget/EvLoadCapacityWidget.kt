package com.northfield.evload.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.evload.EvLoadApplication
import com.northfield.evload.MainActivity
import com.northfield.evload.R
import com.northfield.evload.domain.calc.NecLoadCalculator
import com.northfield.evload.domain.model.LoadStatus
import com.northfield.evload.domain.model.PanelSurveyInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class EvLoadCapacityWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as? EvLoadApplication
        val survey = withContext(Dispatchers.IO) {
            runCatching {
                app?.database?.panelSurveyDao()?.getLatestSurvey()?.toDomain()
            }.getOrNull() ?: PanelSurveyInput()
        }
        val load = NecLoadCalculator.calculate(survey)
        val statusLabel = when (load.status) {
            LoadStatus.PASS -> context.getString(R.string.status_nec_pass)
            LoadStatus.EVEMS_REQUIRED -> context.getString(R.string.status_evems_needed)
            LoadStatus.PANEL_UPGRADE_REQUIRED -> context.getString(R.string.status_upgrade_needed)
        }
        val accentColor = when (load.status) {
            LoadStatus.PASS -> Color(0xFF00C853)
            LoadStatus.EVEMS_REQUIRED -> Color(0xFFFFB74D)
            LoadStatus.PANEL_UPGRADE_REQUIRED -> Color(0xFFFF6E6E)
        }

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(Color(0xFF0E1512))
                    .clickable(actionStartActivity<MainActivity>())
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = context.getString(R.string.app_name),
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF00C853)),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Text(
                        text = "${load.serviceAmps}A BUS",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFA8BEB4)),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
                Spacer(modifier = GlanceModifier.height(6.dp))
                Text(
                    text = survey.projectName,
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFE8F3EE)),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = String.format(
                        Locale.US,
                        "%.1fA / %dA  (%.0f%%)",
                        load.totalCalculatedAmps,
                        load.serviceAmps,
                        load.utilizationPercent,
                    ),
                    style = TextStyle(
                        color = ColorProvider(accentColor),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = statusLabel,
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFA8BEB4)),
                        fontSize = 11.sp,
                    ),
                    maxLines = 1,
                )
            }
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val ids = manager.getGlanceIds(EvLoadCapacityWidget::class.java)
                ids.forEach { glanceId ->
                    EvLoadCapacityWidget().update(context, glanceId)
                }
            }
        }
    }
}

class EvLoadWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = EvLoadCapacityWidget()
}
