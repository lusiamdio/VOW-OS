package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DwiCalculator
import com.example.data.WellnessRepository
import com.example.data.local.AppPreferences
import com.example.data.local.SeedData
import com.example.model.AssessmentData
import com.example.model.CorporatePlan
import com.example.model.DailyLog
import com.example.model.DwiScores
import com.example.model.FoodItem
import com.example.model.FoodLog
import com.example.model.GoalFrequency
import com.example.model.HistoricalRecord
import com.example.model.Insight
import com.example.model.MealCategory
import com.example.model.MoodType
import com.example.model.NotificationSettings
import com.example.model.PredictiveInsight
import com.example.model.Recommendation
import com.example.model.ReportConfig
import com.example.model.SurveyQuestion
import com.example.model.ThemeMode
import com.example.model.UserProfileData
import com.example.model.UserRole
import com.example.model.VeeChatMessage
import com.example.model.WearableData
import com.example.model.WeeklySummaryData
import com.example.model.WellnessGoal
import com.example.model.WellnessPillar
import com.example.system.TtsManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "VowViewModel"

sealed interface AiBannerState {
    data object Idle : AiBannerState
    data class Loading(val label: String) : AiBannerState
    data class Error(val message: String) : AiBannerState
}

data class VowUiState(
    val preferences: AppPreferences = AppPreferences(),
    val latestLog: DailyLog = DailyLog(
        date = SeedData.todayDate(),
        sleepHours = 7.6f,
        sleepQuality = 4,
        mood = MoodType.Happy,
        stressLevel = 2,
        energyLevel = 4,
        nutritionQuality = 4,
        physicalActivityMinutes = 48,
        socialInteractions = 5,
        mindfulMinutes = 18,
        environmentSatisfaction = 4,
        notes = ""
    ),
    val dwiScores: DwiScores = DwiCalculator.calculate(
        DailyLog(
            date = SeedData.todayDate(),
            sleepHours = 7.6f,
            sleepQuality = 4,
            mood = MoodType.Happy,
            stressLevel = 2,
            energyLevel = 4,
            nutritionQuality = 4,
            physicalActivityMinutes = 48,
            socialInteractions = 5,
            mindfulMinutes = 18,
            environmentSatisfaction = 4
        )
    ),
    val history: List<HistoricalRecord> = emptyList(),
    val goals: List<WellnessGoal> = emptyList(),
    val foodLog: FoodLog = FoodLog(emptyList(), emptyList(), emptyList(), emptyList()),
    val wearable: WearableData = SeedData.seedWearableData(),
    val insights: List<Insight> = SeedData.seedInsights(),
    val recommendations: List<Recommendation> = SeedData.seedRecommendations(),
    val weeklySummary: WeeklySummaryData? = null,
    val veeMessages: List<VeeChatMessage> = listOf(
        VeeChatMessage(
            id = "welcome_vee",
            isUser = false,
            text = "Hi! I'm Vee, your holistic wellness coach. Ask me anything about your Dynamic Wellness Index, recovery, sleep, or tap \"Suggest a goal\" below."
        )
    ),
    val isVeeStreaming: Boolean = false,
    val veeError: String? = null,
    val onboardingSuggestedGoals: List<WellnessGoal> = emptyList(),
    val onboardingAiLoading: Boolean = false,
    val onboardingAiError: String? = null,
    val sentimentResult: String? = null,
    val sentimentLoading: Boolean = false,
    val sentimentError: String? = null,
    val mealSuggestions: List<FoodItem> = emptyList(),
    val mealAiLoading: Boolean = false,
    val mealAiError: String? = null,
    val isSyncingWearable: Boolean = false,
    val aiStatus: AiBannerState = AiBannerState.Idle,
    val corporateInsights: List<PredictiveInsight> = SeedData.predictiveInsights,
    val corporateInsightsLoading: Boolean = false,
    val corporateInsightsError: String? = null,
    val surveyQuestions: List<SurveyQuestion> = SeedData.initialSurveyQuestions,
    val surveyLoading: Boolean = false,
    val surveyError: String? = null,
    val enterpriseTermExplanation: String? = null,
    val enterpriseTermLoading: Boolean = false,
    val generatedReports: List<ReportConfig> = listOf(
        ReportConfig("Q4 Workforce Vitality", "Executive Summary", "Last 90 Days", listOf("All Departments"), true)
    ),
    val watchVeeReply: String = "Your DWI looks steady today. Tap a prompt below for a quick check-in.",
    val watchVeeLoading: Boolean = false,
    val stressGuardVisible: Boolean = true,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val cloudSyncing: Boolean = false,
    val lastCloudSync: String = "Local only",
    val toastMessage: String? = null
)

class VowViewModel(
    private val repository: WellnessRepository,
    val ttsManager: TtsManager,
    private val onWidgetDataChanged: () -> Unit = {}
) : ViewModel() {

    private val _extra = MutableStateFlow(ExtraState())
    private var cloudRestoreJob: Job? = null

    private data class ExtraState(
        val insights: List<Insight> = SeedData.seedInsights(),
        val recommendations: List<Recommendation> = SeedData.seedRecommendations(),
        val wearable: WearableData = SeedData.seedWearableData(),
        val veeMessages: List<VeeChatMessage> = listOf(
            VeeChatMessage(
                id = "welcome_vee",
                isUser = false,
                text = "Hi! I'm Vee, your holistic wellness coach. Ask me anything about your Dynamic Wellness Index, sleep, stress, or tap \"Suggest a goal\" below."
            )
        ),
        val isVeeStreaming: Boolean = false,
        val veeError: String? = null,
        val onboardingSuggestedGoals: List<WellnessGoal> = emptyList(),
        val onboardingAiLoading: Boolean = false,
        val onboardingAiError: String? = null,
        val sentimentResult: String? = null,
        val sentimentLoading: Boolean = false,
        val sentimentError: String? = null,
        val mealSuggestions: List<FoodItem> = emptyList(),
        val mealAiLoading: Boolean = false,
        val mealAiError: String? = null,
        val isSyncingWearable: Boolean = false,
        val aiStatus: AiBannerState = AiBannerState.Idle,
        val corporateInsights: List<PredictiveInsight> = SeedData.predictiveInsights,
        val corporateInsightsLoading: Boolean = false,
        val corporateInsightsError: String? = null,
        val surveyQuestions: List<SurveyQuestion> = SeedData.initialSurveyQuestions,
        val surveyLoading: Boolean = false,
        val surveyError: String? = null,
        val enterpriseTermExplanation: String? = null,
        val enterpriseTermLoading: Boolean = false,
        val generatedReports: List<ReportConfig> = listOf(
            ReportConfig("Q4 Workforce Vitality", "Executive Summary", "Last 90 Days", listOf("All Departments"), true)
        ),
        val watchVeeReply: String = "Your DWI looks steady today. Tap a prompt below for a quick check-in.",
        val watchVeeLoading: Boolean = false,
        val stressGuardVisible: Boolean = true,
        val signedInEmail: String? = null,
        val signedInUid: String? = null,
        val cloudSyncing: Boolean = false,
        val lastCloudSync: String = "Local only",
        val toastMessage: String? = null
    )

    private val coreFlow = combine(
        repository.preferences,
        repository.dailyLogs,
        repository.historicalRecords,
        repository.goals,
        repository.foodLog
    ) { prefs, logs, history, goals, food ->
        CoreBundle(prefs, logs.firstOrNull(), history, goals, food)
    }

    private data class CoreBundle(
        val prefs: AppPreferences,
        val latestLog: DailyLog?,
        val history: List<HistoricalRecord>,
        val goals: List<WellnessGoal>,
        val food: FoodLog
    )

    val uiState: StateFlow<VowUiState> = combine(
        coreFlow,
        repository.weeklySummary,
        _extra
    ) { core, summary, extra ->
        val log = core.latestLog ?: DailyLog(
            date = SeedData.todayDate(),
            sleepHours = 7.6f,
            sleepQuality = 4,
            mood = MoodType.Happy,
            stressLevel = 2,
            energyLevel = 4,
            nutritionQuality = 4,
            physicalActivityMinutes = 48,
            socialInteractions = 5,
            mindfulMinutes = 18,
            environmentSatisfaction = 4
        )
        val scores = DwiCalculator.calculate(log)
        VowUiState(
            preferences = core.prefs,
            latestLog = log,
            dwiScores = scores,
            history = core.history,
            goals = core.goals,
            foodLog = core.food,
            wearable = extra.wearable,
            insights = extra.insights,
            recommendations = extra.recommendations,
            weeklySummary = summary,
            veeMessages = extra.veeMessages,
            isVeeStreaming = extra.isVeeStreaming,
            veeError = extra.veeError,
            onboardingSuggestedGoals = extra.onboardingSuggestedGoals,
            onboardingAiLoading = extra.onboardingAiLoading,
            onboardingAiError = extra.onboardingAiError,
            sentimentResult = extra.sentimentResult,
            sentimentLoading = extra.sentimentLoading,
            sentimentError = extra.sentimentError,
            mealSuggestions = extra.mealSuggestions,
            mealAiLoading = extra.mealAiLoading,
            mealAiError = extra.mealAiError,
            isSyncingWearable = extra.isSyncingWearable,
            aiStatus = extra.aiStatus,
            corporateInsights = extra.corporateInsights,
            corporateInsightsLoading = extra.corporateInsightsLoading,
            corporateInsightsError = extra.corporateInsightsError,
            surveyQuestions = extra.surveyQuestions,
            surveyLoading = extra.surveyLoading,
            surveyError = extra.surveyError,
            enterpriseTermExplanation = extra.enterpriseTermExplanation,
            enterpriseTermLoading = extra.enterpriseTermLoading,
            generatedReports = extra.generatedReports,
            watchVeeReply = extra.watchVeeReply,
            watchVeeLoading = extra.watchVeeLoading,
            stressGuardVisible = extra.stressGuardVisible,
            signedInEmail = extra.signedInEmail,
            signedInUid = extra.signedInUid,
            cloudSyncing = extra.cloudSyncing,
            lastCloudSync = extra.lastCloudSync,
            toastMessage = extra.toastMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VowUiState()
    )

    val isSpeaking: StateFlow<Boolean> = ttsManager.isSpeaking

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun clearToast() {
        _extra.value = _extra.value.copy(toastMessage = null)
    }

    private fun showToast(msg: String) {
        _extra.value = _extra.value.copy(toastMessage = msg)
    }

    // Preferences & Session
    fun selectRole(role: UserRole) {
        viewModelScope.launch { repository.setUserRole(role) }
    }

    fun togglePersonalTheme() {
        val current = uiState.value.preferences.themeMode
        val next = if (current == ThemeMode.PERSONAL_DARK) ThemeMode.PERSONAL_LIGHT else ThemeMode.PERSONAL_DARK
        viewModelScope.launch { repository.setThemeMode(next) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun toggleFocusMode() {
        val next = !uiState.value.preferences.focusModeEnabled
        viewModelScope.launch { repository.setFocusMode(next) }
    }

    fun updateProfile(profile: UserProfileData) {
        viewModelScope.launch {
            repository.updateProfile(profile)
            showToast("Profile updated")
        }
    }

    fun completeOnboarding(profile: UserProfileData, selectedGoals: List<WellnessGoal>) {
        viewModelScope.launch {
            repository.updateProfile(profile)
            selectedGoals.forEach { repository.addGoal(it) }
            repository.setUserRole(UserRole.PERSONAL)
            repository.setOnboardingCompleted(true)
        }
    }

    fun setCorporatePlan(plan: CorporatePlan) {
        viewModelScope.launch {
            repository.setCorporatePlan(plan)
            showToast("Switched to ${plan.label} plan")
        }
    }

    fun updateNotificationSettings(settings: NotificationSettings) {
        viewModelScope.launch { repository.updateNotificationSettings(settings) }
    }

    fun dismissNotificationBanner() {
        viewModelScope.launch { repository.dismissNotificationBanner() }
    }

    fun incrementWater() {
        viewModelScope.launch { repository.incrementWater() }
    }

    fun logout() {
        ttsManager.stop()
        viewModelScope.launch { repository.logout() }
    }

    // Daily Log & DWI
    fun submitDailyLog(log: DailyLog) {
        viewModelScope.launch {
            val scores = repository.saveDailyLog(log)
            onWidgetDataChanged()
            _extra.value = _extra.value.copy(
                wearable = _extra.value.wearable.copy(
                    steps = log.steps ?: _extra.value.wearable.steps,
                    activeCalories = log.activeCalories ?: _extra.value.wearable.activeCalories,
                    sleepDurationHours = log.sleepHours
                ),
                toastMessage = "Check-in saved • DWI ${scores.overall}/1000"
            )
            refreshInsightsAndRecommendations(log, scores)
        }
    }

    fun logWatchMood(mood: MoodType) {
        val updated = uiState.value.latestLog.copy(mood = mood)
        viewModelScope.launch {
            val scores = repository.saveDailyLog(updated)
            onWidgetDataChanged()
            showToast("Mood synced from Watch: ${mood.label} (DWI ${scores.overall})")
        }
    }

    fun updateWatchBiometrics(rhr: Int, hrv: Int, spo2: Int) {
        val updated = uiState.value.latestLog.copy(
            restingHeartRate = rhr,
            heartRateVariability = hrv,
            bloodOxygen = spo2
        )
        viewModelScope.launch {
            repository.saveDailyLog(updated)
            onWidgetDataChanged()
            showToast("Vitals synced: $rhr bpm • $hrv ms • $spo2%")
        }
    }

    fun dismissStressGuard() {
        _extra.value = _extra.value.copy(stressGuardVisible = false)
    }

    private fun startCloudRestoreListeners(uid: String) {
        cloudRestoreJob?.cancel()
        cloudRestoreJob = viewModelScope.launch {
            launch {
                repository.observeCloudDailyLogs(uid)?.collect { logs ->
                    if (logs.isNotEmpty()) {
                        repository.applyRemoteDailyLogs(logs)
                        onWidgetDataChanged()
                    }
                }
            }
            launch {
                repository.observeCloudGoals(uid)?.collect { remoteGoals ->
                    if (remoteGoals.isNotEmpty()) {
                        repository.applyRemoteGoals(remoteGoals)
                        onWidgetDataChanged()
                    }
                }
            }
            launch {
                repository.observeCloudFoodLogs(uid)?.collect { remoteFoods ->
                    if (remoteFoods.isNotEmpty()) {
                        repository.applyRemoteFoodLogs(remoteFoods)
                    }
                }
            }
        }
    }

    fun onGoogleSignedIn(uid: String, email: String?, displayName: String?) {
        _extra.value = _extra.value.copy(
            signedInUid = uid,
            signedInEmail = email,
            cloudSyncing = true,
            lastCloudSync = "Restoring…"
        )
        viewModelScope.launch {
            if (!displayName.isNullOrBlank()) {
                repository.updateProfile(uiState.value.preferences.userProfile.copy(name = displayName))
            }
            val restoreResult = repository.restoreFromCloud(uid)
            val restoredCount = restoreResult.getOrDefault(0)
            if (restoredCount > 0) {
                onWidgetDataChanged()
                _extra.value = _extra.value.copy(
                    cloudSyncing = false,
                    lastCloudSync = "Restored ($restoredCount)",
                    toastMessage = "Restored $restoredCount cloud records"
                )
            } else {
                // First-time cloud user: back up local data immediately
                val pushResult = repository.syncAllToCloud()
                pushResult.onSuccess { pushed ->
                    _extra.value = _extra.value.copy(
                        cloudSyncing = false,
                        lastCloudSync = "Synced ($pushed items)",
                        toastMessage = "Cloud backup enabled ($pushed records)"
                    )
                }.onFailure { err ->
                    _extra.value = _extra.value.copy(
                        cloudSyncing = false,
                        lastCloudSync = "Sync failed",
                        toastMessage = err.localizedMessage ?: "Cloud sync unavailable."
                    )
                }
            }
            startCloudRestoreListeners(uid)
        }
    }

    fun onGoogleSignedOut() {
        cloudRestoreJob?.cancel()
        cloudRestoreJob = null
        _extra.value = _extra.value.copy(
            signedInUid = null,
            signedInEmail = null,
            cloudSyncing = false,
            lastCloudSync = "Local only"
        )
    }

    fun syncToCloud() {
        if (_extra.value.cloudSyncing) return
        val uid = _extra.value.signedInUid
        viewModelScope.launch {
            _extra.value = _extra.value.copy(cloudSyncing = true, lastCloudSync = "Syncing…")
            var restored = 0
            if (uid != null) {
                restored = repository.restoreFromCloud(uid).getOrDefault(0)
            }
            val result = repository.syncAllToCloud()
            result.onSuccess { pushed ->
                onWidgetDataChanged()
                val label = if (restored > 0) "Synced (↓$restored ↑$pushed)" else "Synced ($pushed items)"
                _extra.value = _extra.value.copy(
                    cloudSyncing = false,
                    lastCloudSync = label,
                    toastMessage = "Two-way cloud sync complete"
                )
            }.onFailure { err ->
                _extra.value = _extra.value.copy(
                    cloudSyncing = false,
                    lastCloudSync = "Sync failed",
                    toastMessage = err.localizedMessage ?: "Sign in with Google to sync."
                )
            }
        }
    }

    fun applyHealthConnectSnapshot(snapshot: com.example.system.HealthConnectSnapshot) {
        viewModelScope.launch {
            val current = uiState.value.latestLog
            val updatedLog = current.copy(
                steps = snapshot.steps ?: current.steps,
                activeCalories = snapshot.activeCalories ?: current.activeCalories,
                sleepHours = snapshot.sleepHours ?: current.sleepHours,
                restingHeartRate = snapshot.restingHeartRate ?: current.restingHeartRate,
                heartRateVariability = snapshot.hrvMs ?: current.heartRateVariability,
                bloodOxygen = snapshot.bloodOxygen ?: current.bloodOxygen
            )
            repository.saveDailyLog(updatedLog)
            val currentWearable = _extra.value.wearable
            _extra.value = _extra.value.copy(
                wearable = currentWearable.copy(
                    steps = snapshot.steps ?: currentWearable.steps,
                    activeCalories = snapshot.activeCalories ?: currentWearable.activeCalories,
                    sleepDurationHours = snapshot.sleepHours ?: currentWearable.sleepDurationHours,
                    deepSleepHours = snapshot.deepSleepHours ?: currentWearable.deepSleepHours,
                    deviceName = snapshot.sourceLabel,
                    lastSynced = "Just now"
                ),
                isSyncingWearable = false,
                toastMessage = "Synced live vitals from Health Connect"
            )
        }
    }

    fun syncWearable() {
        viewModelScope.launch {
            _extra.value = _extra.value.copy(isSyncingWearable = true)
            delay(900)
            val current = _extra.value.wearable
            val nextSteps = (current.steps + 318).coerceAtMost(15000)
            val nextCal = (current.activeCalories + 24).coerceAtMost(950)
            val updatedWearable = current.copy(
                steps = nextSteps,
                activeCalories = nextCal,
                lastSynced = "Just now"
            )
            val updatedLog = uiState.value.latestLog.copy(steps = nextSteps, activeCalories = nextCal)
            repository.saveDailyLog(updatedLog)
            _extra.value = _extra.value.copy(
                wearable = updatedWearable,
                isSyncingWearable = false,
                toastMessage = "Synced with VOW Watch Ultra"
            )
        }
    }

    // Goals
    fun addGoal(description: String, pillar: WellnessPillar, target: Int, unit: String, frequency: GoalFrequency) {
        if (description.isBlank()) return
        val goal = WellnessGoal(
            id = UUID.randomUUID().toString(),
            description = description.trim(),
            pillar = pillar,
            target = target.coerceAtLeast(1),
            unit = unit.ifBlank { "times" },
            frequency = frequency,
            progress = 0,
            lastUpdated = SeedData.todayDate(),
            streak = 0
        )
        viewModelScope.launch {
            repository.addGoal(goal)
            showToast("Goal added to ${pillar.displayName}")
        }
    }

    fun addSuggestedGoalFromChat(messageId: String) {
        val msg = _extra.value.veeMessages.firstOrNull { it.id == messageId } ?: return
        val card = msg.suggestedGoal ?: return
        if (card.added) return
        addGoal(card.description, card.pillar, card.target, card.unit, card.frequency)
        _extra.value = _extra.value.copy(
            veeMessages = _extra.value.veeMessages.map {
                if (it.id == messageId) it.copy(suggestedGoal = card.copy(added = true)) else it
            }
        )
    }

    fun stepGoal(goal: WellnessGoal, delta: Int) {
        viewModelScope.launch {
            repository.updateGoalProgress(goal, delta)
            onWidgetDataChanged()
        }
    }

    fun deleteGoal(id: String) {
        viewModelScope.launch {
            repository.deleteGoal(id)
            onWidgetDataChanged()
        }
    }

    // Food Log
    fun addFoodItem(item: FoodItem) {
        viewModelScope.launch {
            repository.addFoodItem(item)
            showToast("Added ${item.name}")
        }
    }

    fun deleteFoodItem(id: String) {
        viewModelScope.launch { repository.deleteFoodItem(id) }
    }

    fun requestMealSuggestions(prompt: String, category: MealCategory) {
        viewModelScope.launch {
            _extra.value = _extra.value.copy(mealAiLoading = true, mealAiError = null)
            try {
                val results = repository.ai.suggestMeals(prompt, category)
                _extra.value = _extra.value.copy(mealSuggestions = results, mealAiLoading = false)
            } catch (e: TimeoutCancellationException) {
                _extra.value = _extra.value.copy(mealAiLoading = false, mealAiError = "AI request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Meal suggestion failed", e)
                _extra.value = _extra.value.copy(
                    mealAiLoading = false,
                    mealAiError = e.localizedMessage ?: "Couldn't reach Gemini AI."
                )
            }
        }
    }

    // AI Insights & Weekly Summary
    fun refreshInsightsAndRecommendations(
        log: DailyLog = uiState.value.latestLog,
        scores: DwiScores = uiState.value.dwiScores
    ) {
        viewModelScope.launch {
            _extra.value = _extra.value.copy(aiStatus = AiBannerState.Loading("Refreshing AI insights…"))
            try {
                val insights = repository.ai.generateDailyInsights(log, scores)
                val recs = repository.ai.generateRecommendations(scores)
                _extra.value = _extra.value.copy(
                    insights = insights,
                    recommendations = recs,
                    aiStatus = AiBannerState.Idle
                )
            } catch (e: TimeoutCancellationException) {
                _extra.value = _extra.value.copy(aiStatus = AiBannerState.Error("Insight generation timed out. Tap to retry."))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Insight refresh failed", e)
                _extra.value = _extra.value.copy(
                    aiStatus = AiBannerState.Error(e.localizedMessage ?: "Unable to refresh AI insights.")
                )
            }
        }
    }

    fun generateWeeklyReview() {
        viewModelScope.launch {
            _extra.value = _extra.value.copy(aiStatus = AiBannerState.Loading("Generating weekly AI review…"))
            try {
                val summary = repository.ai.generateWeeklySummary(uiState.value.history)
                repository.saveWeeklySummary(summary)
                _extra.value = _extra.value.copy(
                    aiStatus = AiBannerState.Idle,
                    toastMessage = "Weekly AI Review updated"
                )
            } catch (e: TimeoutCancellationException) {
                _extra.value = _extra.value.copy(aiStatus = AiBannerState.Error("Weekly review timed out."))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Weekly summary failed", e)
                _extra.value = _extra.value.copy(
                    aiStatus = AiBannerState.Error(e.localizedMessage ?: "Could not generate weekly review.")
                )
            }
        }
    }

    fun toggleVoiceSummaryPlayback() {
        if (ttsManager.isSpeaking.value) {
            ttsManager.stop()
        } else {
            val script = uiState.value.weeklySummary?.voiceScript
                ?: "Your Dynamic Wellness Index is ${uiState.value.dwiScores.overall} out of 1000. Keep up the great rhythm."
            viewModelScope.launch {
                _extra.value = _extra.value.copy(aiStatus = AiBannerState.Loading("Synthesizing AI voice note…"))
                val pcm = repository.ai.generateVoiceNotePcm(script)
                _extra.value = _extra.value.copy(aiStatus = AiBannerState.Idle)
                val played = if (pcm != null && pcm.isNotEmpty()) {
                    ttsManager.playPcmAudio(pcm)
                } else {
                    false
                }
                if (!played) {
                    ttsManager.speak(script)
                }
            }
        }
    }

    // Onboarding AI Goals
    fun generateOnboardingGoals(assessment: AssessmentData) {
        viewModelScope.launch {
            _extra.value = _extra.value.copy(onboardingAiLoading = true, onboardingAiError = null)
            try {
                val suggested = repository.ai.suggestOnboardingGoals(assessment)
                _extra.value = _extra.value.copy(
                    onboardingSuggestedGoals = suggested,
                    onboardingAiLoading = false
                )
            } catch (e: TimeoutCancellationException) {
                _extra.value = _extra.value.copy(
                    onboardingAiLoading = false,
                    onboardingAiError = "Goal generation timed out. You can retry or add custom goals below."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Onboarding goal generation failed", e)
                _extra.value = _extra.value.copy(
                    onboardingAiLoading = false,
                    onboardingAiError = e.localizedMessage ?: "Could not generate AI goals."
                )
            }
        }
    }

    // Facial Sentiment Calibration
    fun analyzeSentimentFrame(bitmap: Bitmap) {
        viewModelScope.launch {
            _extra.value = _extra.value.copy(sentimentLoading = true, sentimentError = null, sentimentResult = null)
            try {
                val label = repository.ai.analyzeFacialSentiment(bitmap)
                _extra.value = _extra.value.copy(sentimentResult = label, sentimentLoading = false)
            } catch (e: TimeoutCancellationException) {
                _extra.value = _extra.value.copy(
                    sentimentLoading = false,
                    sentimentError = "Sentiment analysis timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Facial sentiment failed", e)
                _extra.value = _extra.value.copy(
                    sentimentLoading = false,
                    sentimentError = e.localizedMessage ?: "Sentiment calibration failed."
                )
            }
        }
    }

    fun clearSentiment() {
        _extra.value = _extra.value.copy(sentimentResult = null, sentimentError = null)
    }

    // Vee Chat
    fun sendVeeMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _extra.value.isVeeStreaming) return
        val userMsg = VeeChatMessage(id = UUID.randomUUID().toString(), isUser = true, text = trimmed)
        val assistantId = UUID.randomUUID().toString()
        val placeholder = VeeChatMessage(id = assistantId, isUser = false, text = "")
        val historyPairs = _extra.value.veeMessages.map { it.isUser to it.text }

        _extra.value = _extra.value.copy(
            veeMessages = _extra.value.veeMessages + userMsg + placeholder,
            isVeeStreaming = true,
            veeError = null
        )

        val state = uiState.value
        val recentHistory = state.history.takeLast(3)
        val trend = when {
            recentHistory.size >= 2 && recentHistory.last().scores.overall - recentHistory.first().scores.overall >= 8 -> "positive"
            recentHistory.size >= 2 && recentHistory.last().scores.overall - recentHistory.first().scores.overall <= -8 -> "negative"
            else -> "neutral"
        }
        val goalsSummary = state.goals.joinToString("; ") { "${it.description} (${it.progress}/${it.target} ${it.unit})" }

        viewModelScope.launch {
            try {
                val (finalText, goalCard) = repository.ai.sendVeeChatMessage(
                    userName = state.preferences.userProfile.firstName,
                    scores = state.dwiScores,
                    goalsSummary = goalsSummary.ifBlank { "No active goals yet" },
                    trendLabel = trend,
                    latestMood = state.latestLog.mood.label,
                    latestStress = state.latestLog.stressLevel,
                    historyPairs = historyPairs,
                    userMessage = trimmed,
                    onPartial = { partial ->
                        _extra.value = _extra.value.copy(
                            veeMessages = _extra.value.veeMessages.map {
                                if (it.id == assistantId) it.copy(text = partial) else it
                            }
                        )
                    }
                )
                _extra.value = _extra.value.copy(
                    veeMessages = _extra.value.veeMessages.map {
                        if (it.id == assistantId) it.copy(text = finalText, suggestedGoal = goalCard) else it
                    },
                    isVeeStreaming = false
                )
            } catch (e: TimeoutCancellationException) {
                _extra.value = _extra.value.copy(
                    isVeeStreaming = false,
                    veeError = "Vee timed out. Please try again.",
                    veeMessages = _extra.value.veeMessages.filterNot { it.id == assistantId && it.text.isEmpty() }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Vee chat failed", e)
                _extra.value = _extra.value.copy(
                    isVeeStreaming = false,
                    veeError = e.localizedMessage ?: "Couldn't connect to Vee AI.",
                    veeMessages = _extra.value.veeMessages.filterNot { it.id == assistantId && it.text.isEmpty() }
                )
            }
        }
    }

    // Watch Vee AI prompt
    fun askWatchVee(prompt: String) {
        viewModelScope.launch {
            _extra.value = _extra.value.copy(watchVeeLoading = true)
            try {
                val reply = repository.ai.quickWatchPrompt(prompt, uiState.value.dwiScores)
                _extra.value = _extra.value.copy(watchVeeReply = reply, watchVeeLoading = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Watch Vee failed", e)
                _extra.value = _extra.value.copy(
                    watchVeeReply = e.localizedMessage ?: "AI unavailable right now.",
                    watchVeeLoading = false
                )
            }
        }
    }

    // Corporate AI
    fun refreshCorporateInsights() {
        viewModelScope.launch {
            _extra.value = _extra.value.copy(corporateInsightsLoading = true, corporateInsightsError = null)
            try {
                val result = repository.ai.generateCorporatePredictiveInsights(SeedData.companySummary)
                _extra.value = _extra.value.copy(corporateInsights = result, corporateInsightsLoading = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Corporate predictive insights failed", e)
                _extra.value = _extra.value.copy(
                    corporateInsightsLoading = false,
                    corporateInsightsError = e.localizedMessage ?: "Unable to refresh predictive insights."
                )
            }
        }
    }

    fun generateSurveyQuestions(topic: String) {
        viewModelScope.launch {
            _extra.value = _extra.value.copy(surveyLoading = true, surveyError = null)
            try {
                val qs = repository.ai.generatePulseSurveyQuestions(topic)
                _extra.value = _extra.value.copy(surveyQuestions = qs, surveyLoading = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Survey generation failed", e)
                _extra.value = _extra.value.copy(
                    surveyLoading = false,
                    surveyError = e.localizedMessage ?: "Survey generation failed."
                )
            }
        }
    }

    fun explainTerm(term: String) {
        viewModelScope.launch {
            _extra.value = _extra.value.copy(enterpriseTermLoading = true, enterpriseTermExplanation = null)
            try {
                val explanation = repository.ai.explainEnterpriseTerm(term)
                _extra.value = _extra.value.copy(enterpriseTermExplanation = explanation, enterpriseTermLoading = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Term explanation failed", e)
                _extra.value = _extra.value.copy(
                    enterpriseTermExplanation = e.localizedMessage ?: "Unable to explain term right now.",
                    enterpriseTermLoading = false
                )
            }
        }
    }

    fun clearTermExplanation() {
        _extra.value = _extra.value.copy(enterpriseTermExplanation = null)
    }

    fun createReport(config: ReportConfig) {
        _extra.value = _extra.value.copy(
            generatedReports = listOf(config) + _extra.value.generatedReports,
            toastMessage = "Report \"${config.title}\" created"
        )
    }

    override fun onCleared() {
        cloudRestoreJob?.cancel()
        ttsManager.stop()
        super.onCleared()
    }

    class Factory(
        private val repository: WellnessRepository,
        private val ttsManager: TtsManager,
        private val onWidgetDataChanged: () -> Unit = {}
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return VowViewModel(repository, ttsManager, onWidgetDataChanged) as T
        }
    }
}
