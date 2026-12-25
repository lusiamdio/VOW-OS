package com.example.ui.personal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DailyLog
import com.example.model.FoodItem
import com.example.model.FoodLog
import com.example.model.GoalFrequency
import com.example.model.MealCategory
import com.example.model.MoodType
import com.example.model.WellnessGoal
import com.example.model.WellnessPillar
import com.example.ui.components.AiChipLabel
import com.example.ui.components.PillarBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.VowCard
import com.example.ui.theme.VowTheme
import java.util.UUID
import kotlin.math.roundToInt

@Composable
fun GoalsTabContent(
    goals: List<WellnessGoal>,
    onAddGoal: (String, WellnessPillar, Int, String, GoalFrequency) -> Unit,
    onStepGoal: (WellnessGoal, Int) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val ext = VowTheme.colors

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            SectionHeader(
                title = "Your Wellness Goals",
                subtitle = "${goals.count { it.progress >= it.target }} of ${goals.size} completed today",
                modifier = Modifier.widthIn(max = 600.dp),
                trailing = {
                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("add_goal_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add")
                    }
                }
            )
        }

        items(goals, key = { it.id }) { goal ->
            val pct = (goal.progress / goal.target.toFloat()).coerceIn(0f, 1f)
            VowCard(modifier = Modifier.widthIn(max = 600.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PillarBadge(goal.pillar)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (goal.streak > 0) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFF59E0B).copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(13.dp))
                                Text("${goal.streak}d", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFFF59E0B))
                            }
                        }
                        IconButton(onClick = { onDeleteGoal(goal.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete goal", tint = ext.textSecondary, modifier = Modifier.size(19.dp))
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(goal.description, style = MaterialTheme.typography.titleMedium)
                Text("${goal.frequency.label} • Target ${goal.target} ${goal.unit}", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { pct },
                    modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(5.dp)),
                    color = goal.pillar.color,
                    trackColor = goal.pillar.color.copy(alpha = 0.16f)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${goal.progress} / ${goal.target} ${goal.unit}",
                        style = MaterialTheme.typography.labelLarge,
                        color = goal.pillar.color
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onStepGoal(goal, if (goal.target >= 20) -5 else -1)
                            }
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease progress")
                        }
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onStepGoal(goal, if (goal.target >= 20) 5 else 1)
                            }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase progress")
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var desc by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("10") }
        var unit by remember { mutableStateOf("min") }
        var pillar by remember { mutableStateOf(WellnessPillar.Mind) }
        var freq by remember { mutableStateOf(GoalFrequency.Daily) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New Wellness Goal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = target,
                            onValueChange = { target = it.filter(Char::isDigit).take(4) },
                            label = { Text("Target") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            label = { Text("Unit") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    Text("Pillar", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        WellnessPillar.entries.take(3).forEach { p ->
                            FilterChip(selected = pillar == p, onClick = { pillar = p }, label = { Text(p.displayName, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        WellnessPillar.entries.drop(3).forEach { p ->
                            FilterChip(selected = pillar == p, onClick = { pillar = p }, label = { Text(p.displayName, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GoalFrequency.entries.forEach { f ->
                            FilterChip(selected = freq == f, onClick = { freq = f }, label = { Text(f.label) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddGoal(desc, pillar, target.toIntOrNull() ?: 1, unit, freq)
                    showAddDialog = false
                }) { Text("Save Goal") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun LogAndNutritionTabContent(
    latestLog: DailyLog,
    foodLog: FoodLog,
    mealSuggestions: List<FoodItem>,
    mealAiLoading: Boolean,
    mealAiError: String?,
    onSubmitLog: (DailyLog) -> Unit,
    onAddFood: (FoodItem) -> Unit,
    onDeleteFood: (String) -> Unit,
    onRequestMealSuggestions: (String, MealCategory) -> Unit,
    onOpenBarcodeScanner: () -> Unit
) {
    var sleepHours by remember(latestLog.date) { mutableFloatStateOf(latestLog.sleepHours) }
    var sleepQuality by remember(latestLog.date) { mutableFloatStateOf(latestLog.sleepQuality.toFloat()) }
    var mood by remember(latestLog.date) { mutableStateOf(latestLog.mood) }
    var stress by remember(latestLog.date) { mutableFloatStateOf(latestLog.stressLevel.toFloat()) }
    var energy by remember(latestLog.date) { mutableFloatStateOf(latestLog.energyLevel.toFloat()) }
    var nutrition by remember(latestLog.date) { mutableFloatStateOf(latestLog.nutritionQuality.toFloat()) }
    var activityMin by remember(latestLog.date) { mutableFloatStateOf(latestLog.physicalActivityMinutes.toFloat()) }
    var mindfulMin by remember(latestLog.date) { mutableFloatStateOf(latestLog.mindfulMinutes.toFloat()) }
    var socialCount by remember(latestLog.date) { mutableFloatStateOf(latestLog.socialInteractions.toFloat()) }
    var envSat by remember(latestLog.date) { mutableFloatStateOf(latestLog.environmentSatisfaction.toFloat()) }
    var rhrText by remember(latestLog.date) { mutableStateOf((latestLog.restingHeartRate ?: 61).toString()) }
    var hrvText by remember(latestLog.date) { mutableStateOf((latestLog.heartRateVariability ?: 64).toString()) }
    var spo2Text by remember(latestLog.date) { mutableStateOf((latestLog.bloodOxygen ?: 98).toString()) }
    var notes by remember(latestLog.date) { mutableStateOf(latestLog.notes) }

    var showAddFoodDialog by remember { mutableStateOf(false) }
    var mealPrompt by remember { mutableStateOf("High protein anti-inflammatory lunch") }
    var expandedCat by remember { mutableStateOf<MealCategory?>(MealCategory.Lunch) }

    val haptic = LocalHapticFeedback.current
    val ext = VowTheme.colors

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            VowCard(modifier = Modifier.widthIn(max = 600.dp)) {
                Text("Daily Wellness Check-In", style = MaterialTheme.typography.titleLarge)
                Text("Submitting recalculates your Dynamic Wellness Index.", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                Spacer(Modifier.height(14.dp))

                Text("Sleep", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                RowSlider("Hours", "${String.format("%.1f", sleepHours)} h", sleepHours, 3f..10f, 13) { sleepHours = it }
                RowSlider("Quality", "${sleepQuality.roundToInt()} / 5", sleepQuality, 1f..5f, 3) { sleepQuality = it }

                Spacer(Modifier.height(8.dp))
                Text("Body & Key Metrics", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                RowSlider("Activity", "${activityMin.roundToInt()} min", activityMin, 0f..120f, 23) { activityMin = it }
                RowSlider("Nutrition Quality", "${nutrition.roundToInt()} / 5", nutrition, 1f..5f, 3) { nutrition = it }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(rhrText, { rhrText = it.filter(Char::isDigit).take(3) }, label = { Text("RHR bpm") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(hrvText, { hrvText = it.filter(Char::isDigit).take(3) }, label = { Text("HRV ms") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(spo2Text, { spo2Text = it.filter(Char::isDigit).take(3) }, label = { Text("SpO₂ %") }, modifier = Modifier.weight(1f), singleLine = true)
                }

                Spacer(Modifier.height(12.dp))
                Text("Emotion & Mind", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                    MoodType.entries.forEach { m ->
                        FilterChip(
                            selected = mood == m,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                mood = m
                            },
                            label = { Text("${m.emoji} ${m.label}") }
                        )
                    }
                }
                RowSlider("Stress", "${stress.roundToInt()} / 5", stress, 1f..5f, 3) { stress = it }
                RowSlider("Energy", "${energy.roundToInt()} / 5", energy, 1f..5f, 3) { energy = it }
                RowSlider("Mindful Minutes", "${mindfulMin.roundToInt()} min", mindfulMin, 0f..60f, 11) { mindfulMin = it }

                Spacer(Modifier.height(8.dp))
                Text("Social & Environment", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                RowSlider("Social Interactions", "${socialCount.roundToInt()}", socialCount, 0f..10f, 9) { socialCount = it }
                RowSlider("Environment", "${envSat.roundToInt()} / 5", envSat, 1f..5f, 3) { envSat = it }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Reflection notes (optional)") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    minLines = 2
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSubmitLog(
                            latestLog.copy(
                                sleepHours = sleepHours,
                                sleepQuality = sleepQuality.roundToInt(),
                                mood = mood,
                                stressLevel = stress.roundToInt(),
                                energyLevel = energy.roundToInt(),
                                nutritionQuality = nutrition.roundToInt(),
                                physicalActivityMinutes = activityMin.roundToInt(),
                                socialInteractions = socialCount.roundToInt(),
                                mindfulMinutes = mindfulMin.roundToInt(),
                                environmentSatisfaction = envSat.roundToInt(),
                                notes = notes,
                                restingHeartRate = rhrText.toIntOrNull(),
                                heartRateVariability = hrvText.toIntOrNull(),
                                bloodOxygen = spo2Text.toIntOrNull()
                            )
                        )
                    },
                    modifier = Modifier.testTag("submit_daily_log_btn").fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save Check-In & Update DWI")
                }
            }
        }

        // Nutrition Log
        item {
            VowCard(modifier = Modifier.widthIn(max = 600.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Nutrition Log", style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onOpenBarcodeScanner,
                            modifier = Modifier.testTag("open_barcode_scanner_btn")
                        ) {
                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan food barcode")
                        }
                        IconButton(onClick = { showAddFoodDialog = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add food item")
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ext.subtleSurface)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MacroChip("Calories", "${foodLog.totalCalories} kcal")
                    MacroChip("Protein", "${foodLog.totalProtein}g")
                    MacroChip("Carbs", "${foodLog.totalCarbs}g")
                    MacroChip("Fat", "${foodLog.totalFat}g")
                }
                Spacer(Modifier.height(10.dp))

                MealCategory.entries.forEach { cat ->
                    val list = when (cat) {
                        MealCategory.Breakfast -> foodLog.breakfast
                        MealCategory.Lunch -> foodLog.lunch
                        MealCategory.Dinner -> foodLog.dinner
                        MealCategory.Snacks -> foodLog.snacks
                    }
                    val expanded = expandedCat == cat
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { expandedCat = if (expanded) null else cat }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${cat.label} (${list.size})", style = MaterialTheme.typography.titleSmall)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${list.sumOf { it.calories }} kcal", style = MaterialTheme.typography.labelMedium, color = ext.textSecondary)
                                Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null)
                            }
                        }
                        if (expanded) {
                            list.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, style = MaterialTheme.typography.bodyMedium)
                                        Text("${item.calories} kcal • P${item.protein} C${item.carbs} F${item.fat}", style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                                    }
                                    IconButton(onClick = { onDeleteFood(item.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove food", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("AI Meal Suggestion", style = MaterialTheme.typography.titleSmall)
                    AiChipLabel("Gemini")
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = mealPrompt,
                    onValueChange = { mealPrompt = it },
                    label = { Text("What are you craving or targeting?") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { onRequestMealSuggestions(mealPrompt, MealCategory.Lunch) },
                    enabled = !mealAiLoading,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (mealAiLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Suggest Balanced Meals")
                }
                if (mealAiError != null) {
                    Text(mealAiError, style = MaterialTheme.typography.bodySmall, color = ext.alertCoral, modifier = Modifier.padding(top = 6.dp))
                }
                mealSuggestions.forEach { s ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.09f)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.name, style = MaterialTheme.typography.titleSmall)
                                Text("${s.calories} kcal • P${s.protein}g C${s.carbs}g F${s.fat}g", style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                            }
                            TextButton(onClick = { onAddFood(s) }) { Text("Log +") }
                        }
                    }
                }
            }
        }
    }

    if (showAddFoodDialog) {
        var name by remember { mutableStateOf("") }
        var cal by remember { mutableStateOf("350") }
        var pro by remember { mutableStateOf("22") }
        var carbs by remember { mutableStateOf("30") }
        var fat by remember { mutableStateOf("12") }
        var cat by remember { mutableStateOf(MealCategory.Lunch) }

        AlertDialog(
            onDismissRequest = { showAddFoodDialog = false },
            title = { Text("Add Food Item") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Food name") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(cal, { cal = it.filter(Char::isDigit) }, label = { Text("kcal") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(pro, { pro = it.filter(Char::isDigit) }, label = { Text("P g") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(carbs, { carbs = it.filter(Char::isDigit) }, label = { Text("C g") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(fat, { fat = it.filter(Char::isDigit) }, label = { Text("F g") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        MealCategory.entries.take(2).forEach { c -> FilterChip(cat == c, { cat = c }, { Text(c.label) }) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        MealCategory.entries.drop(2).forEach { c -> FilterChip(cat == c, { cat = c }, { Text(c.label) }) }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onAddFood(
                            FoodItem(
                                id = UUID.randomUUID().toString(),
                                category = cat,
                                name = name.trim(),
                                calories = cal.toIntOrNull() ?: 250,
                                protein = pro.toIntOrNull() ?: 15,
                                carbs = carbs.toIntOrNull() ?: 25,
                                fat = fat.toIntOrNull() ?: 10
                            )
                        )
                    }
                    showAddFoodDialog = false
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddFoodDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun RowSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range, steps = steps)
    }
}

@Composable
private fun MacroChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        Text(label, style = MaterialTheme.typography.labelSmall, color = VowTheme.colors.textSecondary)
    }
}
