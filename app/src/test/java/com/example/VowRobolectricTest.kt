package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.DailyLogEntity
import com.example.data.local.FoodItemEntity
import com.example.data.local.VowDatabase
import com.example.data.local.WellnessGoalEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VowRobolectricTest {

    private lateinit var db: VowDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, VowDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun dailyLogDao_insertsAndReturnsOrderedLogs() = runBlocking {
        db.dailyLogDao().upsertLog(
            DailyLogEntity(
                date = "2026-12-24",
                sleepHours = 6.5f, sleepQuality = 3, mood = "Neutral",
                stressLevel = 3, energyLevel = 3, nutritionQuality = 3,
                physicalActivityMinutes = 25, socialInteractions = 2, mindfulMinutes = 10,
                environmentSatisfaction = 3, notes = "Older",
                restingHeartRate = 65, heartRateVariability = 50, bloodOxygen = 97,
                steps = 6200, activeCalories = 290
            )
        )
        db.dailyLogDao().upsertLog(
            DailyLogEntity(
                date = "2026-12-25",
                sleepHours = 8.0f, sleepQuality = 5, mood = "Happy",
                stressLevel = 2, energyLevel = 5, nutritionQuality = 4,
                physicalActivityMinutes = 45, socialInteractions = 5, mindfulMinutes = 20,
                environmentSatisfaction = 4, notes = "Latest",
                restingHeartRate = 58, heartRateVariability = 72, bloodOxygen = 99,
                steps = 10400, activeCalories = 480
            )
        )
        val logs = db.dailyLogDao().observeAllLogs().first()
        assertEquals(2, logs.size)
        assertEquals("2026-12-25", logs.first().date)
        assertEquals("Latest", logs.first().notes)
    }

    @Test
    fun wellnessGoalDao_supportsUpsertAndDelete() = runBlocking {
        val goal = WellnessGoalEntity(
            id = "g_test_1",
            description = "Evening walk",
            pillar = "Body",
            target = 30,
            unit = "min",
            frequency = "Daily",
            progress = 10,
            lastUpdated = "2026-12-25",
            streak = 2,
            streakLastAchieved = "2026-12-24"
        )
        db.wellnessGoalDao().upsertGoal(goal)
        assertEquals(1, db.wellnessGoalDao().observeGoals().first().size)

        db.wellnessGoalDao().deleteById("g_test_1")
        assertTrue(db.wellnessGoalDao().observeGoals().first().isEmpty())
    }

    @Test
    fun foodItemDao_storesAndDeletesItems() = runBlocking {
        val item = FoodItemEntity(
            id = "f_test_1",
            category = "Lunch",
            name = "Quinoa Salmon Bowl",
            calories = 540,
            protein = 38,
            carbs = 46,
            fat = 20
        )
        db.foodItemDao().upsertFood(item)
        val items = db.foodItemDao().observeFoodItems().first()
        assertEquals(1, items.size)
        assertEquals(540, items.first().calories)

        db.foodItemDao().deleteById("f_test_1")
        assertTrue(db.foodItemDao().observeFoodItems().first().isEmpty())
    }
}
