package com.example.ui.wear

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Warning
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MoodType
import com.example.ui.VowUiState
import com.example.ui.components.EcgWaveform
import com.example.ui.theme.OledBlack
import com.example.ui.theme.OledSurface
import com.example.ui.theme.OledSurfaceElevated
import com.example.ui.theme.PillarBodyColor
import com.example.ui.theme.PillarEmotionColor
import com.example.ui.theme.PillarEnvironmentColor
import com.example.ui.theme.PillarMindColor
import com.example.ui.theme.PillarSocialColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

@Composable
fun SmartwatchModeScreen(
    state: VowUiState,
    onBack: () -> Unit,
    onLogMood: (MoodType) -> Unit,
    onUpdateBiometrics: (Int, Int, Int) -> Unit,
    onAskWatchVee: (String) -> Unit,
    onIncrementWater: () -> Unit,
    onSyncPhone: () -> Unit,
    onDismissStressGuard: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 6 })
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var circularFrame by remember { mutableStateOf(true) }
    var hapticsMuted by remember { mutableStateOf(false) }

    val tileLabels = listOf("Watch Face", "Biometrics", "Vee AI", "4-7-8 Breath", "Activity", "Stress Guard")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070A10))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Exit Smartwatch Mode", tint = Color.White)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Watch, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(18.dp))
                Text("VOW Watch Companion", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            TextButton(onClick = { circularFrame = !circularFrame }) {
                Text(if (circularFrame) "Square" else "Round", color = Color(0xFF38BDF8))
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            "Tile ${pagerState.currentPage + 1}/6 • ${tileLabels[pagerState.currentPage]}",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF9CA3AF)
        )
        Spacer(Modifier.height(14.dp))

        // Watch Hardware Bezel Frame
        val frameShape = if (circularFrame) CircleShape else RoundedCornerShape(48.dp)
        Box(
            modifier = Modifier
                .widthIn(max = 318.dp)
                .fillMaxWidth()
                .aspectRatio(if (circularFrame) 1f else 0.86f)
                .clip(frameShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF374151), Color(0xFF111827), Color(0xFF374151))
                    )
                )
                .padding(10.dp)
                .clip(frameShape)
                .background(OledBlack)
                .border(1.5.dp, Color(0xFF1F2937), frameShape)
                .focusable()
                .onRotaryScrollEvent { event ->
                    val target = if (event.verticalScrollPixels > 0) pagerState.currentPage + 1 else pagerState.currentPage - 1
                    if (target in 0..5) {
                        if (!hapticsMuted) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch { pagerState.animateScrollToPage(target) }
                    }
                    true
                },
            contentAlignment = Alignment.Center
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> WatchFaceTile(
                        state = state,
                        hapticsMuted = hapticsMuted,
                        onToggleMute = { hapticsMuted = !hapticsMuted },
                        onJumpTile = { idx ->
                            if (!hapticsMuted) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            scope.launch { pagerState.animateScrollToPage(idx) }
                        }
                    )
                    1 -> BiometricsTile(
                        state = state,
                        hapticsMuted = hapticsMuted,
                        onUpdateBiometrics = onUpdateBiometrics,
                        onLogMood = { m ->
                            if (!hapticsMuted) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onLogMood(m)
                        }
                    )
                    2 -> VeeWristTile(
                        reply = state.watchVeeReply,
                        isLoading = state.watchVeeLoading,
                        onAsk = onAskWatchVee
                    )
                    3 -> MicroBreathingTile(hapticsMuted = hapticsMuted)
                    4 -> ActivityHydrationTile(
                        state = state,
                        onIncrementWater = onIncrementWater,
                        onSyncPhone = onSyncPhone
                    )
                    5 -> StressGuardTile(
                        visible = state.stressGuardVisible,
                        rhr = state.latestLog.restingHeartRate ?: 86,
                        onStartBreathing = { scope.launch { pagerState.animateScrollToPage(3) } },
                        onDismiss = onDismissStressGuard
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Pagination dots + crown step buttons
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = {
                    if (pagerState.currentPage > 0) {
                        if (!hapticsMuted) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                    }
                }
            ) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous watch tile", tint = Color.White)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(6) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .size(if (active) 9.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (active) Color(0xFF34D399) else Color(0xFF4B5563))
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                    )
                }
            }
            IconButton(
                onClick = {
                    if (pagerState.currentPage < 5) {
                        if (!hapticsMuted) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                }
            ) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Next watch tile", tint = Color.White)
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            "Swipe or rotate bezel • Live synced with Room & Vee AI",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF6B7280),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun WatchFaceTile(
    state: VowUiState,
    hapticsMuted: Boolean,
    onToggleMute: () -> Unit,
    onJumpTile: (Int) -> Unit
) {
    var faceStyle by remember { mutableIntStateOf(0) } // 0 Halo, 1 ECG, 2 Modular
    val timeStr = remember { SimpleDateFormat("HH:mm", Locale.US).format(Date()) }
    val dateStr = remember { SimpleDateFormat("EEE, MMM d", Locale.US).format(Date()) }

    Box(modifier = Modifier.fillMaxSize().padding(18.dp)) {
        // Top status / mute toggle
        Row(
            modifier = Modifier.align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(dateStr, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9CA3AF))
            Icon(
                if (hapticsMuted) Icons.Rounded.NotificationsOff else Icons.Rounded.NotificationsActive,
                contentDescription = "Toggle watch haptics",
                tint = Color(0xFF9CA3AF),
                modifier = Modifier.size(14.dp).clickable(onClick = onToggleMute)
            )
        }

        // Center watch face (tap to switch Halo / ECG / Modular)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .testTag("watch_face_switcher")
                .clickable { faceStyle = (faceStyle + 1) % 3 },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (faceStyle) {
                0 -> {
                    Box(modifier = Modifier.size(148.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val sw = 10.dp.toPx()
                            val pad = sw / 2f
                            val sz = Size(size.width - pad * 2, size.height - pad * 2)
                            val colors = listOf(PillarMindColor, PillarBodyColor, PillarEmotionColor, PillarEnvironmentColor, PillarSocialColor)
                            colors.forEachIndexed { idx, c ->
                                drawArc(c, -90f + idx * 72f + 4f, 64f, false, Offset(pad, pad), sz, style = Stroke(sw, cap = StrokeCap.Round))
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(timeStr, style = MaterialTheme.typography.headlineLarge.copy(color = Color.White, fontSize = 30.sp))
                            Text("${state.dwiScores.overall} DWI", style = MaterialTheme.typography.labelMedium, color = Color(0xFF34D399))
                            Text("Halo", style = MaterialTheme.typography.labelSmall, color = Color(0xFF6B7280))
                        }
                    }
                }
                1 -> {
                    Text(timeStr, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Favorite, null, tint = Color(0xFFEF4444), modifier = Modifier.size(15.dp))
                        Text("${state.latestLog.restingHeartRate ?: 61} BPM • LIVE PPG", style = MaterialTheme.typography.labelSmall, color = Color(0xFF34D399))
                    }
                    Spacer(Modifier.height(6.dp))
                    EcgWaveform(modifier = Modifier.fillMaxWidth(0.84f).height(52.dp))
                    Text("ECG Face • Tap to cycle", style = MaterialTheme.typography.labelSmall, color = Color(0xFF6B7280))
                }
                else -> {
                    Text(timeStr, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MiniWatchChip("STEPS", "${state.wearable.steps}")
                        MiniWatchChip("HR", "${state.latestLog.restingHeartRate ?: 61}")
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MiniWatchChip("MOOD", state.latestLog.mood.emoji)
                        MiniWatchChip("SpO₂", "${state.latestLog.bloodOxygen ?: 98}%")
                    }
                }
            }
        }

        // Bottom quick complications
        Row(
            modifier = Modifier.align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WatchPill("HR", Icons.Rounded.Favorite, Color(0xFFEF4444)) { onJumpTile(1) }
            WatchPill("4-7-8", Icons.Rounded.Air, Color(0xFF38BDF8)) { onJumpTile(3) }
            WatchPill("Vee", Icons.Rounded.AutoAwesome, Color(0xFF34D399)) { onJumpTile(2) }
        }
    }
}

@Composable
private fun MiniWatchChip(label: String, value: String) {
    Column(
        modifier = Modifier
            .width(82.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(OledSurfaceElevated)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9CA3AF))
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
    }
}

@Composable
private fun WatchPill(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(OledSurfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(12.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White)
    }
}

@Composable
private fun BiometricsTile(
    state: VowUiState,
    hapticsMuted: Boolean,
    onUpdateBiometrics: (Int, Int, Int) -> Unit,
    onLogMood: (MoodType) -> Unit
) {
    val scope = rememberCoroutineScope()
    var measuring by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }

    Column(
        modifier = Modifier.fillMaxSize().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("PPG Vitals", style = MaterialTheme.typography.titleMedium, color = Color.White)
        Spacer(Modifier.height(6.dp))
        Text(
            "${state.latestLog.restingHeartRate ?: 61} bpm • ${state.latestLog.heartRateVariability ?: 64} ms • ${state.latestLog.bloodOxygen ?: 98}%",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF34D399)
        )
        Spacer(Modifier.height(10.dp))
        if (measuring) {
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(0.8f).height(6.dp), color = Color(0xFFEF4444))
            Spacer(Modifier.height(6.dp))
            Text("Reading optical PPG…", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9CA3AF))
        } else {
            Button(
                onClick = {
                    measuring = true
                    progress = 0f
                    scope.launch {
                        repeat(10) { i ->
                            delay(140)
                            progress = (i + 1) / 10f
                        }
                        measuring = false
                        onUpdateBiometrics(
                            Random.nextInt(58, 72),
                            Random.nextInt(52, 76),
                            Random.nextInt(96, 100)
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Rounded.Favorite, null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text("Measure", style = MaterialTheme.typography.labelMedium)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("1-Tap Mood Log", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9CA3AF))
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MoodType.entries.forEach { mood ->
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(if (state.latestLog.mood == mood) Color(0xFF10B981).copy(alpha = 0.35f) else OledSurfaceElevated)
                        .clickable { onLogMood(mood) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(mood.emoji, fontSize = 22.sp)
                }
            }
        }
    }
}

@Composable
private fun VeeWristTile(reply: String, isLoading: Boolean, onAsk: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.AutoAwesome, null, tint = Color(0xFF34D399), modifier = Modifier.size(20.dp))
        Text("Vee Wrist AI", style = MaterialTheme.typography.titleSmall, color = Color.White)
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(OledSurface)
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color(0xFF34D399))
            else Text(reply, style = MaterialTheme.typography.labelSmall, color = Color(0xFFE5E7EB), textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            WatchPill("DWI Check", Icons.Rounded.AutoAwesome, Color(0xFF38BDF8)) { onAsk("Give me a quick DWI status check.") }
            WatchPill("Calm Me", Icons.Rounded.Air, Color(0xFF34D399)) { onAsk("Give me a 1-sentence stress relief tip.") }
        }
    }
}

@Composable
private fun MicroBreathingTile(hapticsMuted: Boolean) {
    val haptic = LocalHapticFeedback.current
    var running by remember { mutableStateOf(false) }
    var tick by remember { mutableIntStateOf(0) }
    var cycles by remember { mutableIntStateOf(0) }
    val pos = tick % 19
    val phase = when (pos) {
        in 0..3 -> "Inhale"
        in 4..10 -> "Hold"
        else -> "Exhale"
    }
    val phaseRemain = when (pos) {
        in 0..3 -> 4 - pos
        in 4..10 -> 11 - pos
        else -> 19 - pos
    }
    val scale by animateFloatAsState(
        targetValue = if (!running) 0.8f else if (phase == "Exhale") 0.68f else 1.08f,
        animationSpec = tween(durationMillis = if (phase == "Hold") 350 else 2400),
        label = "watchBreath"
    )
    LaunchedEffect(running) {
        while (running) {
            delay(1000)
            tick++
            if (tick % 19 == 0) cycles++
            if (!hapticsMuted && tick % 19 in listOf(0, 4, 11)) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("4-7-8 Breathing", style = MaterialTheme.typography.labelMedium, color = Color(0xFF9CA3AF))
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(106.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFF38BDF8), Color(0xFF10B981).copy(alpha = 0.5f))))
                .clickable { running = !running },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (running) phase else "Start", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (running) Text("${phaseRemain}s", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("Cycles: $cycles • Tap sphere", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9CA3AF))
    }
}

@Composable
private fun ActivityHydrationTile(
    state: VowUiState,
    onIncrementWater: () -> Unit,
    onSyncPhone: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Activity & Water", style = MaterialTheme.typography.titleSmall, color = Color.White)
        Spacer(Modifier.height(8.dp))
        Text("Steps ${state.wearable.steps} / ${state.wearable.targetSteps}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF34D399))
        LinearProgressIndicator(
            progress = { (state.wearable.steps / state.wearable.targetSteps.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(0.85f).height(6.dp).padding(top = 2.dp),
            color = Color(0xFF34D399)
        )
        Spacer(Modifier.height(6.dp))
        Text("Active ${state.wearable.activeCalories} kcal", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFBBF24))
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onIncrementWater,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9)),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Rounded.LocalDrink, null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("${state.preferences.waterCups} +1", style = MaterialTheme.typography.labelSmall)
            }
            OutlinedButton(
                onClick = onSyncPhone,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color(0xFF34D399))
            ) {
                Icon(Icons.Rounded.Sync, null, tint = Color(0xFF34D399), modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun StressGuardTile(
    visible: Boolean,
    rhr: Int,
    onStartBreathing: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (visible) {
            Icon(Icons.Rounded.Warning, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(6.dp))
            Text("Stress Guard", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFBBF24))
            Text("Elevated resting HR ($rhr bpm) detected.", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE5E7EB), textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onStartBreathing,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(50)
            ) {
                Text("60s Grounding", style = MaterialTheme.typography.labelSmall)
            }
            TextButton(onClick = onDismiss) {
                Text("Dismiss", color = Color(0xFF9CA3AF), style = MaterialTheme.typography.labelSmall)
            }
        } else {
            Icon(Icons.Rounded.Air, null, tint = Color(0xFF34D399), modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(6.dp))
            Text("All Clear", style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text("Autonomic balance looks steady.", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9CA3AF))
        }
    }
}
