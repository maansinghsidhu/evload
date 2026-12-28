package com.northfield.evload

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.northfield.evload.data.prefs.ThemeMode
import com.northfield.evload.domain.calc.EvBidEstimator
import com.northfield.evload.domain.calc.NecLoadCalculator
import com.northfield.evload.domain.calc.WireAndVoltageDropCalculator
import com.northfield.evload.domain.model.PanelSurveyInput
import com.northfield.evload.domain.model.WorkbenchMode
import com.northfield.evload.ui.EvLoadWorkbenchScreen
import com.northfield.evload.ui.theme.EvLoadTheme
import com.northfield.evload.ui.viewmodel.EvLoadUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EvLoadUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun workbench_renders_canvas_switches_modes_and_recalculates() {
        composeRule.setContent {
            var survey by remember { mutableStateOf(PanelSurveyInput()) }
            var mode by remember { mutableStateOf(WorkbenchMode.LOAD_CALC) }
            val load = NecLoadCalculator.calculate(survey)
            val wire = WireAndVoltageDropCalculator.calculate(survey)
            val bid = EvBidEstimator.calculate(survey, load, wire)

            EvLoadTheme(themeMode = ThemeMode.DARK) {
                EvLoadWorkbenchScreen(
                    state = EvLoadUiState(
                        mode = mode,
                        currentSurvey = survey,
                        loadResult = load,
                        wireResult = wire,
                        bidResult = bid,
                    ),
                    onCycleServiceRating = {
                        survey = survey.copy(serviceRating = survey.serviceRating.next())
                    },
                    onSelectServiceRating = { rating -> survey = survey.copy(serviceRating = rating) },
                    onSelectMode = { mode = it },
                    onUpdateSurvey = { transform -> survey = transform(survey) },
                    onSetCalcMethod = { method -> survey = survey.copy(calcMethod = method) },
                    onSetEvseAmperage = { amp -> survey = survey.copy(evseAmperage = amp) },
                    onSetConductorMaterial = { mat -> survey = survey.copy(conductorMaterial = mat) },
                    onSetWiringMethod = { wm -> survey = survey.copy(wiringMethod = wm) },
                    onToggleEvems = { survey = survey.copy(evemsEnabled = !survey.evemsEnabled) },
                    onSaveSurvey = {},
                    onNewSurvey = {},
                    onLoadSurvey = {},
                    onDeleteSurvey = {},
                    onSetCameraHudOpen = {},
                    onRunAiScan = {},
                    onSetShowPaywall = {},
                    onSetShowSettings = {},
                    onSetShowSavedSurveys = {},
                    onSetShowExport = {},
                    onGeneratePdf = { _, _ -> },
                    onBuildCsv = { "" },
                    onBuildPermitText = { "" },
                    onImportJson = {},
                    onSetThemeMode = {},
                    onSetDynamicColor = {},
                    onSetDebugProPreview = {},
                    onPurchaseSku = { _, _ -> },
                    onRestorePurchases = {},
                    onSignInGoogle = {},
                    onSignOut = {},
                    onCloudSync = {},
                    onClearSnackbar = {},
                )
            }
        }

        composeRule.onNodeWithTag("canvas_capacity_gauge").assertIsDisplayed()
        composeRule.onNodeWithTag("txt_total_calculated_amps").assertIsDisplayed()

        composeRule.onNodeWithTag("btn_bus_100").performClick()
        composeRule.onNodeWithTag("hud_toggle_evems").performClick()

        composeRule.onNodeWithTag("tab_wire_drop").performScrollTo().performClick()
        composeRule.onNodeWithTag("txt_selected_awg").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("txt_vdrop_summary").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("tab_ev_bid").performScrollTo().performClick()
        composeRule.onNodeWithTag("txt_bid_total").performScrollTo().assertIsDisplayed()
    }
}
