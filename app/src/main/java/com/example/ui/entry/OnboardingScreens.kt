package com.example.ui.entry

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.model.AssessmentData
import com.example.model.GoalFrequency
import com.example.model.UserProfileData
import com.example.model.WellnessGoal
import com.example.model.WellnessPillar
import com.example.ui.components.AiChipLabel
import com.example.ui.components.PillarBadge
import com.example.ui.components.VowCard
import com.example.ui.theme.VowTheme
import java.util.UUID
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingWizardScreen(
    initialName: String,
    suggestedGoals: List<WellnessGoal>,
    aiLoading: Boolean,
    aiError: String?,
    onGenerateAiGoals: (AssessmentData) -> Unit,
    onFinish: (UserProfileData, List<WellnessGoal>) -> Unit,
    onOpenCalibration: () -> Unit,
    onBack: () -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var name by remember { mutableStateOf(initialName) }
    var ageText by remember { mutableStateOf("32") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    var energy by remember { mutableFloatStateOf(3f) }
    var stress by remember { mutableFloatStateOf(3f) }
    var sleepQuality by remember { mutableFloatStateOf(4f) }
    var activityDays by remember { mutableFloatStateOf(4f) }
    val motivations = listOf("Reduce Stress", "Improve Focus", "Feel Healthier", "Sleep Better", "Be More Active")
    var motivation by remember { mutableStateOf("Reduce Stress") }

    val selectedGoalIds = remember { mutableStateListOf<String>() }
    val customGoals = remember { mutableStateListOf<WellnessGoal>() }
    var customGoalText by remember { mutableStateOf("") }
    var showCompletion by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> photoUri = uri }

    val completionScale by animateFloatAsState(
        targetValue = if (showCompletion) 1f else 0.7f,
        animationSpec = spring(dampingRatio = 0.55f),
        label = "complete"
    )

    if (showCompletion) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .scale(completionScale)
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(54.dp)
                    )
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    "Welcome to VOW OS, ${name.substringBefore(" ").ifBlank { "Friend" }}!",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Your Dynamic Wellness Index baseline is calibrated and ready.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        val allChosen = (suggestedGoals.filter { it.id in selectedGoalIds } + customGoals)
                        onFinish(
                            UserProfileData(
                                name = name.ifBlank { "Alex Rivera" },
                                age = ageText.toIntOrNull()?.coerceIn(13, 110) ?: 32,
                                photoUri = photoUri?.toString()
                            ),
                            allChosen
                        )
                    },
                    modifier = Modifier
                        .testTag("enter_dashboard_btn")
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Enter Personal Dashboard")
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        val allChosen = (suggestedGoals.filter { it.id in selectedGoalIds } + customGoals)
                        onFinish(
                            UserProfileData(
                                name = name.ifBlank { "Alex Rivera" },
                                age = ageText.toIntOrNull()?.coerceIn(13, 110) ?: 32,
                                photoUri = photoUri?.toString()
                            ),
                            allChosen
                        )
                        onOpenCalibration()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Optional Mood Calibration")
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { if (step > 1) step-- else onBack() }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text("Step $step of 3", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(48.dp))
        }

        LinearProgressIndicator(
            progress = { step / 3f },
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Spacer(Modifier.height(22.dp))

        when (step) {
            1 -> {
                VowCard(modifier = Modifier.widthIn(max = 520.dp), contentPadding = 20.dp) {
                    Text("Welcome & Profile", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Personalize your greeting and baseline identity.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(20.dp))
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .align(Alignment.CenterHorizontally)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoUri != null) {
                            AsyncImage(
                                model = photoUri,
                                contentDescription = "Selected profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                Icons.Rounded.Person,
                                contentDescription = "Add photo",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }
                    TextButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Choose Photo")
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Age") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = { step = 2 },
                        modifier = Modifier
                            .testTag("onboarding_next_1")
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Next: Wellness Baseline")
                    }
                }
            }

            2 -> {
                VowCard(modifier = Modifier.widthIn(max = 520.dp), contentPadding = 20.dp) {
                    Text("Baseline Assessment", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Quick sliders so Vee AI can tailor your starter goals.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    LabeledSlider("Energy Level", "${energy.roundToInt()} / 5", energy, 1f..5f, 3) { energy = it }
                    LabeledSlider("Stress Level", "${stress.roundToInt()} / 5", stress, 1f..5f, 3) { stress = it }
                    LabeledSlider("Sleep Quality", "${sleepQuality.roundToInt()} / 5", sleepQuality, 1f..5f, 3) { sleepQuality = it }
                    LabeledSlider("Active Days / Week", "${activityDays.roundToInt()} days", activityDays, 0f..7f, 6) { activityDays = it }

                    Spacer(Modifier.height(12.dp))
                    Text("Main Motivation", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        motivations.forEach { m ->
                            FilterChip(
                                selected = motivation == m,
                                onClick = { motivation = m },
                                label = { Text(m) }
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = {
                            val assessment = AssessmentData(
                                energyLevel = energy.roundToInt(),
                                stressLevel = stress.roundToInt(),
                                activityDays = activityDays.roundToInt(),
                                sleepQuality = sleepQuality.roundToInt(),
                                mainMotivation = motivation
                            )
                            onGenerateAiGoals(assessment)
                            step = 3
                        },
                        modifier = Modifier
                            .testTag("onboarding_next_2")
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Generate AI Goals")
                    }
                }
            }

            3 -> {
                VowCard(modifier = Modifier.widthIn(max = 520.dp), contentPadding = 20.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Suggested Weekly Goals", style = MaterialTheme.typography.titleLarge)
                        AiChipLabel("Gemini AI")
                    }
                    Spacer(Modifier.height(10.dp))

                    if (aiLoading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Spacer(Modifier.width(12.dp))
                            Text("Crafting tailored goals…", style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    if (aiError != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(aiError, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                IconButton(
                                    onClick = {
                                        onGenerateAiGoals(
                                            AssessmentData(
                                                energy.roundToInt(), stress.roundToInt(),
                                                activityDays.roundToInt(), sleepQuality.roundToInt(), motivation
                                            )
                                        )
                                    }
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Retry AI goals")
                                }
                            }
                        }
                    }

                    suggestedGoals.forEach { goal ->
                        val checked = goal.id in selectedGoalIds
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (checked) selectedGoalIds.remove(goal.id) else selectedGoalIds.add(goal.id)
                                },
                            color = if (checked) goal.pillar.color.copy(alpha = 0.12f) else VowTheme.colors.subtleSurface,
                            border = BorderStroke(
                                1.dp,
                                if (checked) goal.pillar.color else Color.Transparent
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (checked) goal.pillar.color else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(goal.description, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${goal.target} ${goal.unit} / week",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                PillarBadge(goal.pillar)
                            }
                        }
                    }

                    customGoals.forEach { g ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            color = VowTheme.colors.subtleSurface,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("• ${g.description}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                PillarBadge(g.pillar)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = customGoalText,
                            onValueChange = { customGoalText = it },
                            label = { Text("Add custom goal") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        IconButton(
                            onClick = {
                                if (customGoalText.isNotBlank()) {
                                    customGoals.add(
                                        WellnessGoal(
                                            id = UUID.randomUUID().toString(),
                                            description = customGoalText.trim(),
                                            pillar = WellnessPillar.Mind,
                                            target = 3,
                                            unit = "times",
                                            frequency = GoalFrequency.Weekly,
                                            progress = 0,
                                            lastUpdated = "Today"
                                        )
                                    )
                                    customGoalText = ""
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add custom goal")
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = { showCompletion = true },
                        modifier = Modifier
                            .testTag("onboarding_finish_btn")
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Finish Setup")
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range, steps = steps)
    }
}

@Composable
fun BiometricCaptureScreen(
    sentimentResult: String?,
    isLoading: Boolean,
    error: String?,
    onAnalyzeBitmap: (Bitmap) -> Unit,
    onClearResult: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    DisposableEffect(Unit) {
        onDispose { onClearResult() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1120))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Close", tint = Color.White)
            }
            Text("AI Sentiment Calibration", style = MaterialTheme.typography.titleMedium, color = Color.White)
            TextButton(onClick = onClose) {
                Text("Skip", color = Color(0xFF9CA3AF))
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Center your face to calibrate your baseline emotional mood using Gemini Vision.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFCBD5E1),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 320.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(32.dp))
                .background(Color(0xFF1F2937))
                .border(2.dp, Color(0xFF34D399).copy(alpha = 0.7f), RoundedCornerShape(32.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (hasPermission) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            previewViewRef = this
                            val providerFuture = ProcessCameraProvider.getInstance(ctx)
                            providerFuture.addListener({
                                runCatching {
                                    val provider = providerFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.setSurfaceProvider(surfaceProvider)
                                    }
                                    provider.unbindAll()
                                    provider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_FRONT_CAMERA,
                                        preview
                                    )
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = Color(0xFF34D399),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Camera permission is needed for live sentiment calibration.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                        Text("Enable Camera")
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        AnimatedVisibility(visible = isLoading) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color(0xFF34D399))
                Text("Analyzing expression…", color = Color.White)
            }
        }

        if (sentimentResult != null) {
            Surface(
                color = Color(0xFF10B981).copy(alpha = 0.2f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF34D399))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF34D399))
                    Text(
                        "Detected Mood: $sentimentResult",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }
        }

        if (error != null) {
            Text(
                error,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFF87171),
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.weight(1f))

        if (hasPermission) {
            Button(
                onClick = {
                    val bmp = previewViewRef?.bitmap
                    if (bmp != null) onAnalyzeBitmap(bmp)
                },
                enabled = !isLoading,
                modifier = Modifier
                    .testTag("capture_sentiment_btn")
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Analyze Mood Frame")
            }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onClose) {
            Text("Skip for now", color = Color(0xFFCBD5E1))
        }
    }
}
