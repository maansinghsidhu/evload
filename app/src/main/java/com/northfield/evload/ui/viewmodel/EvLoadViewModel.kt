package com.northfield.evload.ui.viewmodel

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.evload.EvLoadApplication
import com.northfield.evload.data.ai.PanelAiParserRepository
import com.northfield.evload.data.ai.ParsedPanelExtraction
import com.northfield.evload.data.billing.BillingSku
import com.northfield.evload.data.billing.BillingUiState
import com.northfield.evload.data.local.PanelSurveyEntity
import com.northfield.evload.data.prefs.EvLoadPreferences
import com.northfield.evload.data.prefs.ThemeMode
import com.northfield.evload.data.sync.CloudSyncState
import com.northfield.evload.domain.calc.EvBidEstimator
import com.northfield.evload.domain.calc.NecLoadCalculator
import com.northfield.evload.domain.calc.WireAndVoltageDropCalculator
import com.northfield.evload.domain.export.ExportFormatter
import com.northfield.evload.domain.model.CalcMethod
import com.northfield.evload.domain.model.ConductorMaterial
import com.northfield.evload.domain.model.EvBidResult
import com.northfield.evload.domain.model.EvseAmperage
import com.northfield.evload.domain.model.PanelLoadResult
import com.northfield.evload.domain.model.PanelSurveyInput
import com.northfield.evload.domain.model.ServiceRating
import com.northfield.evload.domain.model.WireSizingResult
import com.northfield.evload.domain.model.WiringMethod
import com.northfield.evload.domain.model.WorkbenchMode
import com.northfield.evload.widget.EvLoadCapacityWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

data class EvLoadUiState(
    val mode: WorkbenchMode = WorkbenchMode.LOAD_CALC,
    val currentSurvey: PanelSurveyInput = PanelSurveyInput(),
    val loadResult: PanelLoadResult = NecLoadCalculator.calculate(PanelSurveyInput()),
    val wireResult: WireSizingResult = WireAndVoltageDropCalculator.calculate(PanelSurveyInput()),
    val bidResult: EvBidResult = EvBidEstimator.calculate(
        PanelSurveyInput(),
        NecLoadCalculator.calculate(PanelSurveyInput()),
        WireAndVoltageDropCalculator.calculate(PanelSurveyInput()),
    ),
    val savedSurveys: List<PanelSurveyInput> = emptyList(),
    val preferences: EvLoadPreferences = EvLoadPreferences(),
    val billingState: BillingUiState = BillingUiState(),
    val cloudSyncState: CloudSyncState = CloudSyncState(),
    val isProUnlocked: Boolean = false,
    val isCameraHudOpen: Boolean = false,
    val isAiAnalyzing: Boolean = false,
    val latestAiExtraction: ParsedPanelExtraction? = null,
    val snackbarMessage: String? = null,
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showSavedSurveysSheet: Boolean = false,
    val showExportSheet: Boolean = false,
    val lastExportedPdfPath: String? = null,
) {
    companion object {
        const val FREE_SURVEY_LIMIT = 1
    }
}

class EvLoadViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {

    private val app = application as? EvLoadApplication
    private val surveyDao = app?.database?.panelSurveyDao()
    private val prefsRepo = app?.preferencesRepository
    private val billingRepo = app?.billingRepository
    private val aiRepo = app?.aiParserRepository ?: PanelAiParserRepository(application)
    private val syncRepo = app?.cloudSyncRepository

    @Volatile
    private var skipInitRoomLoad: Boolean = savedStateHandle.contains(KEY_DRAFT_SURVEY_JSON)

    private val modeFlow = MutableStateFlow(
        savedStateHandle.get<String>(KEY_WORKBENCH_MODE)
            ?.let { runCatching { WorkbenchMode.valueOf(it) }.getOrNull() }
            ?: WorkbenchMode.LOAD_CALC,
    )
    private val draftSurveyFlow = MutableStateFlow(
        savedStateHandle.get<String>(KEY_DRAFT_SURVEY_JSON)
            ?.let { ExportFormatter.fromSurveyJson(it).getOrNull() }
            ?: PanelSurveyInput(),
    )
    private val transientFlow = MutableStateFlow(TransientUiFlags())

    private data class TransientUiFlags(
        val isCameraHudOpen: Boolean = false,
        val isAiAnalyzing: Boolean = false,
        val latestAiExtraction: ParsedPanelExtraction? = null,
        val snackbarMessage: String? = null,
        val showPaywallSheet: Boolean = false,
        val showSettingsSheet: Boolean = false,
        val showSavedSurveysSheet: Boolean = false,
        val showExportSheet: Boolean = false,
        val lastExportedPdfPath: String? = null,
    )

    private val savedSurveysFlow = surveyDao?.observeAllSurveys()
        ?: MutableStateFlow(emptyList())

    private val prefsFlow = prefsRepo?.preferencesFlow
        ?: MutableStateFlow(EvLoadPreferences())

    private val billingFlow = billingRepo?.state
        ?: MutableStateFlow(BillingUiState())

    private val syncFlow = syncRepo?.state
        ?: MutableStateFlow(CloudSyncState())

    val uiState: StateFlow<EvLoadUiState> = combine(
        combine(modeFlow, draftSurveyFlow, transientFlow) { mode, survey, flags ->
            Triple(mode, survey, flags)
        },
        combine(savedSurveysFlow, prefsFlow, billingFlow, syncFlow) { saved, prefs, billing, sync ->
            CombinedSources(saved.map { it.toDomain() }, prefs, billing, sync)
        },
    ) { (mode, survey, flags), sources ->
        val load = NecLoadCalculator.calculate(survey)
        val wire = WireAndVoltageDropCalculator.calculate(survey)
        val bid = EvBidEstimator.calculate(survey, load, wire)
        val isPro = sources.billing.hasPlayEntitlement || sources.prefs.debugProPreview
        EvLoadUiState(
            mode = mode,
            currentSurvey = survey,
            loadResult = load,
            wireResult = wire,
            bidResult = bid,
            savedSurveys = sources.savedList,
            preferences = sources.prefs,
            billingState = sources.billing,
            cloudSyncState = sources.sync,
            isProUnlocked = isPro,
            isCameraHudOpen = flags.isCameraHudOpen,
            isAiAnalyzing = flags.isAiAnalyzing,
            latestAiExtraction = flags.latestAiExtraction,
            snackbarMessage = flags.snackbarMessage,
            showPaywallSheet = flags.showPaywallSheet,
            showSettingsSheet = flags.showSettingsSheet,
            showSavedSurveysSheet = flags.showSavedSurveysSheet,
            showExportSheet = flags.showExportSheet,
            lastExportedPdfPath = flags.lastExportedPdfPath,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EvLoadUiState(),
    )

    init {
        billingRepo?.connectAndRefresh()
        syncRepo?.refreshAuthState()
        viewModelScope.launch(Dispatchers.IO) {
            if (skipInitRoomLoad) return@launch
            val latest = runCatching { surveyDao?.getLatestSurvey()?.toDomain() }.getOrNull()
            if (latest != null && !skipInitRoomLoad) {
                draftSurveyFlow.value = latest
                savedStateHandle[KEY_DRAFT_SURVEY_JSON] = ExportFormatter.toSurveyJson(latest)
            } else if (!skipInitRoomLoad) {
                val prefs = runCatching { prefsRepo?.getSnapshot() }.getOrNull()
                if (prefs != null && !skipInitRoomLoad) {
                    updateSurvey {
                        it.copy(
                            hourlyLaborRate = prefs.defaultHourlyRate,
                            materialMarkupPercent = prefs.defaultMarkupPercent,
                            permitFee = prefs.defaultPermitFee,
                        )
                    }
                }
            }
        }
    }

    fun onAppResumed() {
        billingRepo?.refreshPurchases()
        syncRepo?.refreshAuthState()
    }

    fun setMode(mode: WorkbenchMode) {
        modeFlow.value = mode
        savedStateHandle[KEY_WORKBENCH_MODE] = mode.name
    }

    fun applyShortcutAction(action: String?) {
        when (action) {
            ACTION_NEC_CALC -> setMode(WorkbenchMode.LOAD_CALC)
            ACTION_NEW_EV_BID -> {
                skipInitRoomLoad = true
                draftNewSurveyInternal()
                setMode(WorkbenchMode.EV_BID)
            }
        }
    }

    fun updateSurvey(transform: (PanelSurveyInput) -> PanelSurveyInput) {
        skipInitRoomLoad = true
        draftSurveyFlow.update { current ->
            val updated = transform(current).copy(updatedAtEpochMs = System.currentTimeMillis())
            savedStateHandle[KEY_DRAFT_SURVEY_JSON] = ExportFormatter.toSurveyJson(updated)
            updated
        }
    }

    fun cycleServiceRating() {
        updateSurvey { it.copy(serviceRating = it.serviceRating.next()) }
    }

    fun setServiceRating(rating: ServiceRating) {
        updateSurvey { it.copy(serviceRating = rating) }
    }

    fun setCalcMethod(method: CalcMethod) {
        updateSurvey { it.copy(calcMethod = method) }
    }

    fun setEvseAmperage(amperage: EvseAmperage) {
        updateSurvey { it.copy(evseAmperage = amperage) }
    }

    fun setConductorMaterial(material: ConductorMaterial) {
        updateSurvey { it.copy(conductorMaterial = material) }
    }

    fun setWiringMethod(method: WiringMethod) {
        updateSurvey { it.copy(wiringMethod = method) }
    }

    fun toggleEvems() {
        updateSurvey { it.copy(evemsEnabled = !it.evemsEnabled) }
    }

    fun startNewSurvey() {
        val state = uiState.value
        if (!state.isProUnlocked && state.savedSurveys.size >= EvLoadUiState.FREE_SURVEY_LIMIT) {
            transientFlow.update {
                it.copy(
                    showPaywallSheet = true,
                    snackbarMessage = "Free tier includes 1 saved site survey. Upgrade to Pro for unlimited surveys.",
                )
            }
            return
        }
        draftNewSurveyInternal()
    }

    private fun draftNewSurveyInternal() {
        skipInitRoomLoad = true
        val prefs = uiState.value.preferences
        val fresh = PanelSurveyInput(
            id = "survey-${UUID.randomUUID().toString().take(8)}",
            projectName = "New EV Panel Survey",
            address = "",
            hourlyLaborRate = prefs.defaultHourlyRate,
            materialMarkupPercent = prefs.defaultMarkupPercent,
            permitFee = prefs.defaultPermitFee,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        draftSurveyFlow.value = fresh
        savedStateHandle[KEY_DRAFT_SURVEY_JSON] = ExportFormatter.toSurveyJson(fresh)
    }

    fun saveCurrentSurvey() {
        val state = uiState.value
        val existingIds = state.savedSurveys.map { it.id }.toSet()
        val isNewRecord = state.currentSurvey.id !in existingIds
        if (!state.isProUnlocked && isNewRecord && state.savedSurveys.size >= EvLoadUiState.FREE_SURVEY_LIMIT) {
            transientFlow.update {
                it.copy(
                    showPaywallSheet = true,
                    snackbarMessage = "Free tier saves 1 active survey; overwrite current or unlock Pro.",
                )
            }
            return
        }

        val toSave = state.currentSurvey.copy(updatedAtEpochMs = System.currentTimeMillis())
        draftSurveyFlow.value = toSave
        viewModelScope.launch(Dispatchers.IO) {
            surveyDao?.upsertSurvey(PanelSurveyEntity.fromDomain(toSave))
            app?.let { EvLoadCapacityWidget.refreshAll(it) }
            transientFlow.update { it.copy(snackbarMessage = "Saved \"${toSave.projectName}\"") }
        }
    }

    fun loadSurvey(survey: PanelSurveyInput) {
        draftSurveyFlow.value = survey
        transientFlow.update {
            it.copy(
                showSavedSurveysSheet = false,
                snackbarMessage = "Loaded \"${survey.projectName}\"",
            )
        }
    }

    fun deleteSurvey(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            surveyDao?.deleteSurveyById(id)
            app?.let { EvLoadCapacityWidget.refreshAll(it) }
            transientFlow.update { it.copy(snackbarMessage = "Survey deleted") }
        }
    }

    fun setCameraHudOpen(open: Boolean) {
        transientFlow.update { it.copy(isCameraHudOpen = open) }
    }

    fun runAiPanelScan(bitmap: Bitmap?) {
        val state = uiState.value
        if (!state.isProUnlocked && bitmap != null) {
            // Allow sample preview free, or gate live AI camera extraction to Pro if desired;
            // keep preview accessible while showing Pro capability clearly.
        }
        viewModelScope.launch {
            transientFlow.update { it.copy(isAiAnalyzing = true) }
            val result = aiRepo.analyzePanelOrBillImage(bitmap)
            updateSurvey { current ->
                current.copy(
                    serviceRating = result.toServiceRating(),
                    hasElectricRange = result.hasElectricRange,
                    hasElectricDryer = result.hasElectricDryer,
                    hasWaterHeater = result.hasWaterHeater,
                    hvacCoolingVa = result.hvacCoolingVa,
                    historicalPeakKw = result.historicalPeakKw ?: current.historicalPeakKw,
                    evemsEnabled = result.evemsRecommended,
                )
            }
            transientFlow.update {
                it.copy(
                    isAiAnalyzing = false,
                    isCameraHudOpen = false,
                    latestAiExtraction = result,
                    snackbarMessage = result.summaryNotes.ifBlank { "Panel scan applied" },
                )
            }
        }
    }

    fun generateProposalPdf(brandTitle: String, onReady: (File) -> Unit) {
        val state = uiState.value
        if (!state.isProUnlocked) {
            transientFlow.update { it.copy(showPaywallSheet = true) }
            return
        }
        val context = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            val outFile = File(context.cacheDir, "exports/evload_${state.currentSurvey.id}.pdf")
            val result = ExportFormatter.writeProposalPdf(
                outputFile = outFile,
                data = ExportFormatter.ProposalData(
                    survey = state.currentSurvey,
                    load = state.loadResult,
                    wire = state.wireResult,
                    bid = state.bidResult,
                    brandTitle = brandTitle,
                ),
            )
            result.onSuccess { file ->
                transientFlow.update {
                    it.copy(
                        lastExportedPdfPath = file.absolutePath,
                        snackbarMessage = "PDF proposal ready: ${file.name}",
                    )
                }
                launch(Dispatchers.Main) { onReady(file) }
            }.onFailure { err ->
                transientFlow.update {
                    it.copy(snackbarMessage = "PDF export failed: ${err.localizedMessage}")
                }
            }
        }
    }

    fun buildCsvExport(): String {
        val state = uiState.value
        return ExportFormatter.toCsv(
            survey = state.currentSurvey,
            load = state.loadResult,
            wire = state.wireResult,
            bid = state.bidResult,
        )
    }

    fun buildPermitSummaryText(): String {
        val state = uiState.value
        return ExportFormatter.toPermitSummaryText(
            survey = state.currentSurvey,
            load = state.loadResult,
            wire = state.wireResult,
            bid = state.bidResult,
        )
    }

    fun importSurveyJson(rawJson: String) {
        ExportFormatter.fromSurveyJson(rawJson)
            .onSuccess { imported ->
                draftSurveyFlow.value = imported.copy(updatedAtEpochMs = System.currentTimeMillis())
                transientFlow.update {
                    it.copy(
                        showExportSheet = false,
                        snackbarMessage = "Imported \"${imported.projectName}\"",
                    )
                }
            }
            .onFailure { err ->
                transientFlow.update {
                    it.copy(snackbarMessage = "Import rejected: ${err.localizedMessage}")
                }
            }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo?.setThemeMode(mode) }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo?.setUseDynamicColor(enabled) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo?.setDebugProPreview(enabled)
            transientFlow.update {
                it.copy(
                    snackbarMessage = if (enabled) {
                        "Pro Preview enabled"
                    } else {
                        "Switched to Free tier"
                    },
                )
            }
        }
    }

    fun launchPurchase(activity: Activity, sku: BillingSku) {
        billingRepo?.launchPurchase(activity, sku)
    }

    fun restorePurchases() {
        billingRepo?.restorePurchases()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch { syncRepo?.signInWithGoogle(activity) }
    }

    fun signOut() {
        syncRepo?.signOut()
    }

    fun syncCurrentSurveyToCloud() {
        val state = uiState.value
        if (!state.isProUnlocked) {
            transientFlow.update { it.copy(showPaywallSheet = true) }
            return
        }
        viewModelScope.launch { syncRepo?.syncSurvey(state.currentSurvey) }
    }

    fun setShowPaywallSheet(show: Boolean) {
        transientFlow.update { it.copy(showPaywallSheet = show) }
    }

    fun setShowSettingsSheet(show: Boolean) {
        transientFlow.update { it.copy(showSettingsSheet = show) }
    }

    fun setShowSavedSurveysSheet(show: Boolean) {
        transientFlow.update { it.copy(showSavedSurveysSheet = show) }
    }

    fun setShowExportSheet(show: Boolean) {
        transientFlow.update { it.copy(showExportSheet = show) }
    }

    fun clearSnackbar() {
        transientFlow.update { it.copy(snackbarMessage = null) }
        billingRepo?.clearStatusMessage()
        syncRepo?.clearStatusMessage()
    }

    private data class CombinedSources(
        val savedList: List<PanelSurveyInput>,
        val prefs: EvLoadPreferences,
        val billing: BillingUiState,
        val sync: CloudSyncState,
    )

    companion object {
        const val ACTION_NEC_CALC = "com.northfield.evload.ACTION_NEC_CALC"
        const val ACTION_NEW_EV_BID = "com.northfield.evload.ACTION_NEW_EV_BID"
        private const val KEY_WORKBENCH_MODE = "workbench_mode"
        private const val KEY_DRAFT_SURVEY_JSON = "draft_survey_json"
    }
}
