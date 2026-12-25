package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.PillarBodyColor
import com.example.ui.theme.PillarEmotionColor
import com.example.ui.theme.PillarEnvironmentColor
import com.example.ui.theme.PillarMindColor
import com.example.ui.theme.PillarSocialColor

enum class ThemeMode {
    PERSONAL_LIGHT,
    PERSONAL_DARK,
    CORPORATE
}

enum class UserRole {
    NONE,
    PERSONAL,
    CORPORATE
}

enum class WellnessPillar(val displayName: String, val color: Color, val description: String) {
    Mind(
        "Mind",
        PillarMindColor,
        "Cognitive clarity, focus, mindfulness minutes, and mental resilience."
    ),
    Body(
        "Body",
        PillarBodyColor,
        "Sleep recovery, nutrition quality, physical activity, and vitals."
    ),
    Emotion(
        "Emotion",
        PillarEmotionColor,
        "Mood balance, stress regulation, emotional awareness, and energy."
    ),
    Environment(
        "Environment",
        PillarEnvironmentColor,
        "Workspace ergonomics, air/light quality, nature exposure, and calm."
    ),
    Social(
        "Social",
        PillarSocialColor,
        "Meaningful connections, belonging, team support, and community."
    )
}

enum class MoodType(val label: String, val emoji: String) {
    Happy("Happy", "😊"),
    Neutral("Neutral", "😐"),
    Sad("Sad", "😔")
}

enum class GoalFrequency(val label: String) {
    Daily("Daily"),
    Weekly("Weekly")
}

enum class MealCategory(val label: String) {
    Breakfast("Breakfast"),
    Lunch("Lunch"),
    Dinner("Dinner"),
    Snacks("Snacks")
}

data class DailyLog(
    val date: String,
    val sleepHours: Float,
    val sleepQuality: Int,
    val mood: MoodType,
    val stressLevel: Int,
    val energyLevel: Int,
    val nutritionQuality: Int,
    val physicalActivityMinutes: Int,
    val socialInteractions: Int,
    val mindfulMinutes: Int,
    val environmentSatisfaction: Int,
    val notes: String = "",
    val restingHeartRate: Int? = 62,
    val heartRateVariability: Int? = 58,
    val bloodOxygen: Int? = 98,
    val steps: Int? = 7840,
    val activeCalories: Int? = 365
)

data class WorkoutEntry(
    val type: String,
    val durationMinutes: Int,
    val calories: Int = 210
)

data class WearableData(
    val steps: Int,
    val targetSteps: Int = 10000,
    val activeCalories: Int,
    val targetCalories: Int = 500,
    val sleepDurationHours: Float,
    val deepSleepHours: Float,
    val workouts: List<WorkoutEntry> = emptyList(),
    val deviceName: String = "VOW Watch Ultra",
    val lastSynced: String = "Just now",
    val isConnected: Boolean = true
)

data class FoodItem(
    val id: String,
    val category: MealCategory,
    val name: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

data class FoodLog(
    val breakfast: List<FoodItem>,
    val lunch: List<FoodItem>,
    val dinner: List<FoodItem>,
    val snacks: List<FoodItem>
) {
    val allItems: List<FoodItem> get() = breakfast + lunch + dinner + snacks
    val totalCalories: Int get() = allItems.sumOf { it.calories }
    val totalProtein: Int get() = allItems.sumOf { it.protein }
    val totalCarbs: Int get() = allItems.sumOf { it.carbs }
    val totalFat: Int get() = allItems.sumOf { it.fat }
}

enum class MindfulnessType(val label: String) {
    Meditation("Meditation"),
    CbtLesson("CBT Lesson")
}

data class MindfulnessResource(
    val id: String,
    val type: MindfulnessType,
    val title: String,
    val durationMinutes: Int,
    val description: String,
    val content: String,
    val pillar: WellnessPillar = WellnessPillar.Mind
)

data class ProfessionalReview(
    val rating: Float,
    val comment: String,
    val author: String
)

data class TelehealthProfessional(
    val id: String,
    val name: String,
    val specialty: String,
    val isAvailable: Boolean,
    @DrawableRes val avatarRes: Int,
    val bio: String,
    val credentials: String,
    val specialties: List<String>,
    val ratePerHour: Int,
    val email: String,
    val phone: String,
    val reviews: List<ProfessionalReview>,
    val rating: Float = 4.9f
)

data class AssessmentData(
    val energyLevel: Int = 3,
    val stressLevel: Int = 3,
    val activityDays: Int = 3,
    val sleepQuality: Int = 3,
    val mainMotivation: String = "Reduce Stress"
)

data class BodyDetails(
    val sleepScore: Int,
    val nutritionScore: Int,
    val activityScore: Int
)

data class PillarData(
    val pillar: WellnessPillar,
    val score: Int,
    val fullMark: Int = 200,
    val details: BodyDetails? = null
)

data class DwiScores(
    val overall: Int,
    val pillars: List<PillarData>
) {
    fun scoreFor(pillar: WellnessPillar): Int =
        pillars.firstOrNull { it.pillar == pillar }?.score ?: 0

    val lowestPillar: WellnessPillar
        get() = pillars.minByOrNull { it.score }?.pillar ?: WellnessPillar.Mind

    val highestPillar: WellnessPillar
        get() = pillars.maxByOrNull { it.score }?.pillar ?: WellnessPillar.Body
}

data class Insight(
    val id: String,
    val date: String,
    val title: String,
    val content: String,
    val pillar: WellnessPillar
)

data class Recommendation(
    val id: String,
    val title: String,
    val description: String,
    val pillar: WellnessPillar
)

data class WeeklySummaryData(
    val summaryText: String,
    val highestPillar: String,
    val focusPillar: String,
    val voiceScript: String,
    val generatedDate: String = "Today"
)

data class UserProfileData(
    val name: String = "Alex Rivera",
    val age: Int = 32,
    val photoUri: String? = null
) {
    val firstName: String
        get() = name.trim().substringBefore(" ").ifBlank { "Friend" }
}

data class WellnessGoal(
    val id: String,
    val description: String,
    val pillar: WellnessPillar,
    val target: Int,
    val unit: String,
    val frequency: GoalFrequency,
    val progress: Int,
    val lastUpdated: String,
    val streak: Int = 0,
    val streakLastAchieved: String? = null
)

data class HistoricalRecord(
    val date: String,
    val scores: DwiScores
)

data class NotificationSettings(
    val dailyReminder: Boolean = true,
    val motivation: Boolean = true,
    val activity: Boolean = true
)

data class VeeChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val suggestedGoal: SuggestedGoalCard? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class SuggestedGoalCard(
    val description: String,
    val pillar: WellnessPillar,
    val target: Int,
    val unit: String,
    val frequency: GoalFrequency,
    val added: Boolean = false
)

// Corporate Models
enum class CorporatePlan(
    val label: String,
    val priceText: String,
    val userLimit: String,
    val tierRank: Int
) {
    STARTER("Starter", "$20 / user / mo", "Up to 50 users", 1),
    PROFESSIONAL("Professional", "$35 / user / mo", "Up to 500 users", 2),
    ENTERPRISE("Enterprise", "Custom Pricing", "Unlimited users", 3)
}

data class CompanySummary(
    val companyName: String,
    val overallDwi: Int,
    val participationRate: Int,
    val employeeCount: Int,
    val deltaMonth: Int,
    val pillars: List<PillarData>
)

data class PredictiveInsight(
    val id: String,
    val text: String,
    val confidence: Int,
    val impact: String = "High"
)

data class DepartmentWellness(
    val name: String,
    val employeeCount: Int,
    val overallDwi: Int,
    val mind: Int,
    val body: Int,
    val emotion: Int,
    val environment: Int,
    val social: Int,
    val burnoutRisk: String
)

data class LeaderboardUser(
    val rank: Int,
    val name: String,
    val department: String,
    val dwiScore: Int,
    val streakDays: Int
)

data class RiskData(
    val lowRiskPercent: Int,
    val mediumRiskPercent: Int,
    val highRiskPercent: Int
)

data class BiometricTrendPoint(
    val label: String,
    val avgSleepHours: Float,
    val avgStressLevel: Float,
    val avgDwi: Int
)

data class BenefitProvider(
    val name: String,
    val category: String,
    val enrollmentRate: Int,
    val status: String
)

data class Incentive(
    val title: String,
    val points: Int,
    val participants: Int,
    val category: String
)

data class WellnessCampaign(
    val title: String,
    val subtitle: String,
    val progress: Float,
    val participants: Int,
    val daysRemaining: Int
)

enum class SurveyQuestionType {
    SCALE,
    MULTIPLE_CHOICE,
    OPEN_TEXT
}

data class SurveyQuestion(
    val id: String,
    val prompt: String,
    val type: SurveyQuestionType,
    val options: List<String> = emptyList()
)

data class ReportConfig(
    val title: String,
    val reportType: String,
    val dateRange: String,
    val departments: List<String>,
    val includeAiSummary: Boolean
)
