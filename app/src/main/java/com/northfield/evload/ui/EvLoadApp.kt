package com.northfield.evload.ui

import android.app.Activity
import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.evload.R
import com.northfield.evload.data.billing.BillingSku
import com.northfield.evload.data.prefs.ThemeMode
import com.northfield.evload.domain.model.CalcMethod
import com.northfield.evload.domain.model.ConductorMaterial
import com.northfield.evload.domain.model.EvseAmperage
import com.northfield.evload.domain.model.PanelSurveyInput
import com.northfield.evload.domain.model.ServiceRating
import com.northfield.evload.domain.model.WiringMethod
import com.northfield.evload.domain.model.WorkbenchMode
import com.northfield.evload.ui.components.CameraHudModalSheet
import com.northfield.evload.ui.components.ServicePanelCapacityCanvas
import com.northfield.evload.ui.screens.EvBidPanel
import com.northfield.evload.ui.screens.ExportModalSheet
import com.northfield.evload.ui.screens.LoadCalcPanel
import com.northfield.evload.ui.screens.PaywallModalSheet
import com.northfield.evload.ui.screens.SavedSurveysModalSheet
import com.northfield.evload.ui.screens.SettingsModalSheet
import com.northfield.evload.ui.screens.WireAndDropPanel
import com.northfield.evload.ui.theme.EvLoadTheme
import com.northfield.evload.ui.viewmodel.EvLoadUiState
import com.northfield.evload.ui.viewmodel.EvLoadViewModel
import java.io.File

@Composable
fun EvLoadApp(viewModel: EvLoadViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    EvLoadTheme(
        themeMode = state.preferences.themeMode,
        useDynamicColor = state.preferences.useDynamicColor,
    ) {
        EvLoadWorkbenchScreen(
            state = state,
            onCycleServiceRating = viewModel::cycleServiceRating,
            onSelectServiceRating = viewModel::setServiceRating,
            onSelectMode = viewModel::setMode,
            onUpdateSurvey = viewModel::updateSurvey,
            onSetCalcMethod = viewModel::setCalcMethod,
            onSetEvseAmperage = viewModel::setEvseAmperage,
            onSetConductorMaterial = viewModel::setConductorMaterial,
            onSetWiringMethod = viewModel::setWiringMethod,
            onToggleEvems = viewModel::toggleEvems,
            onSaveSurvey = viewModel::saveCurrentSurvey,
            onNewSurvey = viewModel::startNewSurvey,
            onLoadSurvey = viewModel::loadSurvey,
            onDeleteSurvey = viewModel::deleteSurvey,
            onSetCameraHudOpen = viewModel::setCameraHudOpen,
            onRunAiScan = viewModel::runAiPanelScan,
            onSetShowPaywall = viewModel::setShowPaywallSheet,
            onSetShowSettings = viewModel::setShowSettingsSheet,
            onSetShowSavedSurveys = viewModel::setShowSavedSurveysSheet,
            onSetShowExport = viewModel::setShowExportSheet,
            onGeneratePdf = viewModel::generateProposalPdf,
            onBuildCsv = viewModel::buildCsvExport,
            onBuildPermitText = viewModel::buildPermitSummaryText,
            onImportJson = viewModel::importSurveyJson,
            onSetThemeMode = viewModel::setThemeMode,
            onSetDynamicColor = viewModel::setUseDynamicColor,
            onSetDebugProPreview = viewModel::setDebugProPreview,
            onPurchaseSku = viewModel::launchPurchase,
            onRestorePurchases = viewModel::restorePurchases,
            onSignInGoogle = viewModel::signInWithGoogle,
            onSignOut = viewModel::signOut,
            onCloudSync = viewModel::syncCurrentSurveyToCloud,
            onClearSnackbar = viewModel::clearSnackbar,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun EvLoadWorkbenchScreen(
    state: EvLoadUiState,
    onCycleServiceRating: () -> Unit,
    onSelectServiceRating: (ServiceRating) -> Unit,
    onSelectMode: (WorkbenchMode) -> Unit,
    onUpdateSurvey: ((PanelSurveyInput) -> PanelSurveyInput) -> Unit,
    onSetCalcMethod: (CalcMethod) -> Unit,
    onSetEvseAmperage: (EvseAmperage) -> Unit,
    onSetConductorMaterial: (ConductorMaterial) -> Unit,
    onSetWiringMethod: (WiringMethod) -> Unit,
    onToggleEvems: () -> Unit,
    onSaveSurvey: () -> Unit,
    onNewSurvey: () -> Unit,
    onLoadSurvey: (PanelSurveyInput) -> Unit,
    onDeleteSurvey: (String) -> Unit,
    onSetCameraHudOpen: (Boolean) -> Unit,
    onRunAiScan: (Bitmap?) -> Unit,
    onSetShowPaywall: (Boolean) -> Unit,
    onSetShowSettings: (Boolean) -> Unit,
    onSetShowSavedSurveys: (Boolean) -> Unit,
    onSetShowExport: (Boolean) -> Unit,
    onGeneratePdf: (String, (File) -> Unit) -> Unit,
    onBuildCsv: () -> String,
    onBuildPermitText: () -> String,
    onImportJson: (String) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetDebugProPreview: (Boolean) -> Unit,
    onPurchaseSku: (Activity, BillingSku) -> Unit,
    onRestorePurchases: () -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOut: () -> Unit,
    onCloudSync: () -> Unit,
    onClearSnackbar: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var localToastMessage by remember { mutableStateOf<String?>(null) }

    val activeBanner = state.snackbarMessage
        ?: state.billingState.statusMessage
        ?: state.cloudSyncState.statusMessage
        ?: localToastMessage

    LaunchedEffect(activeBanner) {
        if (!activeBanner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(activeBanner)
            localToastMessage = null
            onClearSnackbar()
        }
    }

    val pdfBrandTitle = "${stringResource(R.string.app_name)} — ${stringResource(R.string.app_subtitle)}"

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            TopHudBar(
                serviceAmps = state.loadResult.serviceAmps,
                continuousLimitAmps = state.loadResult.continuousThresholdAmps.toInt(),
                isProUnlocked = state.isProUnlocked,
                onCycleServiceRating = onCycleServiceRating,
                onOpenCameraHud = { onSetCameraHudOpen(true) },
                onOpenSavedSurveys = { onSetShowSavedSurveys(true) },
                onOpenPaywall = { onSetShowPaywall(true) },
                onOpenSettings = { onSetShowSettings(true) },
            )
            WorkbenchScrollBody(
                state = state,
                onSelectServiceRating = onSelectServiceRating,
                onSelectMode = onSelectMode,
                onUpdateSurvey = onUpdateSurvey,
                onSetCalcMethod = onSetCalcMethod,
                onSetEvseAmperage = onSetEvseAmperage,
                onSetConductorMaterial = onSetConductorMaterial,
                onSetWiringMethod = onSetWiringMethod,
                onToggleEvems = onToggleEvems,
                onSaveSurvey = onSaveSurvey,
                onNewSurvey = onNewSurvey,
                onOpenExport = { onSetShowExport(true) },
                onCloudSync = onCloudSync,
            )
        }
    }

    EvLoadModalHost(
        state = state,
        pdfBrandTitle = pdfBrandTitle,
        onSetCameraHudOpen = onSetCameraHudOpen,
        onRunAiScan = onRunAiScan,
        onSetShowPaywall = onSetShowPaywall,
        onPurchaseSku = onPurchaseSku,
        onRestorePurchases = onRestorePurchases,
        onSetShowSettings = onSetShowSettings,
        onSetThemeMode = onSetThemeMode,
        onSetDynamicColor = onSetDynamicColor,
        onSetDebugProPreview = onSetDebugProPreview,
        onSignInGoogle = onSignInGoogle,
        onSignOut = onSignOut,
        onSetShowSavedSurveys = onSetShowSavedSurveys,
        onLoadSurvey = onLoadSurvey,
        onDeleteSurvey = onDeleteSurvey,
        onNewSurvey = onNewSurvey,
        onSetShowExport = onSetShowExport,
        onBuildPermitText = onBuildPermitText,
        onBuildCsv = onBuildCsv,
        onGeneratePdf = onGeneratePdf,
        onImportJson = onImportJson,
        onShowLocalToast = { localToastMessage = it },
    )
}

@Composable
private fun WorkbenchScrollBody(
    state: EvLoadUiState,
    onSelectServiceRating: (ServiceRating) -> Unit,
    onSelectMode: (WorkbenchMode) -> Unit,
    onUpdateSurvey: ((PanelSurveyInput) -> PanelSurveyInput) -> Unit,
    onSetCalcMethod: (CalcMethod) -> Unit,
    onSetEvseAmperage: (EvseAmperage) -> Unit,
    onSetConductorMaterial: (ConductorMaterial) -> Unit,
    onSetWiringMethod: (WiringMethod) -> Unit,
    onToggleEvems: () -> Unit,
    onSaveSurvey: () -> Unit,
    onNewSurvey: () -> Unit,
    onOpenExport: () -> Unit,
    onCloudSync: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ServicePanelCapacityCanvas(
            survey = state.currentSurvey,
            loadResult = state.loadResult,
            onSelectServiceRating = onSelectServiceRating,
            onToggleRange = {
                onUpdateSurvey { it.copy(hasElectricRange = !it.hasElectricRange) }
            },
            onToggleDryer = {
                onUpdateSurvey { it.copy(hasElectricDryer = !it.hasElectricDryer) }
            },
            onToggleWaterHeater = {
                onUpdateSurvey { it.copy(hasWaterHeater = !it.hasWaterHeater) }
            },
            onToggleEvems = onToggleEvems,
        )

        WorkbenchModeSwitcher(
            activeMode = state.mode,
            onSelectMode = onSelectMode,
        )

        when (state.mode) {
            WorkbenchMode.LOAD_CALC -> LoadCalcPanel(
                survey = state.currentSurvey,
                loadResult = state.loadResult,
                onUpdateSurvey = onUpdateSurvey,
                onSetCalcMethod = onSetCalcMethod,
                onSetEvseAmperage = onSetEvseAmperage,
                onToggleEvems = onToggleEvems,
                onSaveSurvey = onSaveSurvey,
                onNewSurvey = onNewSurvey,
            )
            WorkbenchMode.WIRE_DROP -> WireAndDropPanel(
                survey = state.currentSurvey,
                wireResult = state.wireResult,
                onSetEvseAmperage = onSetEvseAmperage,
                onSetConductorMaterial = onSetConductorMaterial,
                onSetWiringMethod = onSetWiringMethod,
                onUpdateSurvey = onUpdateSurvey,
            )
            WorkbenchMode.EV_BID -> EvBidPanel(
                survey = state.currentSurvey,
                bidResult = state.bidResult,
                isProUnlocked = state.isProUnlocked,
                onUpdateSurvey = onUpdateSurvey,
                onOpenExport = onOpenExport,
                onSyncSurvey = onCloudSync,
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun EvLoadModalHost(
    state: EvLoadUiState,
    pdfBrandTitle: String,
    onSetCameraHudOpen: (Boolean) -> Unit,
    onRunAiScan: (Bitmap?) -> Unit,
    onSetShowPaywall: (Boolean) -> Unit,
    onPurchaseSku: (Activity, BillingSku) -> Unit,
    onRestorePurchases: () -> Unit,
    onSetShowSettings: (Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetDebugProPreview: (Boolean) -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOut: () -> Unit,
    onSetShowSavedSurveys: (Boolean) -> Unit,
    onLoadSurvey: (PanelSurveyInput) -> Unit,
    onDeleteSurvey: (String) -> Unit,
    onNewSurvey: () -> Unit,
    onSetShowExport: (Boolean) -> Unit,
    onBuildPermitText: () -> String,
    onBuildCsv: () -> String,
    onGeneratePdf: (String, (File) -> Unit) -> Unit,
    onImportJson: (String) -> Unit,
    onShowLocalToast: (String) -> Unit,
) {
    if (state.isCameraHudOpen) {
        CameraHudModalSheet(
            isAnalyzing = state.isAiAnalyzing,
            onDismiss = { onSetCameraHudOpen(false) },
            onAnalyzeBitmap = onRunAiScan,
        )
    }

    if (state.showPaywallSheet) {
        PaywallModalSheet(
            billingState = state.billingState,
            onDismiss = { onSetShowPaywall(false) },
            onPurchaseSku = onPurchaseSku,
            onRestorePurchases = onRestorePurchases,
        )
    }

    if (state.showSettingsSheet) {
        SettingsModalSheet(
            preferences = state.preferences,
            cloudSyncState = state.cloudSyncState,
            onDismiss = { onSetShowSettings(false) },
            onSetThemeMode = onSetThemeMode,
            onSetDynamicColor = onSetDynamicColor,
            onSetDebugProPreview = onSetDebugProPreview,
            onSignInGoogle = onSignInGoogle,
            onSignOut = onSignOut,
        )
    }

    if (state.showSavedSurveysSheet) {
        SavedSurveysModalSheet(
            surveys = state.savedSurveys,
            isProUnlocked = state.isProUnlocked,
            onDismiss = { onSetShowSavedSurveys(false) },
            onSelectSurvey = onLoadSurvey,
            onDeleteSurvey = onDeleteSurvey,
            onNewSurvey = onNewSurvey,
        )
    }

    if (state.showExportSheet) {
        ExportModalSheet(
            currentSurvey = state.currentSurvey,
            permitSummaryText = onBuildPermitText(),
            csvText = onBuildCsv(),
            onDismiss = { onSetShowExport(false) },
            onGeneratePdf = { onFileReady -> onGeneratePdf(pdfBrandTitle, onFileReady) },
            onImportJson = onImportJson,
            onShowMessage = onShowLocalToast,
        )
    }
}

@Composable
private fun TopHudBar(
    serviceAmps: Int,
    continuousLimitAmps: Int,
    isProUnlocked: Boolean,
    onCycleServiceRating: () -> Unit,
    onOpenCameraHud: () -> Unit,
    onOpenSavedSurveys: () -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onCycleServiceRating)
                        .testTag("pill_bus_rating"),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = stringResource(R.string.hud_bus_pill, serviceAmps, continuousLimitAmps),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Surface(
                onClick = onOpenPaywall,
                shape = RoundedCornerShape(10.dp),
                color = if (isProUnlocked) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_tier_badge"),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isProUnlocked) {
                            stringResource(R.string.badge_pro_active)
                        } else {
                            stringResource(R.string.badge_free_tier)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isProUnlocked) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }

            IconButton(
                onClick = onOpenCameraHud,
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("btn_open_camera_hud"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = stringResource(R.string.cd_camera_scan),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            IconButton(
                onClick = onOpenSavedSurveys,
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("btn_open_saved_surveys"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = stringResource(R.string.cd_saved_surveys),
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("btn_open_settings"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                )
            }
        }
    }
}

@Composable
private fun WorkbenchModeSwitcher(
    activeMode: WorkbenchMode,
    onSelectMode: (WorkbenchMode) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("workbench_mode_switcher"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ModeSegmentButton(
            label = stringResource(R.string.mode_load_calc),
            selected = activeMode == WorkbenchMode.LOAD_CALC,
            onClick = { onSelectMode(WorkbenchMode.LOAD_CALC) },
            modifier = Modifier
                .weight(1f)
                .testTag("tab_load_calc"),
        )
        ModeSegmentButton(
            label = stringResource(R.string.mode_wire_drop),
            selected = activeMode == WorkbenchMode.WIRE_DROP,
            onClick = { onSelectMode(WorkbenchMode.WIRE_DROP) },
            modifier = Modifier
                .weight(1f)
                .testTag("tab_wire_drop"),
        )
        ModeSegmentButton(
            label = stringResource(R.string.mode_ev_bid),
            selected = activeMode == WorkbenchMode.EV_BID,
            onClick = { onSelectMode(WorkbenchMode.EV_BID) },
            modifier = Modifier
                .weight(1f)
                .testTag("tab_ev_bid"),
        )
    }
}

@Composable
private fun ModeSegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
