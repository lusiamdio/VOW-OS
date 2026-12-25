package com.example.ui.corporate

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.WellnessCampaign
import com.example.model.WellnessPillar
import com.example.ui.theme.VowTheme

@Composable
fun ChallengeCreatorDialog(
    onCreate: (WellnessCampaign) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("10k Steps Spring Sprint") }
    var subtitle by remember { mutableStateOf("Cross-team daily movement goal") }
    var days by remember { mutableStateOf("14") }
    var targetParticipants by remember { mutableStateOf("180") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Team Challenge") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(title, { title = it }, label = { Text("Challenge title") }, singleLine = true)
                OutlinedTextField(subtitle, { subtitle = it }, label = { Text("Goal description") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        days, { days = it.filter(Char::isDigit).take(3) },
                        label = { Text("Duration (d)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        targetParticipants, { targetParticipants = it.filter(Char::isDigit).take(4) },
                        label = { Text("Seats") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    onCreate(
                        WellnessCampaign(
                            title = title.trim(),
                            subtitle = subtitle.trim().ifBlank { "Company-wide challenge" },
                            progress = 0.08f,
                            participants = targetParticipants.toIntOrNull() ?: 50,
                            daysRemaining = days.toIntOrNull() ?: 14
                        )
                    )
                }
            }) { Text("Launch Challenge") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun StrategyBuilderDialog(
    onSave: (title: String, pillar: WellnessPillar) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("Async Focus Mornings") }
    var pillar by remember { mutableStateOf(WellnessPillar.Mind) }
    var note by remember { mutableStateOf("No recurring meetings before 11:00 AM twice weekly.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Wellness Strategy Builder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(title, { title = it }, label = { Text("Initiative title") }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("Playbook action") }, minLines = 2)
                Text("Target Pillar", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    WellnessPillar.entries.take(3).forEach { p ->
                        FilterChip(pillar == p, { pillar = p }, { Text(p.displayName, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    WellnessPillar.entries.drop(3).forEach { p ->
                        FilterChip(pillar == p, { pillar = p }, { Text(p.displayName, style = MaterialTheme.typography.labelSmall) })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(title.ifBlank { "Wellness Initiative" }, pillar) }) {
                Text("Add to Playbook")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun MultiAdminInviteDialog(
    onInvite: (email: String, role: String) -> Unit,
    onDismiss: () -> Unit
) {
    var email by remember { mutableStateOf("maya.chen@aetherlabs.io") }
    var role by remember { mutableStateOf("Wellness Admin") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Invite Admin Collaborator") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(email, { email = it }, label = { Text("Work email") }, singleLine = true)
                Text("Role Permissions", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Wellness Admin", "HR Analyst", "Read-Only Exec").forEach { r ->
                        FilterChip(role == r, { role = r }, { Text(r, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Text("All admins enforce k-anonymity thresholds (>= 5 cohort members).", style = MaterialTheme.typography.bodySmall, color = VowTheme.colors.textSecondary)
            }
        },
        confirmButton = {
            Button(onClick = { onInvite(email.trim(), role) }) { Text("Send Invite") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun BrandingStudioDialog(
    initialOrgName: String,
    initialAccentHex: Long,
    onApply: (orgName: String, accentHex: Long) -> Unit,
    onDismiss: () -> Unit
) {
    var orgName by remember { mutableStateOf(initialOrgName) }
    var accent by remember { mutableStateOf(initialAccentHex) }
    val swatches = listOf(0xFF4F46E5L, 0xFF10B981L, 0xFF0EA5E9L, 0xFFF59E0BL, 0xFF8B5CF6L)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Branding Studio") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(orgName, { orgName = it }, label = { Text("Organization Label") }, singleLine = true)
                Text("Workspace Accent", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    swatches.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .clickable { accent = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (accent == hex) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(accent).copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color(accent)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Preview • ${orgName.ifBlank { "Aether Labs" }}",
                        modifier = Modifier.padding(12.dp),
                        color = Color(accent),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onApply(orgName.ifBlank { initialOrgName }, accent) }) { Text("Apply Brand") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ComplianceAuditDialog(onDismiss: () -> Unit) {
    var kAnon by remember { mutableStateOf(true) }
    var gdpr by remember { mutableStateOf(true) }
    var soc2 by remember { mutableStateOf(true) }
    var hipaa by remember { mutableStateOf(true) }
    val score = listOf(kAnon, gdpr, soc2, hipaa).count { it } * 25

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Compliance & Privacy Audit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Readiness Score: $score / 100", style = MaterialTheme.typography.titleMedium, color = Color(0xFF34D399))
                AuditToggle("Cohort k-Anonymity (n >= 5)", kAnon) { kAnon = it }
                AuditToggle("GDPR Right-to-Erasure", gdpr) { gdpr = it }
                AuditToggle("SOC 2 Type II Encryption", soc2) { soc2 = it }
                AuditToggle("HIPAA De-Identification", hipaa) { hipaa = it }
                Spacer(Modifier.height(4.dp))
                Text("All aggregate dashboards automatically suppress personal biometric identifiers.", style = MaterialTheme.typography.bodySmall, color = VowTheme.colors.textSecondary)
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
private fun AuditToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
