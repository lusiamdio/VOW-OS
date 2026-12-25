package com.example.ui.personal

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.MindfulnessResource
import com.example.model.NotificationSettings
import com.example.model.PillarData
import com.example.model.TelehealthProfessional
import com.example.model.UserProfileData
import com.example.model.VeeChatMessage
import com.example.ui.components.AiChipLabel
import com.example.ui.components.PillarBadge
import com.example.ui.components.VowCard
import com.example.ui.theme.VowTheme
import kotlinx.coroutines.delay

@Composable
fun VeeCoachScreen(
    messages: List<VeeChatMessage>,
    isStreaming: Boolean,
    error: String?,
    onSendMessage: (String) -> Unit,
    onAddSuggestedGoal: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val ext = VowTheme.colors

    LaunchedEffect(messages.size, messages.lastOrNull()?.text) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Vee AI Coach", style = MaterialTheme.typography.titleLarge)
                Text("Grounded in your live DWI & goals", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
            }
            AiChipLabel("Streaming")
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        color = if (msg.isUser) MaterialTheme.colorScheme.primary else ext.cardSurface,
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (msg.isUser) 18.dp else 4.dp,
                            bottomEnd = if (msg.isUser) 4.dp else 18.dp
                        ),
                        border = if (msg.isUser) null else BorderStroke(1.dp, ext.border.copy(alpha = 0.5f)),
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        if (msg.text.isEmpty() && !msg.isUser) {
                            Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Text("Thinking…", style = MaterialTheme.typography.bodySmall)
                            }
                        } else {
                            Text(
                                text = msg.text,
                                modifier = Modifier.padding(14.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) Color.White else ext.textPrimary
                            )
                        }
                    }

                    val goalCard = msg.suggestedGoal
                    if (goalCard != null) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier.widthIn(max = 300.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = goalCard.pillar.color.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, goalCard.pillar.color.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PillarBadge(goalCard.pillar)
                                    Text(goalCard.frequency.label, style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(goalCard.description, style = MaterialTheme.typography.titleSmall)
                                Text("${goalCard.target} ${goalCard.unit}", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = { onAddSuggestedGoal(msg.id) },
                                    enabled = !goalCard.added,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(if (goalCard.added) Icons.Rounded.Check else Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(if (goalCard.added) "Added ✓" else "Add Goal +")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (error != null) {
            Text(
                text = error,
                color = ext.alertCoral,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick = { onSendMessage("Suggest a goal ✨ based on my lowest pillar.") },
                label = { Text("Suggest a goal ✨") },
                leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp)) }
            )
            AssistChip(
                onClick = { onSendMessage("How can I recover better tonight?") },
                label = { Text("Sleep tip") }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Ask Vee anything…") },
                modifier = Modifier.weight(1f).testTag("vee_chat_input"),
                singleLine = true,
                shape = RoundedCornerShape(24.dp)
            )
            IconButton(
                onClick = {
                    if (input.isNotBlank()) {
                        onSendMessage(input)
                        input = ""
                    }
                },
                enabled = !isStreaming && input.isNotBlank(),
                modifier = Modifier
                    .testTag("vee_send_btn")
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message", tint = Color.White)
            }
        }
    }
}

@Composable
fun TelehealthDetailScreen(
    professional: TelehealthProfessional,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var booked by remember { mutableStateOf(false) }
    val ext = VowTheme.colors
    val preview = if (LocalInspectionMode.current) painterResource(professional.avatarRes) else null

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
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text("Specialist Profile", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.height(14.dp))
        AsyncImage(
            model = professional.avatarRes,
            contentDescription = professional.name,
            placeholder = preview,
            error = preview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(110.dp).clip(CircleShape)
        )
        Spacer(Modifier.height(12.dp))
        Text(professional.name, style = MaterialTheme.typography.headlineMedium)
        Text("${professional.specialty} • ${professional.credentials}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
            Text("${professional.rating} (${professional.reviews.size} verified reviews) • $${professional.ratePerHour}/hr", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(18.dp))

        VowCard(modifier = Modifier.widthIn(max = 560.dp)) {
            Text("About", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(professional.bio, style = MaterialTheme.typography.bodyMedium, color = ext.textSecondary)
            Spacer(Modifier.height(12.dp))
            Text("Specialties", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                professional.specialties.take(3).forEach { sp ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ext.subtleSurface)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(sp, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp), tint = ext.textSecondary)
                Text(professional.email, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp), tint = ext.textSecondary)
                Text(professional.phone, style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(12.dp))
        VowCard(modifier = Modifier.widthIn(max = 560.dp)) {
            Text("Patient Reviews", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            professional.reviews.forEach { rev ->
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Text("★ ${rev.rating} — ${rev.author}", style = MaterialTheme.typography.labelLarge)
                    Text("\"${rev.comment}\"", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = { booked = true },
            enabled = !booked,
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (booked) "Session Requested ✓" else "Book 45-Min Session ($${professional.ratePerHour})")
        }
    }
}

@Composable
fun PillarDetailDialog(
    pillarData: PillarData,
    onDismiss: () -> Unit,
    onAskCoach: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillarBadge(pillarData.pillar)
                Text("${pillarData.score} / 200", style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(pillarData.pillar.description, style = MaterialTheme.typography.bodyMedium)
                LinearProgressIndicator(
                    progress = { (pillarData.score / 200f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                    color = pillarData.pillar.color
                )
                pillarData.details?.let { d ->
                    Spacer(Modifier.height(4.dp))
                    Text("Body Pillar Breakdown", style = MaterialTheme.typography.titleSmall)
                    Text("• Sleep Recovery: ${d.sleepScore} / 70", style = MaterialTheme.typography.bodySmall)
                    Text("• Nutrition Quality: ${d.nutritionScore} / 65", style = MaterialTheme.typography.bodySmall)
                    Text("• Physical Activity: ${d.activityScore} / 65", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = onAskCoach) { Text("Ask Vee to Boost") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
fun BreathingExerciseDialog(onDismiss: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    var remaining by remember { mutableIntStateOf(60) }
    val cycleSecond = (60 - remaining) % 8
    val phase = when (cycleSecond) {
        in 0..3 -> "Inhale"
        4 -> "Hold"
        else -> "Exhale"
    }
    val targetScale = when (phase) {
        "Inhale" -> 1.18f
        "Hold" -> 1.18f
        else -> 0.72f
    }
    val animScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = if (phase == "Hold") 400 else 2800),
        label = "breathScale"
    )

    LaunchedEffect(Unit) {
        while (remaining > 0) {
            delay(1000)
            remaining--
            if ((60 - remaining) % 8 in listOf(0, 4, 5)) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("60-Second Reset (4-1-3)") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .scale(animScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFF34D399), Color(0xFF0EA5E9).copy(alpha = 0.55f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(phase, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = if (remaining > 0) "${remaining}s remaining" else "Complete — nicely done!",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
fun MindfulnessReaderDialog(
    resource: MindfulnessResource,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(resource.type.label, style = MaterialTheme.typography.labelSmall, color = resource.pillar.color)
                Text(resource.title, style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${resource.durationMinutes} min session", style = MaterialTheme.typography.labelMedium, color = VowTheme.colors.textSecondary)
                Text(resource.content, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("Complete Session") } }
    )
}

@Composable
fun ProfileManagementDialog(
    profile: UserProfileData,
    notifications: NotificationSettings,
    goalCount: Int,
    history: List<com.example.model.HistoricalRecord> = emptyList(),
    goals: List<com.example.model.WellnessGoal> = emptyList(),
    signedInEmail: String?,
    cloudSyncing: Boolean,
    lastCloudSync: String,
    onGoogleSignIn: () -> Unit,
    onSyncCloud: () -> Unit,
    onSaveProfile: (UserProfileData) -> Unit,
    onUpdateNotifications: (NotificationSettings) -> Unit,
    onSwitchToCorporate: () -> Unit,
    onLogout: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var exportingFormat by remember { mutableStateOf<String?>(null) }
    var exportStatus by remember { mutableStateOf<String?>(null) }

    var name by remember { mutableStateOf(profile.name) }
    var age by remember { mutableStateOf(profile.age.toString()) }
    var photoUri by remember { mutableStateOf(profile.photoUri) }
    var daily by remember { mutableStateOf(notifications.dailyReminder) }
    var motivation by remember { mutableStateOf(notifications.motivation) }
    var activity by remember { mutableStateOf(notifications.activity) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Profile & Settings") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier.size(54.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoUri != null) {
                            AsyncImage(photoUri, "Profile photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Change Photo")
                    }
                }
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true)
                OutlinedTextField(age, { age = it.filter(Char::isDigit).take(3) }, label = { Text("Age") }, singleLine = true)
                Text("Active goals tracked: $goalCount", style = MaterialTheme.typography.bodySmall, color = VowTheme.colors.textSecondary)

                // Cloud Sync section
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VowTheme.colors.subtleSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Cloud Backup (Firestore)", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (signedInEmail != null) "$signedInEmail • $lastCloudSync" else "Not signed in • Local storage active",
                            style = MaterialTheme.typography.labelSmall,
                            color = VowTheme.colors.textSecondary
                        )
                        if (signedInEmail == null) {
                            Button(
                                onClick = onGoogleSignIn,
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Sign In with Google") }
                        } else {
                            OutlinedButton(
                                onClick = onSyncCloud,
                                enabled = !cloudSyncing,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (cloudSyncing) CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(6.dp))
                                Text(if (cloudSyncing) "Syncing…" else "Sync & Restore")
                            }
                        }
                    }
                }

                // Export & Share section
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VowTheme.colors.subtleSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Export Wellness Report", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    if (exportingFormat != null) return@OutlinedButton
                                    exportingFormat = "PDF"
                                    exportStatus = null
                                    scope.launch {
                                        val res = com.example.system.ReportExporter.exportPersonalPdf(
                                            context = context,
                                            userName = profile.name,
                                            history = history,
                                            goals = goals
                                        )
                                        exportingFormat = null
                                        res.onSuccess { file ->
                                            val shared = com.example.system.ReportExporter.shareFile(
                                                context, file, "application/pdf", "Share Wellness PDF"
                                            )
                                            exportStatus = shared.fold(
                                                onSuccess = { "Ready: ${file.name}" },
                                                onFailure = { "Export failed: ${it.localizedMessage}" }
                                            )
                                        }.onFailure {
                                            exportStatus = "Export failed: ${it.localizedMessage}"
                                        }
                                    }
                                },
                                enabled = exportingFormat == null,
                                modifier = Modifier.weight(1f).testTag("export_personal_pdf_btn")
                            ) {
                                if (exportingFormat == "PDF") {
                                    CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                                } else {
                                    Text("Share PDF")
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    if (exportingFormat != null) return@OutlinedButton
                                    exportingFormat = "CSV"
                                    exportStatus = null
                                    scope.launch {
                                        val res = com.example.system.ReportExporter.exportPersonalCsv(
                                            context = context,
                                            userName = profile.name,
                                            history = history,
                                            goals = goals
                                        )
                                        exportingFormat = null
                                        res.onSuccess { file ->
                                            val shared = com.example.system.ReportExporter.shareFile(
                                                context, file, "text/csv", "Share Wellness CSV"
                                            )
                                            exportStatus = shared.fold(
                                                onSuccess = { "Ready: ${file.name}" },
                                                onFailure = { "Export failed: ${it.localizedMessage}" }
                                            )
                                        }.onFailure {
                                            exportStatus = "Export failed: ${it.localizedMessage}"
                                        }
                                    }
                                },
                                enabled = exportingFormat == null,
                                modifier = Modifier.weight(1f).testTag("export_personal_csv_btn")
                            ) {
                                if (exportingFormat == "CSV") {
                                    CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                                } else {
                                    Text("Share CSV")
                                }
                            }
                        }
                        exportStatus?.let { msg ->
                            Text(
                                msg,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.startsWith("Export failed")) VowTheme.colors.alertCoral else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Text("Notifications (WorkManager)", style = MaterialTheme.typography.titleSmall)
                ToggleRow("Daily 8:00 PM Reminder", daily) { daily = it }
                ToggleRow("Motivation Prompts", motivation) { motivation = it }
                ToggleRow("Activity Alerts", activity) { activity = it }

                OutlinedButton(
                    onClick = onSwitchToCorporate,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Business, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Switch to Corporate Console")
                }
                TextButton(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = VowTheme.colors.alertCoral, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Log Out", color = VowTheme.colors.alertCoral)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSaveProfile(profile.copy(name = name.ifBlank { profile.name }, age = age.toIntOrNull() ?: profile.age, photoUri = photoUri))
                onUpdateNotifications(NotificationSettings(daily, motivation, activity))
                onDismiss()
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
