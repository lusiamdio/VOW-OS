package com.example

import com.example.data.DwiCalculator
import com.example.model.DailyLog
import com.example.model.MoodType
import com.example.model.WellnessPillar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DwiCalculatorTest {

    @Test
    fun optimalDay_producesHighDwiAndBalancedPillars() {
        val log = DailyLog(
            date = "2026-12-25",
            sleepHours = 8.5f,
            sleepQuality = 5,
            mood = MoodType.Happy,
            stressLevel = 1,
            energyLevel = 5,
            nutritionQuality = 5,
            physicalActivityMinutes = 60,
            socialInteractions = 6,
            mindfulMinutes = 30,
            environmentSatisfaction = 5,
            heartRateVariability = 85
        )
        val result = DwiCalculator.calculate(log)
        assertEquals(5, result.pillars.size)
        assertTrue("Optimal day should exceed 900, got ${result.overall}", result.overall >= 900)
        assertTrue("Overall must stay <= 1000", result.overall <= 1000)

        val bodyDetails = result.pillars.first { it.pillar == WellnessPillar.Body }.details
        assertNotNull(bodyDetails)
        assertEquals(65, bodyDetails!!.nutritionScore)
        assertEquals(65, bodyDetails.activityScore)
    }

    @Test
    fun stressedLowSleepDay_producesLowerDwiWithinBounds() {
        val log = DailyLog(
            date = "2026-12-24",
            sleepHours = 3.0f,
            sleepQuality = 1,
            mood = MoodType.Sad,
            stressLevel = 5,
            energyLevel = 1,
            nutritionQuality = 1,
            physicalActivityMinutes = 0,
            socialInteractions = 0,
            mindfulMinutes = 0,
            environmentSatisfaction = 1,
            heartRateVariability = 20
        )
        val result = DwiCalculator.calculate(log)
        assertTrue("Low day should be <= 350, got ${result.overall}", result.overall <= 350)
        assertTrue("Overall must stay >= 0", result.overall >= 0)
        result.pillars.forEach { p ->
            assertTrue("${p.pillar} score out of range: ${p.score}", p.score in 25..200)
        }
    }

    @Test
    fun higherHrvBoostsEmotionScore() {
        val base = DailyLog(
            date = "2026-12-25",
            sleepHours = 7.0f,
            sleepQuality = 3,
            mood = MoodType.Neutral,
            stressLevel = 3,
            energyLevel = 3,
            nutritionQuality = 3,
            physicalActivityMinutes = 30,
            socialInteractions = 3,
            mindfulMinutes = 10,
            environmentSatisfaction = 3,
            heartRateVariability = 25
        )
        val lowHrv = DwiCalculator.calculate(base).scoreFor(WellnessPillar.Emotion)
        val highHrv = DwiCalculator.calculate(base.copy(heartRateVariability = 85)).scoreFor(WellnessPillar.Emotion)
        assertTrue("Expected high HRV ($highHrv) > low HRV ($lowHrv)", highHrv > lowHrv)
    }
}
