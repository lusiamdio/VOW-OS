package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey val date: String,
    val sleepHours: Float,
    val sleepQuality: Int,
    val mood: String,
    val stressLevel: Int,
    val energyLevel: Int,
    val nutritionQuality: Int,
    val physicalActivityMinutes: Int,
    val socialInteractions: Int,
    val mindfulMinutes: Int,
    val environmentSatisfaction: Int,
    val notes: String,
    val restingHeartRate: Int?,
    val heartRateVariability: Int?,
    val bloodOxygen: Int?,
    val steps: Int?,
    val activeCalories: Int?
)

@Entity(tableName = "historical_records")
data class HistoricalRecordEntity(
    @PrimaryKey val date: String,
    val overall: Int,
    val mind: Int,
    val body: Int,
    val emotion: Int,
    val environment: Int,
    val social: Int
)

@Entity(tableName = "wellness_goals")
data class WellnessGoalEntity(
    @PrimaryKey val id: String,
    val description: String,
    val pillar: String,
    val target: Int,
    val unit: String,
    val frequency: String,
    val progress: Int,
    val lastUpdated: String,
    val streak: Int,
    val streakLastAchieved: String?
)

@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey val id: String,
    val category: String,
    val name: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

@Entity(tableName = "ai_summaries")
data class AiSummaryEntity(
    @PrimaryKey val id: String,
    val summaryText: String,
    val highestPillar: String,
    val focusPillar: String,
    val voiceScript: String,
    val generatedDate: String
)

@Dao
interface DailyLogDao {
    @Query("SELECT * FROM daily_logs ORDER BY date DESC")
    fun observeAllLogs(): Flow<List<DailyLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: DailyLogEntity)
}

@Dao
interface HistoricalRecordDao {
    @Query("SELECT * FROM historical_records ORDER BY date ASC")
    fun observeAll(): Flow<List<HistoricalRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<HistoricalRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: HistoricalRecordEntity)
}

@Dao
interface WellnessGoalDao {
    @Query("SELECT * FROM wellness_goals")
    fun observeGoals(): Flow<List<WellnessGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGoal(goal: WellnessGoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(goals: List<WellnessGoalEntity>)

    @Query("DELETE FROM wellness_goals WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface FoodItemDao {
    @Query("SELECT * FROM food_items")
    fun observeFoodItems(): Flow<List<FoodItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFood(item: FoodItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<FoodItemEntity>)

    @Query("DELETE FROM food_items WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface AiSummaryDao {
    @Query("SELECT * FROM ai_summaries WHERE id = 'weekly_latest' LIMIT 1")
    fun observeLatestSummary(): Flow<AiSummaryEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSummary(summary: AiSummaryEntity)
}

@Database(
    entities = [
        DailyLogEntity::class,
        HistoricalRecordEntity::class,
        WellnessGoalEntity::class,
        FoodItemEntity::class,
        AiSummaryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VowDatabase : RoomDatabase() {
    abstract fun dailyLogDao(): DailyLogDao
    abstract fun historicalRecordDao(): HistoricalRecordDao
    abstract fun wellnessGoalDao(): WellnessGoalDao
    abstract fun foodItemDao(): FoodItemDao
    abstract fun aiSummaryDao(): AiSummaryDao

    companion object {
        @Volatile
        private var INSTANCE: VowDatabase? = null

        fun getInstance(context: Context): VowDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    VowDatabase::class.java,
                    "vow_os_database"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
