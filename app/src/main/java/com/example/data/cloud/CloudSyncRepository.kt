package com.example.data.cloud

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.model.CorporatePlan
import com.example.model.DailyLog
import com.example.model.FoodItem
import com.example.model.GoalFrequency
import com.example.model.MealCategory
import com.example.model.MoodType
import com.example.model.UserProfileData
import com.example.model.WellnessGoal
import com.example.model.WellnessPillar
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class UserProfileCloudDto(
    val userId: String = "",
    val displayName: String = "",
    val age: Int = 32,
    val corporatePlan: String = CorporatePlan.STARTER.name,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyLogCloudDto(
    val userId: String = "",
    val date: String = "",
    val sleepHours: Double = 7.0,
    val sleepQuality: Int = 3,
    val mood: String = MoodType.Neutral.name,
    val stressLevel: Int = 3,
    val energyLevel: Int = 3,
    val nutritionQuality: Int = 3,
    val physicalActivityMinutes: Int = 30,
    val socialInteractions: Int = 3,
    val mindfulMinutes: Int = 10,
    val environmentSatisfaction: Int = 3,
    val notes: String = "",
    val restingHeartRate: Int? = null,
    val heartRateVariability: Int? = null,
    val bloodOxygen: Int? = null,
    val steps: Int? = null,
    val activeCalories: Int? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GoalCloudDto(
    val userId: String = "",
    val description: String = "",
    val pillar: String = WellnessPillar.Mind.name,
    val target: Int = 10,
    val unit: String = "min",
    val frequency: String = GoalFrequency.Daily.name,
    val progress: Int = 0,
    val lastUpdated: String = "",
    val streak: Int = 0,
    val streakLastAchieved: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FoodLogCloudDto(
    val userId: String = "",
    val category: String = MealCategory.Lunch.name,
    val name: String = "",
    val calories: Int = 0,
    val protein: Int = 0,
    val carbs: Int = 0,
    val fat: Int = 0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

class CloudSyncRepository(context: Context) {
    private val databaseId = context.getString(R.string.firestore_database_id)
    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(databaseId)
    }

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("Sign in with Google to sync data with the cloud.")

    fun currentUserId(): String? = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128).ifBlank { "doc" }

    // Observe cloud goals for signed-in user
    fun observeGoals(userId: String): Flow<List<WellnessGoal>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "users/$userId/goals"
        return db.collection("users").document(userId).collection("goals")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val dto = doc.toObject(GoalCloudDto::class.java) ?: return@mapNotNull null
                    WellnessGoal(
                        id = doc.id,
                        description = dto.description,
                        pillar = runCatching { WellnessPillar.valueOf(dto.pillar) }.getOrDefault(WellnessPillar.Mind),
                        target = dto.target.coerceAtLeast(1),
                        unit = dto.unit,
                        frequency = runCatching { GoalFrequency.valueOf(dto.frequency) }.getOrDefault(GoalFrequency.Daily),
                        progress = dto.progress.coerceAtLeast(0),
                        lastUpdated = dto.lastUpdated,
                        streak = dto.streak.coerceAtLeast(0),
                        streakLastAchieved = dto.streakLastAchieved
                    )
                }
            }
            .catch { cause ->
                val root = if (cause is CancellationException) cause.cause else cause
                if (cause is CancellationException && root == null) throw cause
                FirestoreErrorHandler.handleFirestoreError(
                    error = (root as? Exception) ?: Exception(cause.message),
                    operationType = OperationType.LIST,
                    path = path
                )
                emit(emptyList())
            }
    }

    // Observe cloud daily logs for signed-in user
    fun observeDailyLogs(userId: String): Flow<List<DailyLog>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "users/$userId/dailyLogs"
        return db.collection("users").document(userId).collection("dailyLogs")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val dto = doc.toObject(DailyLogCloudDto::class.java) ?: return@mapNotNull null
                    DailyLog(
                        date = dto.date.ifBlank { doc.id },
                        sleepHours = dto.sleepHours.toFloat(),
                        sleepQuality = dto.sleepQuality.coerceIn(1, 5),
                        mood = runCatching { MoodType.valueOf(dto.mood) }.getOrDefault(MoodType.Neutral),
                        stressLevel = dto.stressLevel.coerceIn(1, 5),
                        energyLevel = dto.energyLevel.coerceIn(1, 5),
                        nutritionQuality = dto.nutritionQuality.coerceIn(1, 5),
                        physicalActivityMinutes = dto.physicalActivityMinutes.coerceIn(0, 1440),
                        socialInteractions = dto.socialInteractions.coerceIn(0, 100),
                        mindfulMinutes = dto.mindfulMinutes.coerceIn(0, 1440),
                        environmentSatisfaction = dto.environmentSatisfaction.coerceIn(1, 5),
                        notes = dto.notes,
                        restingHeartRate = dto.restingHeartRate,
                        heartRateVariability = dto.heartRateVariability,
                        bloodOxygen = dto.bloodOxygen,
                        steps = dto.steps,
                        activeCalories = dto.activeCalories
                    )
                }.sortedByDescending { it.date }
            }
            .catch { cause ->
                val root = if (cause is CancellationException) cause.cause else cause
                if (cause is CancellationException && root == null) throw cause
                FirestoreErrorHandler.handleFirestoreError(
                    error = (root as? Exception) ?: Exception(cause.message),
                    operationType = OperationType.LIST,
                    path = path
                )
                emit(emptyList())
            }
    }

    // Observe cloud food logs for signed-in user
    fun observeFoodLogs(userId: String): Flow<List<FoodItem>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "users/$userId/foodLogs"
        return db.collection("users").document(userId).collection("foodLogs")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val dto = doc.toObject(FoodLogCloudDto::class.java) ?: return@mapNotNull null
                    FoodItem(
                        id = doc.id,
                        category = runCatching { MealCategory.valueOf(dto.category) }.getOrDefault(MealCategory.Lunch),
                        name = dto.name,
                        calories = dto.calories.coerceAtLeast(0),
                        protein = dto.protein.coerceAtLeast(0),
                        carbs = dto.carbs.coerceAtLeast(0),
                        fat = dto.fat.coerceAtLeast(0)
                    )
                }
            }
            .catch { cause ->
                val root = if (cause is CancellationException) cause.cause else cause
                if (cause is CancellationException && root == null) throw cause
                FirestoreErrorHandler.handleFirestoreError(
                    error = (root as? Exception) ?: Exception(cause.message),
                    operationType = OperationType.LIST,
                    path = path
                )
                emit(emptyList())
            }
    }

    suspend fun fetchProfile(userId: String): Pair<UserProfileData, CorporatePlan>? {
        if (userId.isBlank()) return null
        val path = "users/$userId/profile/main"
        return try {
            val snap = db.collection("users").document(userId)
                .collection("profile").document("main").get().await()
            if (!snap.exists()) return null
            val dto = snap.toObject(UserProfileCloudDto::class.java) ?: return null
            val profile = UserProfileData(
                name = dto.displayName.ifBlank { "VOW Member" },
                age = dto.age.coerceIn(13, 120)
            )
            val plan = runCatching { CorporatePlan.valueOf(dto.corporatePlan) }
                .getOrDefault(CorporatePlan.PROFESSIONAL)
            profile to plan
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.GET, path)
            null
        }
    }

    suspend fun fetchDailyLogsOnce(userId: String): Result<List<DailyLog>> {
        if (userId.isBlank()) return Result.success(emptyList())
        val path = "users/$userId/dailyLogs"
        return try {
            val snap = db.collection("users").document(userId).collection("dailyLogs").get().await()
            val logs = snap.documents.mapNotNull { doc ->
                val dto = doc.toObject(DailyLogCloudDto::class.java) ?: return@mapNotNull null
                DailyLog(
                    date = dto.date.ifBlank { doc.id },
                    sleepHours = dto.sleepHours.toFloat(),
                    sleepQuality = dto.sleepQuality.coerceIn(1, 5),
                    mood = runCatching { MoodType.valueOf(dto.mood) }.getOrDefault(MoodType.Neutral),
                    stressLevel = dto.stressLevel.coerceIn(1, 5),
                    energyLevel = dto.energyLevel.coerceIn(1, 5),
                    nutritionQuality = dto.nutritionQuality.coerceIn(1, 5),
                    physicalActivityMinutes = dto.physicalActivityMinutes.coerceIn(0, 1440),
                    socialInteractions = dto.socialInteractions.coerceIn(0, 100),
                    mindfulMinutes = dto.mindfulMinutes.coerceIn(0, 1440),
                    environmentSatisfaction = dto.environmentSatisfaction.coerceIn(1, 5),
                    notes = dto.notes,
                    restingHeartRate = dto.restingHeartRate,
                    heartRateVariability = dto.heartRateVariability,
                    bloodOxygen = dto.bloodOxygen,
                    steps = dto.steps,
                    activeCalories = dto.activeCalories
                )
            }.sortedByDescending { it.date }
            Result.success(logs)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun fetchGoalsOnce(userId: String): Result<List<WellnessGoal>> {
        if (userId.isBlank()) return Result.success(emptyList())
        val path = "users/$userId/goals"
        return try {
            val snap = db.collection("users").document(userId).collection("goals").get().await()
            val goals = snap.documents.mapNotNull { doc ->
                val dto = doc.toObject(GoalCloudDto::class.java) ?: return@mapNotNull null
                WellnessGoal(
                    id = doc.id,
                    description = dto.description,
                    pillar = runCatching { WellnessPillar.valueOf(dto.pillar) }.getOrDefault(WellnessPillar.Mind),
                    target = dto.target.coerceAtLeast(1),
                    unit = dto.unit,
                    frequency = runCatching { GoalFrequency.valueOf(dto.frequency) }.getOrDefault(GoalFrequency.Daily),
                    progress = dto.progress.coerceAtLeast(0),
                    lastUpdated = dto.lastUpdated,
                    streak = dto.streak.coerceAtLeast(0),
                    streakLastAchieved = dto.streakLastAchieved
                )
            }
            Result.success(goals)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun fetchFoodLogsOnce(userId: String): Result<List<FoodItem>> {
        if (userId.isBlank()) return Result.success(emptyList())
        val path = "users/$userId/foodLogs"
        return try {
            val snap = db.collection("users").document(userId).collection("foodLogs").get().await()
            val items = snap.documents.mapNotNull { doc ->
                val dto = doc.toObject(FoodLogCloudDto::class.java) ?: return@mapNotNull null
                FoodItem(
                    id = doc.id,
                    category = runCatching { MealCategory.valueOf(dto.category) }.getOrDefault(MealCategory.Lunch),
                    name = dto.name,
                    calories = dto.calories.coerceAtLeast(0),
                    protein = dto.protein.coerceAtLeast(0),
                    carbs = dto.carbs.coerceAtLeast(0),
                    fat = dto.fat.coerceAtLeast(0)
                )
            }
            Result.success(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = FirestoreErrorHandler.handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun upsertProfile(profile: UserProfileData, plan: CorporatePlan): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid/profile/main"
        return try {
            val ref = db.collection("users").document(uid).collection("profile").document("main")
            val existing = ref.get().await()
            val payload = hashMapOf<String, Any>(
                "userId" to uid,
                "displayName" to profile.name.trim().ifBlank { "VOW Member" }.take(80),
                "age" to profile.age.coerceIn(13, 120),
                "corporatePlan" to plan.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "displayName" to payload["displayName"]!!,
                        "age" to payload["age"]!!,
                        "corporatePlan" to payload["corporatePlan"]!!,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun upsertDailyLog(log: DailyLog): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(log.date)
        val path = "users/$uid/dailyLogs/$docId"
        return try {
            val ref = db.collection("users").document(uid).collection("dailyLogs").document(docId)
            val existing = ref.get().await()
            val data = mutableMapOf<String, Any>(
                "sleepHours" to log.sleepHours.toDouble().coerceIn(0.0, 24.0),
                "sleepQuality" to log.sleepQuality.coerceIn(1, 5),
                "mood" to log.mood.name,
                "stressLevel" to log.stressLevel.coerceIn(1, 5),
                "energyLevel" to log.energyLevel.coerceIn(1, 5),
                "nutritionQuality" to log.nutritionQuality.coerceIn(1, 5),
                "physicalActivityMinutes" to log.physicalActivityMinutes.coerceIn(0, 1440),
                "socialInteractions" to log.socialInteractions.coerceIn(0, 100),
                "mindfulMinutes" to log.mindfulMinutes.coerceIn(0, 1440),
                "environmentSatisfaction" to log.environmentSatisfaction.coerceIn(1, 5),
                "notes" to log.notes.take(1000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            log.restingHeartRate?.let { data["restingHeartRate"] = it.coerceIn(25, 240) }
            log.heartRateVariability?.let { data["heartRateVariability"] = it.coerceIn(1, 300) }
            log.bloodOxygen?.let { data["bloodOxygen"] = it.coerceIn(50, 100) }
            log.steps?.let { data["steps"] = it.coerceIn(0, 200000) }
            log.activeCalories?.let { data["activeCalories"] = it.coerceIn(0, 20000) }

            if (existing.exists()) {
                ref.update(data).await()
            } else {
                data["userId"] = uid
                data["date"] = log.date.take(10)
                data["createdAt"] = FieldValue.serverTimestamp()
                ref.set(data).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun upsertGoal(goal: WellnessGoal): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(goal.id)
        val path = "users/$uid/goals/$docId"
        return try {
            val ref = db.collection("users").document(uid).collection("goals").document(docId)
            val existing = ref.get().await()
            val data = mutableMapOf<String, Any>(
                "description" to goal.description.trim().ifBlank { "Wellness Goal" }.take(160),
                "pillar" to goal.pillar.name,
                "target" to goal.target.coerceIn(1, 10000),
                "unit" to goal.unit.ifBlank { "times" }.take(32),
                "frequency" to goal.frequency.name,
                "progress" to goal.progress.coerceIn(0, 10000),
                "lastUpdated" to goal.lastUpdated.ifBlank { "Today" }.take(32),
                "streak" to goal.streak.coerceIn(0, 10000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            goal.streakLastAchieved?.let { data["streakLastAchieved"] = it.take(32) }

            if (existing.exists()) {
                ref.update(data).await()
            } else {
                data["userId"] = uid
                data["createdAt"] = FieldValue.serverTimestamp()
                ref.set(data).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun deleteGoal(goalId: String): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(goalId)
        val path = "users/$uid/goals/$docId"
        return try {
            db.collection("users").document(uid).collection("goals").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun upsertFoodLog(item: FoodItem): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(item.id)
        val path = "users/$uid/foodLogs/$docId"
        return try {
            val ref = db.collection("users").document(uid).collection("foodLogs").document(docId)
            val existing = ref.get().await()
            val data = mutableMapOf<String, Any>(
                "category" to item.category.name,
                "name" to item.name.trim().ifBlank { "Meal" }.take(120),
                "calories" to item.calories.coerceIn(0, 10000),
                "protein" to item.protein.coerceIn(0, 1000),
                "carbs" to item.carbs.coerceIn(0, 1000),
                "fat" to item.fat.coerceIn(0, 1000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                ref.update(data).await()
            } else {
                data["userId"] = uid
                data["createdAt"] = FieldValue.serverTimestamp()
                ref.set(data, SetOptions.merge()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun deleteFoodLog(foodId: String): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(foodId)
        val path = "users/$uid/foodLogs/$docId"
        return try {
            db.collection("users").document(uid).collection("foodLogs").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(Exception(msg, e))
        }
    }

    suspend fun pushAllLocalSnapshot(
        profile: UserProfileData,
        plan: CorporatePlan,
        logs: List<DailyLog>,
        goals: List<WellnessGoal>,
        foods: List<FoodItem>
    ): Result<Int> {
        var count = 0
        upsertProfile(profile, plan).onSuccess { count++ }.onFailure { return Result.failure(it) }
        logs.take(14).forEach { log ->
            upsertDailyLog(log).onSuccess { count++ }.onFailure { return Result.failure(it) }
        }
        goals.forEach { goal ->
            upsertGoal(goal).onSuccess { count++ }.onFailure { return Result.failure(it) }
        }
        foods.take(30).forEach { food ->
            upsertFoodLog(food).onSuccess { count++ }.onFailure { return Result.failure(it) }
        }
        return Result.success(count)
    }

    suspend fun fetchLatestCloudTimestamp(): Long? {
        val uid = currentUserId() ?: return null
        return runCatching {
            val snap: DocumentSnapshot = db.collection("users").document(uid)
                .collection("profile").document("main").get().await()
            snap.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()?.time
        }.getOrNull()
    }
}
