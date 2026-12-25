package com.example.data.local

import com.example.R
import com.example.model.BenefitProvider
import com.example.model.BiometricTrendPoint
import com.example.model.CompanySummary
import com.example.model.DepartmentWellness
import com.example.model.GoalFrequency
import com.example.model.Incentive
import com.example.model.Insight
import com.example.model.LeaderboardUser
import com.example.model.MealCategory
import com.example.model.MindfulnessResource
import com.example.model.MindfulnessType
import com.example.model.MoodType
import com.example.model.PillarData
import com.example.model.PredictiveInsight
import com.example.model.ProfessionalReview
import com.example.model.Recommendation
import com.example.model.RiskData
import com.example.model.SurveyQuestion
import com.example.model.SurveyQuestionType
import com.example.model.TelehealthProfessional
import com.example.model.WearableData
import com.example.model.WellnessCampaign
import com.example.model.WellnessPillar
import com.example.model.WorkoutEntry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object SeedData {
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayDate(): String = dateFmt.format(Calendar.getInstance().time)

    fun seedHistoricalRecords(): List<HistoricalRecordEntity> {
        val cal = Calendar.getInstance()
        val sampleScores = listOf(
            listOf(132, 148, 126, 138, 124),
            listOf(136, 152, 130, 140, 128),
            listOf(128, 140, 122, 136, 120),
            listOf(140, 155, 136, 144, 134),
            listOf(145, 160, 142, 148, 138),
            listOf(138, 154, 132, 146, 132),
            listOf(148, 162, 144, 150, 140),
            listOf(152, 164, 148, 152, 142),
            listOf(149, 158, 145, 154, 146),
            listOf(154, 168, 150, 156, 144),
            listOf(158, 172, 152, 160, 148),
            listOf(155, 166, 149, 158, 152),
            listOf(162, 174, 156, 164, 150),
            listOf(164, 176, 158, 166, 152)
        )
        return sampleScores.mapIndexed { index, vals ->
            cal.time = Calendar.getInstance().time
            cal.add(Calendar.DAY_OF_YEAR, -(sampleScores.size - 1 - index))
            val d = dateFmt.format(cal.time)
            val total = vals.sum()
            HistoricalRecordEntity(
                date = d,
                overall = total,
                mind = vals[0],
                body = vals[1],
                emotion = vals[2],
                environment = vals[3],
                social = vals[4]
            )
        }
    }

    fun seedTodayLog(): DailyLogEntity = DailyLogEntity(
        date = todayDate(),
        sleepHours = 7.6f,
        sleepQuality = 4,
        mood = MoodType.Happy.name,
        stressLevel = 2,
        energyLevel = 4,
        nutritionQuality = 4,
        physicalActivityMinutes = 48,
        socialInteractions = 5,
        mindfulMinutes = 18,
        environmentSatisfaction = 4,
        notes = "Energized after morning sunlight walk and deep focus block.",
        restingHeartRate = 61,
        heartRateVariability = 64,
        bloodOxygen = 98,
        steps = 8420,
        activeCalories = 392
    )

    fun seedGoals(): List<WellnessGoalEntity> {
        val today = todayDate()
        return listOf(
            WellnessGoalEntity(
                id = "g1",
                description = "Mindful breathing & reset",
                pillar = WellnessPillar.Mind.name,
                target = 20,
                unit = "min",
                frequency = GoalFrequency.Daily.name,
                progress = 15,
                lastUpdated = today,
                streak = 6,
                streakLastAchieved = today
            ),
            WellnessGoalEntity(
                id = "g2",
                description = "Active movement or brisk walk",
                pillar = WellnessPillar.Body.name,
                target = 45,
                unit = "min",
                frequency = GoalFrequency.Daily.name,
                progress = 45,
                lastUpdated = today,
                streak = 9,
                streakLastAchieved = today
            ),
            WellnessGoalEntity(
                id = "g3",
                description = "Evening gratitude reflection",
                pillar = WellnessPillar.Emotion.name,
                target = 1,
                unit = "entry",
                frequency = GoalFrequency.Daily.name,
                progress = 0,
                lastUpdated = today,
                streak = 4,
                streakLastAchieved = today
            ),
            WellnessGoalEntity(
                id = "g4",
                description = "Outdoor daylight break",
                pillar = WellnessPillar.Environment.name,
                target = 20,
                unit = "min",
                frequency = GoalFrequency.Daily.name,
                progress = 20,
                lastUpdated = today,
                streak = 5,
                streakLastAchieved = today
            ),
            WellnessGoalEntity(
                id = "g5",
                description = "Meaningful check-ins with friends",
                pillar = WellnessPillar.Social.name,
                target = 4,
                unit = "chats",
                frequency = GoalFrequency.Weekly.name,
                progress = 3,
                lastUpdated = today,
                streak = 3,
                streakLastAchieved = today
            )
        )
    }

    fun seedFoodItems(): List<FoodItemEntity> = listOf(
        FoodItemEntity("f1", MealCategory.Breakfast.name, "Greek Yogurt Berry Bowl", 340, 24, 38, 9),
        FoodItemEntity("f2", MealCategory.Lunch.name, "Grilled Salmon Quinoa Salad", 540, 42, 40, 22),
        FoodItemEntity("f3", MealCategory.Dinner.name, "Herb Chicken & Roasted Greens", 490, 44, 32, 18),
        FoodItemEntity("f4", MealCategory.Snacks.name, "Almonds & Green Apple", 230, 6, 24, 14)
    )

    fun seedWearableData(): WearableData = WearableData(
        steps = 8420,
        targetSteps = 10000,
        activeCalories = 392,
        targetCalories = 500,
        sleepDurationHours = 7.6f,
        deepSleepHours = 1.8f,
        workouts = listOf(
            WorkoutEntry("Morning Zone 2 Run", 32, 285),
            WorkoutEntry("Evening Mobility Flow", 16, 72)
        )
    )

    fun seedInsights(): List<Insight> = listOf(
        Insight(
            id = "i1",
            date = todayDate(),
            title = "Recovery Momentum Building",
            content = "Your 7.6h sleep and HRV of 64 ms indicate strong autonomic recovery today.",
            pillar = WellnessPillar.Body
        ),
        Insight(
            id = "i2",
            date = todayDate(),
            title = "Social Pillar Opportunity",
            content = "Boosting one meaningful connection today can nudge your DWI comfortably past 825.",
            pillar = WellnessPillar.Social
        ),
        Insight(
            id = "i3",
            date = todayDate(),
            title = "Low Afternoon Cortisol",
            content = "18 mindful minutes correlate with your lowest stress rating of the week (2/5).",
            pillar = WellnessPillar.Mind
        )
    )

    fun seedRecommendations(): List<Recommendation> = listOf(
        Recommendation(
            id = "r1",
            title = "10-Minute Friend Walk",
            description = "Combine light steps with a voice call to lift both Social and Body scores.",
            pillar = WellnessPillar.Social
        ),
        Recommendation(
            id = "r2",
            title = "Evening Wind-Down Lighting",
            description = "Dim overhead lights 60 minutes before bed to sustain deep sleep cycles.",
            pillar = WellnessPillar.Environment
        )
    )

    val mindfulnessResources: List<MindfulnessResource> = listOf(
        MindfulnessResource(
            id = "m1",
            type = MindfulnessType.Meditation,
            title = "5-Min Stress Relief",
            durationMinutes = 5,
            description = "Ground your nervous system with slow diaphragmatic exhales.",
            content = "Settle comfortably and soften your gaze. Inhale gently through your nose for 4 seconds, noticing your ribs expand laterally. Pause softly for 1 second, then exhale slowly for 6 seconds releasing tension from your jaw and shoulders. Repeat for ten cycles, letting thoughts pass like clouds across a twilight sky.",
            pillar = WellnessPillar.Emotion
        ),
        MindfulnessResource(
            id = "m2",
            type = MindfulnessType.Meditation,
            title = "Morning Focus Reset",
            durationMinutes = 8,
            description = "Clarify your top intention before opening notifications.",
            content = "Place one hand over your sternum. Notice the natural cadence of your breath. Bring to mind the single most meaningful outcome for today. Visualize completing it with calm composure rather than urgency. Take three anchoring breaths and open your eyes ready to begin.",
            pillar = WellnessPillar.Mind
        ),
        MindfulnessResource(
            id = "m3",
            type = MindfulnessType.CbtLesson,
            title = "Challenging Negative Thoughts",
            durationMinutes = 6,
            description = "Reframe automatic all-or-nothing loops into balanced evidence.",
            content = "Step 1 — Catch the Thought: Write down the stressful prediction word for word.\n\nStep 2 — Check the Evidence: What objective facts support it, and what facts contradict it?\n\nStep 3 — Balanced Alternative: Craft a realistic statement a trusted coach would offer. Over time, this neuroplastic loop lowers baseline stress spikes.",
            pillar = WellnessPillar.Mind
        ),
        MindfulnessResource(
            id = "m4",
            type = MindfulnessType.CbtLesson,
            title = "Understanding Anxiety Signals",
            durationMinutes = 7,
            description = "Interpret physiological arousal as readiness rather than threat.",
            content = "Elevated heart rate and shallow breathing are your body mobilizing energy to protect what matters to you. Name the sensation neutrally ('I notice warmth in my chest'), slow your exhale longer than your inhale, and anchor to three physical objects in your environment to reactivate prefrontal clarity.",
            pillar = WellnessPillar.Emotion
        )
    )

    val telehealthProfessionals: List<TelehealthProfessional> = listOf(
        TelehealthProfessional(
            id = "t1",
            name = "Dr. Maya Lin",
            specialty = "Therapist",
            isAvailable = true,
            avatarRes = R.drawable.img_therapist_avatar,
            bio = "Licensed clinical psychologist specializing in high-performance burnout recovery, CBT, and mindfulness-based stress reduction for professionals.",
            credentials = "PhD, LCSW • 12 yrs exp",
            specialties = listOf("Burnout Recovery", "CBT", "Anxiety", "Sleep Hygiene"),
            ratePerHour = 145,
            email = "maya.lin@vowcare.example",
            phone = "+1 (415) 555-0148",
            reviews = listOf(
                ProfessionalReview(5.0f, "Dr. Lin helped me cut my work anxiety in half within 6 weeks.", "Jordan K."),
                ProfessionalReview(4.9f, "Practical, empathetic, and always grounded in science.", "Priya S.")
            ),
            rating = 4.9f
        ),
        TelehealthProfessional(
            id = "t2",
            name = "David Okafor",
            specialty = "Nutritionist",
            isAvailable = true,
            avatarRes = R.drawable.img_nutritionist_avatar,
            bio = "Registered dietitian focused on metabolic health, sustainable anti-inflammatory meal planning, and energy optimization around demanding schedules.",
            credentials = "RD, CSSD • 9 yrs exp",
            specialties = listOf("Metabolic Health", "Meal Prep", "Sports Nutrition", "Gut Health"),
            ratePerHour = 120,
            email = "david.okafor@vowcare.example",
            phone = "+1 (415) 555-0192",
            reviews = listOf(
                ProfessionalReview(5.0f, "No crash diets—just realistic habits that doubled my afternoon focus.", "Marcus T."),
                ProfessionalReview(4.8f, "Incredible meal templates tailored to my workouts.", "Hannah W.")
            ),
            rating = 4.9f
        ),
        TelehealthProfessional(
            id = "t3",
            name = "Elena Morales",
            specialty = "Wellness Coach",
            isAvailable = false,
            avatarRes = R.drawable.img_coach_avatar,
            bio = "ICF-certified holistic wellness coach partnering with founders and teams on sustainable routines, boundaries, and circadian alignment.",
            credentials = "PCC, NBC-HWC • 8 yrs exp",
            specialties = listOf("Habit Architecture", "Work-Life Flow", "Energy Audits", "Leadership"),
            ratePerHour = 110,
            email = "elena.morales@vowcare.example",
            phone = "+1 (415) 555-0174",
            reviews = listOf(
                ProfessionalReview(5.0f, "Elena's weekly accountability check-ins transformed my mornings.", "Sofia R."),
                ProfessionalReview(4.9f, "Thoughtful, warm, and deeply strategic.", "Daniel P.")
            ),
            rating = 4.8f
        )
    )

    // Corporate Seed Data
    val companySummary = CompanySummary(
        companyName = "Aether Labs Inc.",
        overallDwi = 768,
        participationRate = 86,
        employeeCount = 342,
        deltaMonth = 24,
        pillars = listOf(
            PillarData(WellnessPillar.Mind, 148),
            PillarData(WellnessPillar.Body, 162),
            PillarData(WellnessPillar.Emotion, 144),
            PillarData(WellnessPillar.Environment, 160),
            PillarData(WellnessPillar.Social, 154)
        )
    )

    val predictiveInsights = listOf(
        PredictiveInsight(
            "p1",
            "Engineering sprint teams show an 18% stress uptick; adding a Thursday no-meeting block is projected to lift Mind DWI by +14 pts.",
            confidence = 91,
            impact = "High"
        ),
        PredictiveInsight(
            "p2",
            "Employees averaging 7+ hours sleep report 31% fewer unplanned PTO days this quarter.",
            confidence = 87,
            impact = "High"
        ),
        PredictiveInsight(
            "p3",
            "Hybrid teams with bi-weekly walking syncs score +22 pts higher on Social pillar cohesion.",
            confidence = 84,
            impact = "Medium"
        )
    )

    val riskData = RiskData(lowRiskPercent = 64, mediumRiskPercent = 27, highRiskPercent = 9)

    val departments = listOf(
        DepartmentWellness("Engineering", 128, 742, 142, 158, 136, 160, 146, "Moderate"),
        DepartmentWellness("Product & Design", 54, 796, 158, 164, 156, 162, 156, "Low"),
        DepartmentWellness("Sales & Growth", 68, 728, 138, 152, 134, 150, 154, "Elevated"),
        DepartmentWellness("Operations", 48, 784, 154, 166, 150, 160, 154, "Low"),
        DepartmentWellness("People & Legal", 44, 812, 164, 162, 162, 164, 160, "Low")
    )

    val leaderboard = listOf(
        LeaderboardUser(1, "Maya Patel", "Product & Design", 884, 21),
        LeaderboardUser(2, "Liam Chen", "Engineering", 862, 18),
        LeaderboardUser(3, "Sofia Alvarez", "People & Legal", 851, 16),
        LeaderboardUser(4, "Noah Williams", "Operations", 836, 14),
        LeaderboardUser(5, "Chloe Park", "Sales & Growth", 821, 11)
    )

    val biometricTrends = listOf(
        BiometricTrendPoint("Wk 1", 6.5f, 3.6f, 712),
        BiometricTrendPoint("Wk 2", 6.7f, 3.4f, 724),
        BiometricTrendPoint("Wk 3", 6.8f, 3.2f, 738),
        BiometricTrendPoint("Wk 4", 7.0f, 3.0f, 749),
        BiometricTrendPoint("Wk 5", 7.1f, 2.9f, 756),
        BiometricTrendPoint("Wk 6", 7.3f, 2.7f, 768)
    )

    val campaigns = listOf(
        WellnessCampaign("Global Step Challenge", "10K steps daily team relay", 0.74f, 286, 9),
        WellnessCampaign("Mindfulness Month", "10 mindful mins before standup", 0.62f, 214, 14),
        WellnessCampaign("Hydration & Sleep Reset", "7+ hrs sleep consistency sprint", 0.81f, 248, 5)
    )

    val benefitProviders = listOf(
        BenefitProvider("BlueShield Holistic Health", "Health Plan", 94, "Connected"),
        BenefitProvider("MindBridge EAP", "Mental Health", 72, "Connected"),
        BenefitProvider("VOW Care Telehealth", "Virtual Care", 68, "Active"),
        BenefitProvider("FitPass Global", "Movement Subsidy", 81, "Connected")
    )

    val incentives = listOf(
        Incentive("4-Week Optimal DWI Badge", 500, 142, "Wellness Bonus"),
        Incentive("Team Walking Streak", 300, 218, "Charity Match"),
        Incentive("Mindful Morning Club", 250, 165, "PTO Credit")
    )

    val initialSurveyQuestions = listOf(
        SurveyQuestion("s1", "How sustainable does your current weekly workload feel?", SurveyQuestionType.SCALE),
        SurveyQuestion(
            "s2",
            "Which pillar needs the most organizational support next month?",
            SurveyQuestionType.MULTIPLE_CHOICE,
            listOf("Mind", "Body", "Emotion", "Environment", "Social")
        ),
        SurveyQuestion("s3", "Share one small change that would improve your daily energy.", SurveyQuestionType.OPEN_TEXT)
    )
}
