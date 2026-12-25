package com.example.ui.personal

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.local.SeedData
import com.example.model.MindfulnessResource
import com.example.model.MindfulnessType
import com.example.model.TelehealthProfessional
import com.example.model.ThemeMode
import com.example.model.WellnessPillar
import com.example.ui.AiBannerState
import com.example.ui.VowUiState
import com.example.ui.components.AiChipLabel
import com.example.ui.components.DwiLineChart
import com.example.ui.components.DynamicWellnessRing
import com.example.ui.components.MetricProgressRing
import com.example.ui.components.PillarBadge
import com.example.ui.components.PillarRadarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusDot
import com.example.ui.components.VowBrandLogo
import com.example.ui.components.VowCard
import com.example.ui.theme.PillarBodyColor
import com.example.ui.theme.PillarEmotionColor
import com.example.ui.theme.PillarMindColor
import com.example.ui.theme.VowTheme
import com.example.ui.theme.dwiScoreColor
import kotlinx.coroutines.launch
import java.util.Calendar

private enum class PersonalTab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Rounded.Home),
    Goals("Goals", Icons.Rounded.Flag),
    Log("Log", Icons.Rounded.EditNote),
    Coach("Coach", Icons.Rounded.AutoAwesome)
}

@Composable
fun PersonalDashboardScreen(
    state: VowUiState,
    isSpeaking: Boolean,
    onToggleTheme: () -> Unit,
    onToggleFocusMode: () -> Unit,
    onOpenSmartwatch: () -> Unit,
    onOpenCalibration: () -> Unit,
    onSyncWearable: () -> Unit,
    onSubmitLog: (com.example.model.DailyLog) -> Unit,
    onAddGoal: (String, WellnessPillar, Int, String, com.example.model.GoalFrequency) -> Unit,
    onStepGoal: (com.example.model.WellnessGoal, Int) -> Unit,
    onDeleteGoal: (String) -> Unit,
    onAddFood: (com.example.model.FoodItem) -> Unit,
    onDeleteFood: (String) -> Unit,
    onRequestMealSuggestions: (String, com.example.model.MealCategory) -> Unit,
    onRefreshInsights: () -> Unit,
    onGenerateWeeklyReview: () -> Unit,
    onToggleVoicePlayback: () -> Unit,
    onSendVeeMessage: (String) -> Unit,
    onAddSuggestedGoalFromChat: (String) -> Unit,
    onUpdateProfile: (com.example.model.UserProfileData) -> Unit,
    onUpdateNotifications: (com.example.model.NotificationSettings) -> Unit,
    onDismissNotifBanner: () -> Unit,
    onSwitchToCorporate: () -> Unit,
    onLogout: () -> Unit,
    onOpenBarcodeScanner: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onSyncCloud: () -> Unit,
    onHealthConnectSnapshot: (com.example.system.HealthConnectSnapshot) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var selectedPillar by remember { mutableStateOf<WellnessPillar?>(null) }
    var showBreathingModal by remember { mutableStateOf(false) }
    var showProfileModal by remember { mutableStateOf(false) }
    var selectedMindfulness by remember { mutableStateOf<MindfulnessResource?>(null) }
    var selectedProfessional by remember { mutableStateOf<TelehealthProfessional?>(null) }

    val context = LocalContext.current
    var notifGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> notifGranted = granted }
    val hcScope = androidx.compose.runtime.rememberCoroutineScope()
    val hcPermissionLauncher = rememberLauncherForActivityResult(
        androidx.health.connect.client.PermissionController.createRequestPermissionResultContract()
    ) { _ ->
        hcScope.launch {
            val snap = com.example.system.HealthConnectManager.readTodaySnapshot(context)
            if (snap != null) onHealthConnectSnapshot(snap) else onSyncWearable()
        }
    }
    val triggerSmartSync: () -> Unit = {
        val status = com.example.system.HealthConnectManager.getStatus(context)
        if (status == com.example.system.HealthConnectStatus.AVAILABLE) {
            hcScope.launch {
                if (com.example.system.HealthConnectManager.hasAllPermissions(context)) {
                    val snap = com.example.system.HealthConnectManager.readTodaySnapshot(context)
                    if (snap != null) onHealthConnectSnapshot(snap) else onSyncWearable()
                } else {
                    runCatching {
                        hcPermissionLauncher.launch(com.example.system.HealthConnectManager.readPermissions)
                    }.onFailure { onSyncWearable() }
                }
            }
        } else {
            onSyncWearable()
        }
    }

    val ext = VowTheme.colors
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good Morning"
            in 12..17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    if (selectedProfessional != null) {
        TelehealthDetailScreen(
            professional = selectedProfessional!!,
            onBack = { selectedProfessional = null }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Floating Top Header
            Surface(
                color = ext.cardSurface.copy(alpha = 0.94f),
                tonalElevation = 2.dp,
                border = BorderStroke(0.5.dp, ext.border.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            VowBrandLogo(iconSize = 26.dp)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "$greeting, ${state.preferences.userProfile.firstName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = ext.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onToggleTheme,
                                modifier = Modifier.testTag("theme_toggle_btn")
                            ) {
                                Icon(
                                    if (state.preferences.themeMode == ThemeMode.PERSONAL_DARK) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = "Toggle light or dark theme"
                                )
                            }
                            IconButton(
                                onClick = onToggleFocusMode,
                                modifier = Modifier.testTag("focus_mode_btn")
                            ) {
                                Icon(
                                    if (state.preferences.focusModeEnabled) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                    contentDescription = "Toggle Focus Mode",
                                    tint = if (state.preferences.focusModeEnabled) MaterialTheme.colorScheme.primary else ext.textSecondary
                                )
                            }
                            IconButton(
                                onClick = { showProfileModal = true },
                                modifier = Modifier.testTag("profile_avatar_btn")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (state.preferences.userProfile.photoUri != null) {
                                        AsyncImage(
                                            model = state.preferences.userProfile.photoUri,
                                            contentDescription = "User profile",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            Icons.Rounded.Person,
                                            contentDescription = "Profile settings",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .testTag("smartwatch_mode_pill")
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenSmartwatch),
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Rounded.Watch, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                                Text("Smartwatch Mode", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .testTag("ask_vow_header_btn")
                                .clip(RoundedCornerShape(50))
                                .clickable { activeTab = 3 },
                            shape = RoundedCornerShape(50),
                            color = ext.calmBlue.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, ext.calmBlue.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ext.calmBlue, modifier = Modifier.size(15.dp))
                                Text("Ask VOW", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = ext.calmBlue)
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showBreathingModal = true },
                            shape = RoundedCornerShape(50),
                            color = ext.subtleSurface
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Air, contentDescription = null, modifier = Modifier.size(14.dp), tint = ext.textPrimary)
                                Text("Breathe", style = MaterialTheme.typography.labelSmall, color = ext.textPrimary)
                            }
                        }
                    }
                }
            }

            // Tab Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (activeTab) {
                    0 -> HomeTabContent(
                        state = state,
                        isSpeaking = isSpeaking,
                        showNotifBanner = !notifGranted && !state.preferences.notificationBannerDismissed,
                        onEnableNotifications = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onDismissNotifBanner = onDismissNotifBanner,
                        onExitFocusMode = onToggleFocusMode,
                        onStartBreathing = { showBreathingModal = true },
                        onPillarClick = { selectedPillar = it },
                        onSyncWearable = triggerSmartSync,
                        onRefreshInsights = onRefreshInsights,
                        onGenerateWeeklyReview = onGenerateWeeklyReview,
                        onToggleVoicePlayback = onToggleVoicePlayback,
                        onOpenMindfulness = { selectedMindfulness = it },
                        onOpenProfessional = { selectedProfessional = it },
                        onOpenCalibration = onOpenCalibration,
                        onOpenCoach = { activeTab = 3 }
                    )

                    1 -> GoalsTabContent(
                        goals = state.goals,
                        onAddGoal = onAddGoal,
                        onStepGoal = onStepGoal,
                        onDeleteGoal = onDeleteGoal
                    )

                    2 -> LogAndNutritionTabContent(
                        latestLog = state.latestLog,
                        foodLog = state.foodLog,
                        mealSuggestions = state.mealSuggestions,
                        mealAiLoading = state.mealAiLoading,
                        mealAiError = state.mealAiError,
                        onSubmitLog = onSubmitLog,
                        onAddFood = onAddFood,
                        onDeleteFood = onDeleteFood,
                        onRequestMealSuggestions = onRequestMealSuggestions,
                        onOpenBarcodeScanner = onOpenBarcodeScanner
                    )

                    3 -> VeeCoachScreen(
                        messages = state.veeMessages,
                        isStreaming = state.isVeeStreaming,
                        error = state.veeError,
                        onSendMessage = onSendVeeMessage,
                        onAddSuggestedGoal = onAddSuggestedGoalFromChat
                    )
                }
            }

            // Floating Bottom Navigation Bar
            FloatingPersonalBottomBar(
                activeIndex = activeTab,
                onSelect = { activeTab = it }
            )
        }
    }

    if (selectedPillar != null) {
        val pd = state.dwiScores.pillars.first { it.pillar == selectedPillar }
        PillarDetailDialog(
            pillarData = pd,
            onDismiss = { selectedPillar = null },
            onAskCoach = {
                selectedPillar = null
                activeTab = 3
                onSendVeeMessage("How can I improve my ${pd.pillar.displayName} pillar score (${pd.score}/200)?")
            }
        )
    }

    if (showBreathingModal) {
        BreathingExerciseDialog(onDismiss = { showBreathingModal = false })
    }

    if (selectedMindfulness != null) {
        MindfulnessReaderDialog(
            resource = selectedMindfulness!!,
            onDismiss = { selectedMindfulness = null }
        )
    }

    if (showProfileModal) {
        ProfileManagementDialog(
            profile = state.preferences.userProfile,
            notifications = state.preferences.notificationSettings,
            goalCount = state.goals.size,
            history = state.history,
            goals = state.goals,
            signedInEmail = state.signedInEmail,
            cloudSyncing = state.cloudSyncing,
            lastCloudSync = state.lastCloudSync,
            onGoogleSignIn = {
                showProfileModal = false
                onGoogleSignIn()
            },
            onSyncCloud = onSyncCloud,
            onSaveProfile = onUpdateProfile,
            onUpdateNotifications = onUpdateNotifications,
            onSwitchToCorporate = {
                showProfileModal = false
                onSwitchToCorporate()
            },
            onLogout = {
                showProfileModal = false
                onLogout()
            },
            onDismiss = { showProfileModal = false }
        )
    }
}

@Composable
private fun FloatingPersonalBottomBar(
    activeIndex: Int,
    onSelect: (Int) -> Unit
) {
    val ext = VowTheme.colors
    val inf = rememberInfiniteTransition(label = "pulseBar")
    val pulseAlpha by inf.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pulseAlpha"
    )
    Surface(
        color = ext.cardSurface.copy(alpha = 0.96f),
        border = BorderStroke(0.8.dp, ext.border.copy(alpha = 0.5f)),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PersonalTab.entries.forEachIndexed { idx, tab ->
                val selected = activeIndex == idx
                val tint = if (selected) MaterialTheme.colorScheme.primary else ext.textSecondary
                Column(
                    modifier = Modifier
                        .testTag("nav_tab_${tab.label.lowercase()}")
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(idx) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(if (selected) 26.dp else 0.dp)
                            .height(3.dp)
                            .alpha(if (selected) pulseAlpha else 0f)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(Modifier.height(4.dp))
                    Icon(tab.icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(22.dp))
                    Text(
                        tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = tint
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTabContent(
    state: VowUiState,
    isSpeaking: Boolean,
    showNotifBanner: Boolean,
    onEnableNotifications: () -> Unit,
    onDismissNotifBanner: () -> Unit,
    onExitFocusMode: () -> Unit,
    onStartBreathing: () -> Unit,
    onPillarClick: (WellnessPillar) -> Unit,
    onSyncWearable: () -> Unit,
    onRefreshInsights: () -> Unit,
    onGenerateWeeklyReview: () -> Unit,
    onToggleVoicePlayback: () -> Unit,
    onOpenMindfulness: (MindfulnessResource) -> Unit,
    onOpenProfessional: (TelehealthProfessional) -> Unit,
    onOpenCalibration: () -> Unit,
    onOpenCoach: () -> Unit
) {
    val ext = VowTheme.colors
    val haptic = LocalHapticFeedback.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (state.preferences.focusModeEnabled) {
            item {
                val primaryGoal = state.goals.firstOrNull { it.progress < it.target } ?: state.goals.firstOrNull()
                VowCard(modifier = Modifier.widthIn(max = 600.dp), contentPadding = 22.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AiChipLabel("Focus Mode")
                        TextButton(onClick = onExitFocusMode) { Text("Exit") }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        primaryGoal?.description ?: "Stay centered on one mindful step today.",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    if (primaryGoal != null) {
                        Text(
                            "${primaryGoal.progress} / ${primaryGoal.target} ${primaryGoal.unit}",
                            style = MaterialTheme.typography.labelLarge,
                            color = primaryGoal.pillar.color
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (primaryGoal.progress / primaryGoal.target.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                            color = primaryGoal.pillar.color
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = onStartBreathing,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Rounded.Air, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Start 60-Second Breathing")
                    }
                }
            }
            return@LazyColumn
        }

        if (showNotifBanner) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = ext.calmBlue.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, ext.calmBlue.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = ext.calmBlue)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Enable 8:00 PM goal check-ins", style = MaterialTheme.typography.titleSmall)
                            Text("Gentle nudges for unfinished daily goals.", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                        }
                        TextButton(onClick = onEnableNotifications) { Text("Allow") }
                        IconButton(onClick = onDismissNotifBanner) {
                            Icon(Icons.Rounded.Close, contentDescription = "Dismiss banner", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        if (state.aiStatus is AiBannerState.Loading) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Text(state.aiStatus.label, style = MaterialTheme.typography.labelMedium)
                }
            }
        } else if (state.aiStatus is AiBannerState.Error) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = ext.alertCoral.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(state.aiStatus.message, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        TextButton(onClick = onRefreshInsights) { Text("Retry") }
                    }
                }
            }
        }

        // 1. Dynamic Wellness Ring
        item {
            VowCard(modifier = Modifier.widthIn(max = 600.dp), contentPadding = 18.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Dynamic Wellness Index", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Tap any pillar for breakdown",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenCalibration,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("Mood Scan", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(Modifier.height(14.dp))
                DynamicWellnessRing(
                    scores = state.dwiScores,
                    onPillarClick = onPillarClick
                )
            }
        }

        // 2. Quick Health Metrics Strip (RHR / HRV / SpO2)
        item {
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BiometricTile("RHR", "${state.latestLog.restingHeartRate ?: 61}", "bpm", ext.alertCoral, Modifier.weight(1f))
                BiometricTile("HRV", "${state.latestLog.heartRateVariability ?: 64}", "ms", PillarMindColor, Modifier.weight(1f))
                BiometricTile("SpO₂", "${state.latestLog.bloodOxygen ?: 98}", "%", PillarBodyColor, Modifier.weight(1f))
            }
        }

        // 3. Wearable Activity Sync Panel
        item {
            VowCard(modifier = Modifier.widthIn(max = 600.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Activity Sync", style = MaterialTheme.typography.titleLarge)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusDot(Color(0xFF10B981))
                            Text(
                                "${state.wearable.deviceName} • ${state.wearable.lastSynced}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textSecondary
                            )
                        }
                    }
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSyncWearable()
                        },
                        enabled = !state.isSyncingWearable,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("sync_wearable_btn")
                    ) {
                        if (state.isSyncingWearable) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Color.White)
                        } else {
                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(5.dp))
                        Text("Sync Now", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MetricProgressRing(
                        valueText = "${state.wearable.steps}",
                        label = "/ ${state.wearable.targetSteps} steps",
                        progress = state.wearable.steps / state.wearable.targetSteps.toFloat(),
                        color = PillarBodyColor
                    )
                    MetricProgressRing(
                        valueText = "${state.wearable.activeCalories}",
                        label = "/ ${state.wearable.targetCalories} kcal",
                        progress = state.wearable.activeCalories / state.wearable.targetCalories.toFloat(),
                        color = PillarEmotionColor
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ext.subtleSurface)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = PillarMindColor, modifier = Modifier.size(18.dp))
                        Text("Sleep ${state.wearable.sleepDurationHours}h (Deep ${state.wearable.deepSleepHours}h)", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.DirectionsRun, contentDescription = null, tint = PillarBodyColor, modifier = Modifier.size(16.dp))
                        Text(state.wearable.workouts.firstOrNull()?.type ?: "No workout", style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                    }
                }
            }
        }

        // 4. AI Insights & Adaptive Recommendations
        item {
            VowCard(modifier = Modifier.widthIn(max = 600.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("AI Insights", style = MaterialTheme.typography.titleLarge)
                        AiChipLabel("Gemini")
                    }
                    IconButton(onClick = onRefreshInsights) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh AI insights")
                    }
                }
                Spacer(Modifier.height(6.dp))
                state.insights.forEach { insight ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = ext.subtleSurface
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(insight.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                PillarBadge(insight.pillar)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(insight.content, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                        }
                    }
                }
                if (state.recommendations.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text("Recommended Actions", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    state.recommendations.forEach { rec ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = rec.pillar.color, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.title, style = MaterialTheme.typography.labelLarge)
                                Text(rec.description, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                            }
                        }
                    }
                }
            }
        }

        // 5. AI-Powered Weekly Review + Voice Note Playback
        item {
            val summary = state.weeklySummary
            VowCard(modifier = Modifier.widthIn(max = 600.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Weekly AI Review", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onGenerateWeeklyReview) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Refresh")
                    }
                }
                if (summary != null) {
                    Text(summary.summaryText, style = MaterialTheme.typography.bodyMedium, color = ext.textSecondary)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF10B981).copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Strongest: ${summary.highestPillar}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(ext.accent.copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Focus: ${summary.focusPillar}", style = MaterialTheme.typography.labelSmall, color = ext.accent, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onToggleVoicePlayback,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSpeaking) ext.alertCoral else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("play_voice_summary_btn")
                    ) {
                        Icon(if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isSpeaking) "Stop Voice Summary" else "Play AI Voice Note")
                    }
                }
            }
        }

        // 6. Historical Trend & Radar Comparison
        item {
            VowCard(modifier = Modifier.widthIn(max = 600.dp)) {
                Text("Historical DWI Trend", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                DwiLineChart(
                    records = state.history,
                    lineColor = dwiScoreColor(state.dwiScores.overall, ext)
                )
                Spacer(Modifier.height(18.dp))
                Text("Pillar Balance Radar", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                PillarRadarChart(
                    scores = state.dwiScores,
                    accentColor = MaterialTheme.colorScheme.primary
                )
            }
        }

        // 7. Mindfulness Hub
        item {
            SectionHeader(
                title = "Mindfulness Hub",
                subtitle = "Guided meditations & CBT micro-lessons",
                modifier = Modifier.widthIn(max = 600.dp)
            )
        }
        items(SeedData.mindfulnessResources) { res ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenMindfulness(res) },
                color = ext.cardSurface,
                border = BorderStroke(1.dp, ext.border.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(res.pillar.color.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (res.type == MindfulnessType.Meditation) Icons.Rounded.SelfImprovement else Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = res.pillar.color
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(res.title, style = MaterialTheme.typography.titleSmall)
                        Text(res.description, style = MaterialTheme.typography.bodySmall, color = ext.textSecondary, maxLines = 2)
                    }
                    Text("${res.durationMinutes}m", style = MaterialTheme.typography.labelLarge, color = res.pillar.color)
                }
            }
        }

        // 8. On-Demand Telehealth Professionals
        item {
            SectionHeader(
                title = "Telehealth Specialists",
                subtitle = "Therapists, nutritionists & wellness coaches",
                modifier = Modifier.widthIn(max = 600.dp).padding(top = 6.dp)
            )
        }
        items(SeedData.telehealthProfessionals) { pro ->
            val preview = if (LocalInspectionMode.current) painterResource(pro.avatarRes) else null
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenProfessional(pro) },
                color = ext.cardSurface,
                border = BorderStroke(1.dp, ext.border.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.size(56.dp)) {
                        AsyncImage(
                            model = pro.avatarRes,
                            contentDescription = pro.name,
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(ext.cardSurface)
                                .padding(2.dp)
                        ) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(if (pro.isAvailable) Color(0xFF10B981) else ext.textSecondary)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pro.name, style = MaterialTheme.typography.titleMedium)
                        Text("${pro.specialty} • ★ ${pro.rating}", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                        Text(pro.credentials, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Text("$${pro.ratePerHour}/hr", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Quick Coach CTA
        item {
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onOpenCoach,
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Chat with Vee AI Coach")
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun BiometricTile(
    label: String,
    value: String,
    unit: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val ext = VowTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = ext.cardSurface,
        border = BorderStroke(1.dp, ext.border.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(value, style = MaterialTheme.typography.headlineMedium, color = ext.textPrimary)
                Text(unit, style = MaterialTheme.typography.labelSmall, color = ext.textSecondary, modifier = Modifier.padding(bottom = 3.dp))
            }
        }
    }
}
