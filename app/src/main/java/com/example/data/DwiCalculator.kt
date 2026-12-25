package com.example.data

import com.example.model.BodyDetails
import com.example.model.DailyLog
import com.example.model.DwiScores
import com.example.model.MoodType
import com.example.model.PillarData
import com.example.model.WellnessPillar
import kotlin.math.roundToInt

object DwiCalculator {
    fun calculate(log: DailyLog): DwiScores {
        val stressInverse = (6 - log.stressLevel.coerceIn(1, 5)) / 5f
        val sleepQualityNorm = log.sleepQuality.coerceIn(1, 5) / 5f
        val sleepDurationNorm = ((log.sleepHours.coerceIn(3f, 9f) - 3f) / 6f)
        val nutritionNorm = log.nutritionQuality.coerceIn(1, 5) / 5f
        val activityNorm = (log.physicalActivityMinutes.coerceIn(0, 90) / 60f).coerceAtMost(1f)
        val mindfulNorm = (log.mindfulMinutes.coerceIn(0, 45) / 30f).coerceAtMost(1f)
        val energyNorm = log.energyLevel.coerceIn(1, 5) / 5f
        val envNorm = log.environmentSatisfaction.coerceIn(1, 5) / 5f
        val socialNorm = (log.socialInteractions.coerceIn(0, 10) / 6f).coerceAtMost(1f)
        val moodNorm = when (log.mood) {
            MoodType.Happy -> 1.0f
            MoodType.Neutral -> 0.68f
            MoodType.Sad -> 0.35f
        }

        val hrvBonus = log.heartRateVariability?.let { ((it.coerceIn(20, 90) - 20) / 70f) * 18f } ?: 10f
        val sleepScore = ((sleepDurationNorm * 0.55f + sleepQualityNorm * 0.45f) * 70f).roundToInt().coerceIn(10, 70)
        val nutritionScore = (nutritionNorm * 65f).roundToInt().coerceIn(10, 65)
        val activityScore = (activityNorm * 65f).roundToInt().coerceIn(10, 65)

        val mindScore = ((mindfulNorm * 0.42f + stressInverse * 0.33f + sleepQualityNorm * 0.25f) * 184f + 16f)
            .roundToInt().coerceIn(25, 200)
        val bodyScore = (sleepScore + nutritionScore + activityScore).coerceIn(30, 200)
        val emotionScore = ((moodNorm * 0.45f + stressInverse * 0.30f + energyNorm * 0.25f) * 180f + hrvBonus)
            .roundToInt().coerceIn(25, 200)
        val environmentScore = ((envNorm * 0.75f + sleepQualityNorm * 0.25f) * 182f + 18f)
            .roundToInt().coerceIn(30, 200)
        val socialScore = ((socialNorm * 0.68f + moodNorm * 0.32f) * 180f + 20f)
            .roundToInt().coerceIn(30, 200)

        val pillars = listOf(
            PillarData(WellnessPillar.Mind, mindScore),
            PillarData(
                WellnessPillar.Body,
                bodyScore,
                details = BodyDetails(sleepScore, nutritionScore, activityScore)
            ),
            PillarData(WellnessPillar.Emotion, emotionScore),
            PillarData(WellnessPillar.Environment, environmentScore),
            PillarData(WellnessPillar.Social, socialScore)
        )

        val overall = pillars.sumOf { it.score }.coerceIn(0, 1000)
        return DwiScores(overall = overall, pillars = pillars)
    }
}
