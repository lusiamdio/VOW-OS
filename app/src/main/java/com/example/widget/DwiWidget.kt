package com.example.widget

import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.VowOsApplication
import com.example.data.DwiCalculator
import com.example.data.local.SeedData
import com.example.data.local.VowDatabase
import com.example.model.DailyLog
import com.example.model.MoodType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private val MoodParamKey = ActionParameters.Key<String>("mood_name")

object DwiWidgetVisuals {
    fun scoreColor(score: Int): Color = when {
        score > 750 -> Color(0xFF3B82F6) // Calm Blue (Optimal)
        score > 400 -> Color(0xFFF59E0B) // Amber (Moderate)
        else -> Color(0xFFEF4444)        // Coral Red (Needs Attention)
    }

    fun scoreLabel(score: Int): String = when {
        score > 750 -> "Optimal"
        score > 400 -> "Moderate"
        else -> "Focus"
    }
}

data class WidgetSnapshot(
    val overallScore: Int,
    val bestStreak: Int,
    val currentMood: MoodType
)

class DwiWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            loadSnapshot(context)
        }
        provideContent {
            WidgetContent(snapshot)
        }
    }

    private suspend fun loadSnapshot(context: Context): WidgetSnapshot {
        val db = VowDatabase.getInstance(context)
        val latestEntity = runCatching { db.dailyLogDao().observeAllLogs().first().firstOrNull() }.getOrNull()
        val goals = runCatching { db.wellnessGoalDao().observeGoals().first() }.getOrDefault(emptyList())

        val log = latestEntity?.let {
            DailyLog(
                date = it.date,
                sleepHours = it.sleepHours,
                sleepQuality = it.sleepQuality,
                mood = runCatching { MoodType.valueOf(it.mood) }.getOrDefault(MoodType.Neutral),
                stressLevel = it.stressLevel,
                energyLevel = it.energyLevel,
                nutritionQuality = it.nutritionQuality,
                physicalActivityMinutes = it.physicalActivityMinutes,
                socialInteractions = it.socialInteractions,
                mindfulMinutes = it.mindfulMinutes,
                environmentSatisfaction = it.environmentSatisfaction,
                notes = it.notes,
                restingHeartRate = it.restingHeartRate,
                heartRateVariability = it.heartRateVariability,
                bloodOxygen = it.bloodOxygen,
                steps = it.steps,
                activeCalories = it.activeCalories
            )
        } ?: DailyLog(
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
        val bestStreak = goals.maxOfOrNull { it.streak } ?: 0
        return WidgetSnapshot(
            overallScore = scores.overall,
            bestStreak = bestStreak,
            currentMood = log.mood
        )
    }

    @Composable
    private fun WidgetContent(snapshot: WidgetSnapshot) {
        val accent = DwiWidgetVisuals.scoreColor(snapshot.overallScore)
        val statusText = DwiWidgetVisuals.scoreLabel(snapshot.overallScore)

        val rootModifier = GlanceModifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .let { mod ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    mod.cornerRadius(android.R.dimen.system_app_widget_background_radius)
                } else {
                    mod.cornerRadius(20.dp)
                }
            }
            .padding(14.dp)

        Column(
            modifier = rootModifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Header row: Brand + Streak pill (tapping opens MainActivity)
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "VOW OS • DWI",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF94A3B8)),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${snapshot.overallScore}",
                            style = TextStyle(
                                color = ColorProvider(accent),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(GlanceModifier.width(4.dp))
                        Text(
                            text = "/1000 • $statusText",
                            style = TextStyle(
                                color = ColorProvider(Color(0xFFE2E8F0)),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = GlanceModifier.padding(bottom = 5.dp)
                        )
                    }
                }

                Box(
                    modifier = GlanceModifier
                        .background(Color(0xFF1E293B))
                        .cornerRadius(12.dp)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${snapshot.bestStreak}d streak",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFFBBF24)),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(GlanceModifier.height(10.dp))

            // Quick mood check-in buttons
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MoodChip("Happy", MoodType.Happy, snapshot.currentMood == MoodType.Happy, GlanceModifier.defaultWeight())
                Spacer(GlanceModifier.width(6.dp))
                MoodChip("Neutral", MoodType.Neutral, snapshot.currentMood == MoodType.Neutral, GlanceModifier.defaultWeight())
                Spacer(GlanceModifier.width(6.dp))
                MoodChip("Sad", MoodType.Sad, snapshot.currentMood == MoodType.Sad, GlanceModifier.defaultWeight())
            }
        }
    }

    @Composable
    private fun MoodChip(
        label: String,
        mood: MoodType,
        selected: Boolean,
        modifier: GlanceModifier = GlanceModifier
    ) {
        val bg = if (selected) Color(0xFF10B981) else Color(0xFF1E293B)
        val fg = if (selected) Color(0xFF06281E) else Color(0xFFE2E8F0)
        Box(
            modifier = modifier
                .background(bg)
                .cornerRadius(12.dp)
                .padding(vertical = 8.dp)
                .clickable(
                    actionRunCallback<SetMoodActionCallback>(
                        actionParametersOf(MoodParamKey to mood.name)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = TextStyle(
                    color = ColorProvider(fg),
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            )
        }
    }
}

class SetMoodActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val rawMood = parameters[MoodParamKey] ?: return
        val mood = runCatching { MoodType.valueOf(rawMood) }.getOrNull() ?: return

        withContext(Dispatchers.IO) {
            val app = context.applicationContext as? VowOsApplication
            if (app != null) {
                val repo = app.container.repository
                repo.ensureSeeded()
                val latest = repo.dailyLogs.first().firstOrNull() ?: return@withContext
                repo.saveDailyLog(latest.copy(mood = mood))
            }
        }
        DwiWidgetUpdater.refreshAll(context)
    }
}

class DwiWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DwiWidget()
}

object DwiWidgetUpdater {
    suspend fun refreshAll(context: Context) {
        runCatching {
            DwiWidget().updateAll(context.applicationContext)
        }
    }
}
