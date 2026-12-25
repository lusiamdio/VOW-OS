package com.example.data

import com.example.data.ai.WellnessAiRepository
import com.example.data.local.AiSummaryEntity
import com.example.data.local.AppPreferences
import com.example.data.local.DailyLogEntity
import com.example.data.local.FoodItemEntity
import com.example.data.local.HistoricalRecordEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.SeedData
import com.example.data.local.VowDatabase
import com.example.data.local.WellnessGoalEntity
import com.example.model.CorporatePlan
import com.example.model.DailyLog
import com.example.model.DwiScores
import com.example.model.FoodItem
import com.example.model.FoodLog
import com.example.model.GoalFrequency
import com.example.model.HistoricalRecord
import com.example.model.MealCategory
import com.example.model.MoodType
import com.example.model.NotificationSettings
import com.example.model.PillarData
import com.example.model.ThemeMode
import com.example.model.UserProfileData
import com.example.model.UserRole
import com.example.model.WeeklySummaryData
import com.example.model.WellnessGoal
import com.example.model.WellnessPillar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

class WellnessRepository(
    private val db: VowDatabase,
    private val prefs: PreferencesManager,
    val ai: WellnessAiRepository,
    val cloud: com.example.data.cloud.CloudSyncRepository? = null
) {
    val preferences: Flow<AppPreferences> = prefs.preferencesFlow

    val dailyLogs: Flow<List<DailyLog>> = db.dailyLogDao().observeAllLogs().map { list ->
        list.map { it.toModel() }
    }

    val historicalRecords: Flow<List<HistoricalRecord>> = db.historicalRecordDao().observeAll().map { list ->
        list.map { it.toModel() }
    }

    val goals: Flow<List<WellnessGoal>> = db.wellnessGoalDao().observeGoals().map { list ->
        list.map { it.toModel() }
    }

    val foodLog: Flow<FoodLog> = db.foodItemDao().observeFoodItems().map { entities ->
        val items = entities.map { it.toModel() }
        FoodLog(
            breakfast = items.filter { it.category == MealCategory.Breakfast },
            lunch = items.filter { it.category == MealCategory.Lunch },
            dinner = items.filter { it.category == MealCategory.Dinner },
            snacks = items.filter { it.category == MealCategory.Snacks }
        )
    }

    val weeklySummary: Flow<WeeklySummaryData?> = db.aiSummaryDao().observeLatestSummary().map { entity ->
        entity?.let {
            WeeklySummaryData(
                summaryText = it.summaryText,
                highestPillar = it.highestPillar,
                focusPillar = it.focusPillar,
                voiceScript = it.voiceScript,
                generatedDate = it.generatedDate
            )
        }
    }

    suspend fun ensureSeeded() {
        if (db.historicalRecordDao().observeAll().first().isEmpty()) {
            db.historicalRecordDao().upsertAll(SeedData.seedHistoricalRecords())
        }
        if (db.dailyLogDao().observeAllLogs().first().isEmpty()) {
            db.dailyLogDao().upsertLog(SeedData.seedTodayLog())
        }
        if (db.wellnessGoalDao().observeGoals().first().isEmpty()) {
            db.wellnessGoalDao().upsertAll(SeedData.seedGoals())
        }
        if (db.foodItemDao().observeFoodItems().first().isEmpty()) {
            db.foodItemDao().upsertAll(SeedData.seedFoodItems())
        }
        if (db.aiSummaryDao().observeLatestSummary().first() == null) {
            db.aiSummaryDao().upsertSummary(
                AiSummaryEntity(
                    id = "weekly_latest",
                    summaryText = "Over the past 7 days your Dynamic Wellness Index climbed steadily by +32 points. Consistent sleep and active minutes powered your Body pillar, while a few extra mindful social moments can elevate you even higher.",
                    highestPillar = "Body",
                    focusPillar = "Social",
                    voiceScript = "Great momentum this week. Your Body pillar led the way, and adding two short social check-ins will help lift your overall balance above 830.",
                    generatedDate = "Cached summary"
                )
            )
        }
    }

    suspend fun saveDailyLog(log: DailyLog): DwiScores {
        db.dailyLogDao().upsertLog(log.toEntity())
        val scores = DwiCalculator.calculate(log)
        db.historicalRecordDao().upsert(
            HistoricalRecordEntity(
                date = log.date,
                overall = scores.overall,
                mind = scores.scoreFor(WellnessPillar.Mind),
                body = scores.scoreFor(WellnessPillar.Body),
                emotion = scores.scoreFor(WellnessPillar.Emotion),
                environment = scores.scoreFor(WellnessPillar.Environment),
                social = scores.scoreFor(WellnessPillar.Social)
            )
        )
        if (cloud?.currentUserId() != null) {
            cloud.upsertDailyLog(log)
        }
        return scores
    }

    suspend fun addGoal(goal: WellnessGoal) {
        db.wellnessGoalDao().upsertGoal(goal.toEntity())
        if (cloud?.currentUserId() != null) {
            cloud.upsertGoal(goal)
        }
    }

    suspend fun updateGoalProgress(goal: WellnessGoal, delta: Int) {
        val next = (goal.progress + delta).coerceIn(0, goal.target)
        val completedToday = next >= goal.target && goal.progress < goal.target
        val today = SeedData.todayDate()
        val nextStreak = if (completedToday && goal.streakLastAchieved != today) goal.streak + 1 else goal.streak
        val updated = goal.copy(
            progress = next,
            lastUpdated = today,
            streak = nextStreak,
            streakLastAchieved = if (completedToday) today else goal.streakLastAchieved
        )
        db.wellnessGoalDao().upsertGoal(updated.toEntity())
        if (cloud?.currentUserId() != null) {
            cloud.upsertGoal(updated)
        }
    }

    suspend fun deleteGoal(id: String) {
        db.wellnessGoalDao().deleteById(id)
        if (cloud?.currentUserId() != null) {
            cloud.deleteGoal(id)
        }
    }

    suspend fun addFoodItem(item: FoodItem) {
        val finalItem = if (item.id.isBlank()) item.copy(id = UUID.randomUUID().toString()) else item
        db.foodItemDao().upsertFood(finalItem.toEntity())
        if (cloud?.currentUserId() != null) {
            cloud.upsertFoodLog(finalItem)
        }
    }

    suspend fun deleteFoodItem(id: String) {
        db.foodItemDao().deleteById(id)
        if (cloud?.currentUserId() != null) {
            cloud.deleteFoodLog(id)
        }
    }

    suspend fun syncAllToCloud(): Result<Int> {
        val c = cloud ?: return Result.failure(IllegalStateException("Cloud sync not configured."))
        val p = prefs.preferencesFlow.first()
        val logs = dailyLogs.first()
        val g = goals.first()
        val f = foodLog.first().allItems
        return c.pushAllLocalSnapshot(p.userProfile, p.corporatePlan, logs, g, f)
    }

    suspend fun restoreFromCloud(userId: String): Result<Int> {
        val c = cloud ?: return Result.failure(IllegalStateException("Cloud sync not configured."))
        var restoredCount = 0

        val remoteProfile = c.fetchProfile(userId)
        if (remoteProfile != null) {
            val currentLocal = prefs.preferencesFlow.first()
            prefs.updateProfile(
                remoteProfile.first.copy(photoUri = currentLocal.userProfile.photoUri)
            )
            prefs.setCorporatePlan(remoteProfile.second)
            restoredCount++
        }

        val remoteLogs = c.fetchDailyLogsOnce(userId).getOrElse { return Result.failure(it) }
        if (remoteLogs.isNotEmpty()) {
            applyRemoteDailyLogs(remoteLogs)
            restoredCount += remoteLogs.size
        }

        val remoteGoals = c.fetchGoalsOnce(userId).getOrElse { return Result.failure(it) }
        if (remoteGoals.isNotEmpty()) {
            applyRemoteGoals(remoteGoals)
            restoredCount += remoteGoals.size
        }

        val remoteFoods = c.fetchFoodLogsOnce(userId).getOrElse { return Result.failure(it) }
        if (remoteFoods.isNotEmpty()) {
            applyRemoteFoodLogs(remoteFoods)
            restoredCount += remoteFoods.size
        }

        return Result.success(restoredCount)
    }

    suspend fun applyRemoteDailyLogs(logs: List<DailyLog>) {
        logs.forEach { log ->
            db.dailyLogDao().upsertLog(log.toEntity())
            val scores = DwiCalculator.calculate(log)
            db.historicalRecordDao().upsert(
                HistoricalRecordEntity(
                    date = log.date,
                    overall = scores.overall,
                    mind = scores.scoreFor(WellnessPillar.Mind),
                    body = scores.scoreFor(WellnessPillar.Body),
                    emotion = scores.scoreFor(WellnessPillar.Emotion),
                    environment = scores.scoreFor(WellnessPillar.Environment),
                    social = scores.scoreFor(WellnessPillar.Social)
                )
            )
        }
    }

    suspend fun applyRemoteGoals(remoteGoals: List<WellnessGoal>) {
        if (remoteGoals.isNotEmpty()) {
            db.wellnessGoalDao().upsertAll(remoteGoals.map { it.toEntity() })
        }
    }

    suspend fun applyRemoteFoodLogs(remoteFoods: List<FoodItem>) {
        if (remoteFoods.isNotEmpty()) {
            db.foodItemDao().upsertAll(remoteFoods.map { it.toEntity() })
        }
    }

    fun observeCloudDailyLogs(userId: String): Flow<List<DailyLog>>? = cloud?.observeDailyLogs(userId)
    fun observeCloudGoals(userId: String): Flow<List<WellnessGoal>>? = cloud?.observeGoals(userId)
    fun observeCloudFoodLogs(userId: String): Flow<List<FoodItem>>? = cloud?.observeFoodLogs(userId)

    suspend fun saveWeeklySummary(summary: WeeklySummaryData) {
        db.aiSummaryDao().upsertSummary(
            AiSummaryEntity(
                id = "weekly_latest",
                summaryText = summary.summaryText,
                highestPillar = summary.highestPillar,
                focusPillar = summary.focusPillar,
                voiceScript = summary.voiceScript,
                generatedDate = summary.generatedDate
            )
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)
    suspend fun setUserRole(role: UserRole) = prefs.setUserRole(role)
    suspend fun setOnboardingCompleted(done: Boolean) = prefs.setOnboardingCompleted(done)
    suspend fun updateProfile(profile: UserProfileData) {
        prefs.updateProfile(profile)
        if (cloud?.currentUserId() != null) {
            val plan = prefs.preferencesFlow.first().corporatePlan
            cloud.upsertProfile(profile, plan)
        }
    }
    suspend fun setCorporatePlan(plan: CorporatePlan) {
        prefs.setCorporatePlan(plan)
        if (cloud?.currentUserId() != null) {
            val profile = prefs.preferencesFlow.first().userProfile
            cloud.upsertProfile(profile, plan)
        }
    }
    suspend fun updateNotificationSettings(settings: NotificationSettings) = prefs.updateNotificationSettings(settings)
    suspend fun setFocusMode(enabled: Boolean) = prefs.setFocusMode(enabled)
    suspend fun incrementWater() = prefs.incrementWater()
    suspend fun dismissNotificationBanner() = prefs.dismissNotificationBanner()
    suspend fun logout() = prefs.logout()
}

private fun DailyLogEntity.toModel() = DailyLog(
    date = date,
    sleepHours = sleepHours,
    sleepQuality = sleepQuality,
    mood = runCatching { MoodType.valueOf(mood) }.getOrDefault(MoodType.Neutral),
    stressLevel = stressLevel,
    energyLevel = energyLevel,
    nutritionQuality = nutritionQuality,
    physicalActivityMinutes = physicalActivityMinutes,
    socialInteractions = socialInteractions,
    mindfulMinutes = mindfulMinutes,
    environmentSatisfaction = environmentSatisfaction,
    notes = notes,
    restingHeartRate = restingHeartRate,
    heartRateVariability = heartRateVariability,
    bloodOxygen = bloodOxygen,
    steps = steps,
    activeCalories = activeCalories
)

private fun DailyLog.toEntity() = DailyLogEntity(
    date = date,
    sleepHours = sleepHours,
    sleepQuality = sleepQuality,
    mood = mood.name,
    stressLevel = stressLevel,
    energyLevel = energyLevel,
    nutritionQuality = nutritionQuality,
    physicalActivityMinutes = physicalActivityMinutes,
    socialInteractions = socialInteractions,
    mindfulMinutes = mindfulMinutes,
    environmentSatisfaction = environmentSatisfaction,
    notes = notes,
    restingHeartRate = restingHeartRate,
    heartRateVariability = heartRateVariability,
    bloodOxygen = bloodOxygen,
    steps = steps,
    activeCalories = activeCalories
)

private fun HistoricalRecordEntity.toModel() = HistoricalRecord(
    date = date,
    scores = DwiScores(
        overall = overall,
        pillars = listOf(
            PillarData(WellnessPillar.Mind, mind),
            PillarData(WellnessPillar.Body, body),
            PillarData(WellnessPillar.Emotion, emotion),
            PillarData(WellnessPillar.Environment, environment),
            PillarData(WellnessPillar.Social, social)
        )
    )
)

private fun WellnessGoalEntity.toModel() = WellnessGoal(
    id = id,
    description = description,
    pillar = runCatching { WellnessPillar.valueOf(pillar) }.getOrDefault(WellnessPillar.Mind),
    target = target,
    unit = unit,
    frequency = runCatching { GoalFrequency.valueOf(frequency) }.getOrDefault(GoalFrequency.Daily),
    progress = progress,
    lastUpdated = lastUpdated,
    streak = streak,
    streakLastAchieved = streakLastAchieved
)

private fun WellnessGoal.toEntity() = WellnessGoalEntity(
    id = id,
    description = description,
    pillar = pillar.name,
    target = target,
    unit = unit,
    frequency = frequency.name,
    progress = progress,
    lastUpdated = lastUpdated,
    streak = streak,
    streakLastAchieved = streakLastAchieved
)

private fun FoodItemEntity.toModel() = FoodItem(
    id = id,
    category = runCatching { MealCategory.valueOf(category) }.getOrDefault(MealCategory.Lunch),
    name = name,
    calories = calories,
    protein = protein,
    carbs = carbs,
    fat = fat
)

private fun FoodItem.toEntity() = FoodItemEntity(
    id = id,
    category = category.name,
    name = name,
    calories = calories,
    protein = protein,
    carbs = carbs,
    fat = fat
)
