package com.example

import android.app.Application
import com.example.data.WellnessRepository
import com.example.data.ai.WellnessAiRepository
import com.example.data.local.PreferencesManager
import com.example.data.local.VowDatabase
import com.example.system.ReminderScheduler
import com.example.system.TtsManager

class AppContainer(application: Application) {
    val database: VowDatabase = VowDatabase.getInstance(application)
    val preferencesManager: PreferencesManager = PreferencesManager(application)
    val aiRepository: WellnessAiRepository = WellnessAiRepository()
    val cloudSyncRepository: com.example.data.cloud.CloudSyncRepository =
        com.example.data.cloud.CloudSyncRepository(application)
    val repository: WellnessRepository = WellnessRepository(database, preferencesManager, aiRepository, cloudSyncRepository)
    val ttsManager: TtsManager = TtsManager(application)
    val appContext: Application = application
}

class VowOsApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        ReminderScheduler.ensureChannel(this)
        // Note: App Check MUST be initialized in MainActivity.onCreate() with launch intent, never here.
        container = AppContainer(this)
    }
}
