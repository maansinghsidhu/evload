package com.northfield.evload.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.evLoadDataStore: DataStore<Preferences> by preferencesDataStore(name = "evload_prefs")

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class EvLoadPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val debugProPreview: Boolean = false,
    val defaultHourlyRate: Double = 135.0,
    val defaultMarkupPercent: Double = 22.0,
    val defaultPermitFee: Double = 185.0,
)

class EvLoadPreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val DEFAULT_HOURLY_RATE = doublePreferencesKey("default_hourly_rate")
        val DEFAULT_MARKUP_PERCENT = doublePreferencesKey("default_markup_percent")
        val DEFAULT_PERMIT_FEE = doublePreferencesKey("default_permit_fee")
    }

    val preferencesFlow: Flow<EvLoadPreferences> = context.evLoadDataStore.data
        .map { prefs ->
            EvLoadPreferences(
                themeMode = prefs[Keys.THEME_MODE]
                    ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                    ?: ThemeMode.SYSTEM,
                useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
                debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
                defaultHourlyRate = prefs[Keys.DEFAULT_HOURLY_RATE] ?: 135.0,
                defaultMarkupPercent = prefs[Keys.DEFAULT_MARKUP_PERCENT] ?: 22.0,
                defaultPermitFee = prefs[Keys.DEFAULT_PERMIT_FEE] ?: 185.0,
            )
        }
        .flowOn(Dispatchers.IO)

    suspend fun getSnapshot(): EvLoadPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        withContext(Dispatchers.IO) {
            context.evLoadDataStore.edit { it[Keys.THEME_MODE] = mode.name }
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.evLoadDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.evLoadDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun updateBidDefaults(hourlyRate: Double, markupPercent: Double, permitFee: Double) {
        withContext(Dispatchers.IO) {
            context.evLoadDataStore.edit { prefs ->
                prefs[Keys.DEFAULT_HOURLY_RATE] = hourlyRate.coerceIn(25.0, 450.0)
                prefs[Keys.DEFAULT_MARKUP_PERCENT] = markupPercent.coerceIn(0.0, 100.0)
                prefs[Keys.DEFAULT_PERMIT_FEE] = permitFee.coerceIn(0.0, 2500.0)
            }
        }
    }
}
