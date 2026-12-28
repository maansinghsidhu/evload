package com.northfield.evload

import android.app.Application
import androidx.room.Room
import com.northfield.evload.data.ai.PanelAiParserRepository
import com.northfield.evload.data.billing.PlayBillingRepository
import com.northfield.evload.data.local.EvLoadDatabase
import com.northfield.evload.data.prefs.EvLoadPreferencesRepository
import com.northfield.evload.data.sync.CloudSyncRepository

class EvLoadApplication : Application() {
    val database: EvLoadDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            EvLoadDatabase::class.java,
            "evload.db",
        ).build()
    }

    val preferencesRepository: EvLoadPreferencesRepository by lazy {
        EvLoadPreferencesRepository(applicationContext)
    }

    val billingRepository: PlayBillingRepository by lazy {
        PlayBillingRepository(applicationContext)
    }

    val aiParserRepository: PanelAiParserRepository by lazy {
        PanelAiParserRepository(applicationContext)
    }

    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(applicationContext)
    }
}
