package com.example.ui.corporate

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.SeedData
import com.example.model.CorporatePlan
import com.example.model.ReportConfig
import com.example.ui.VowUiState
import com.example.ui.components.AiChipLabel
import com.example.ui.components.DepartmentHeatmap
import com.example.ui.components.RiskStratificationBar
import com.example.ui.components.StatusDot
import com.example.ui.components.VowBrandLogo
import com.example.ui.components.VowCard
import com.example.ui.theme.CorpPrimaryIndigo
import com.example.ui.theme.VowTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private enum class CorpTab(val title: String, val icon: ImageVector, val minTier: Int) {
    Dashboard("Dashboard", Icons.Rounded.Dashboard, 1),
    Analytics("Analytics", Icons.Rounded.BarChart, 2),
    Strategy("Strategy", Icons.Rounded.Lightbulb, 2),
    Integrations("Integrations", Icons.Rounded.Hub, 1),
    Admin("Admin", Icons.Rounded.Settings, 2)
}

@Composable
fun CorporateDashboardScreen(
    state: VowUiState,
    onChangePlan: (CorporatePlan) -> Unit,
    onOpenSmartwatch: () -> Unit,
    onSwitchToPersonal: () -> Unit,
    onLogout: () -> Unit,
    onRefreshInsights: () -> Unit,
    onGenerateSurvey: (String) -> Unit,
    onExplainTerm: (String) -> Unit,
    onClearTerm: () -> Unit,
    onCreateReport: (ReportConfig) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var showUpgradeModal by remember { mutableStateOf(false) }
    var showReportModal by remember { mutableStateOf(false) }
    var showAskVeeModal by remember { mutableStateOf(false) }
    var showChallengeModal by remember { mutableStateOf(false) }
    var showStrategyModal by remember { mutableStateOf(false) }
    var showInviteAdminModal by remember { mutableStateOf(false) }
    var showBrandingModal by remember { mutableStateOf(false) }
    var showComplianceModal by remember { mutableStateOf(false) }
    var customCampaigns by remember { mutableStateOf(SeedData.campaigns) }
    var playbooks by remember { mutableStateOf(listOf("Async focus mornings (Mind)", "No-meeting Friday afternoons (Emotion)")) }
    var admins by remember { mutableStateOf(listOf("jordan@aetherlabs.io • Owner")) }
    var orgBrandName by remember { mutableStateOf(SeedData.companySummary.companyName) }
    var orgAccentHex by remember { mutableStateOf(0xFF4F46E5L) }

    val plan = state.preferences.corporatePlan
    val ext = VowTheme.colors
    val inf = rememberInfiniteTransition(label = "alertPulse")
    val alertAlpha by inf.animateFloat(
        0.5f, 1f,
        infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "a"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Persistent Corporate Top Bar
        Surface(
            color = ext.cardSurface,
            border = BorderStroke(0.5.dp, ext.border.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VowBrandLogo(iconSize = 26.dp)
                        Surface(
                            modifier = Modifier
                                .testTag("corp_plan_chip")
                                .clip(RoundedCornerShape(50))
                                .clickable { showUpgradeModal = true },
                            color = CorpPrimaryIndigo.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, CorpPrimaryIndigo.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                plan.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFC7D2FE),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .alpha(alertAlpha)
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(ext.alertCoral.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Warning, contentDescription = "AI burnout alert", tint = ext.alertCoral, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onOpenSmartwatch) {
                            Icon(Icons.Rounded.Watch, contentDescription = "Smartwatch Mode", tint = Color(0xFF34D399))
                        }
                        IconButton(onClick = onSwitchToPersonal) {
                            Icon(Icons.Rounded.Person, contentDescription = "Switch to Personal mode")
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .clickable { showAskVeeModal = true },
                        color = ext.subtleSurface,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF818CF8), modifier = Modifier.size(15.dp))
                            Text("Ask Vee about terms or metrics…", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                        }
                    }
                    Button(
                        onClick = { showReportModal = true },
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CorpPrimaryIndigo),
                        modifier = Modifier.testTag("new_report_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Report", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // 5-Tab Bar
        ScrollableTabRow(
            selectedTabIndex = activeTab,
            edgePadding = 12.dp,
            containerColor = ext.cardSurface,
            contentColor = Color(0xFF818CF8)
        ) {
            CorpTab.entries.forEachIndexed { idx, tab ->
                val locked = plan.tierRank < tab.minTier
                Tab(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    modifier = Modifier.testTag("corp_tab_${tab.title.lowercase()}"),
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(if (locked) Icons.Rounded.Lock else tab.icon, contentDescription = null, modifier = Modifier.size(15.dp))
                            Text(tab.title, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                )
            }
        }

        // Content Area
        val currentTab = CorpTab.entries[activeTab]
        if (plan.tierRank < currentTab.minTier) {
            UpgradeGateCard(
                featureName = currentTab.title,
                requiredPlan = "Professional",
                onUpgradeClick = { showUpgradeModal = true }
            )
        } else {
            when (currentTab) {
                CorpTab.Dashboard -> CorporateOverviewTab(
                    state = state,
                    plan = plan,
                    campaigns = customCampaigns,
                    orgName = orgBrandName,
                    onOpenChallengeCreator = { showChallengeModal = true },
                    onRefreshInsights = onRefreshInsights,
                    onGenerateSurvey = onGenerateSurvey,
                    onUpgradeClick = { showUpgradeModal = true }
                )
                CorpTab.Analytics -> CorporateAnalyticsTab(plan = plan, onExplainTerm = onExplainTerm)
                CorpTab.Strategy -> CorporateStrategyTab(
                    plan = plan,
                    playbooks = playbooks,
                    onOpenStrategyBuilder = { showStrategyModal = true }
                )
                CorpTab.Integrations -> CorporateIntegrationsTab(plan = plan)
                CorpTab.Admin -> CorporateAdminTab(
                    plan = plan,
                    reports = state.generatedReports,
                    insights = state.corporateInsights,
                    admins = admins,
                    brandName = orgBrandName,
                    brandAccentHex = orgAccentHex,
                    onOpenInviteAdmin = { showInviteAdminModal = true },
                    onOpenBranding = { showBrandingModal = true },
                    onOpenCompliance = { showComplianceModal = true },
                    onOpenUpgrade = { showUpgradeModal = true },
                    onLogout = onLogout
                )
            }
        }
    }

    if (showChallengeModal) {
        ChallengeCreatorDialog(
            onCreate = { camp ->
                customCampaigns = listOf(camp) + customCampaigns
                showChallengeModal = false
            },
            onDismiss = { showChallengeModal = false }
        )
    }

    if (showStrategyModal) {
        StrategyBuilderDialog(
            onSave = { title, pillar ->
                playbooks = listOf("$title (${pillar.displayName})") + playbooks
                showStrategyModal = false
            },
            onDismiss = { showStrategyModal = false }
        )
    }

    if (showInviteAdminModal) {
        MultiAdminInviteDialog(
            onInvite = { email, role ->
                if (email.isNotBlank()) admins = admins + "$email • $role"
                showInviteAdminModal = false
            },
            onDismiss = { showInviteAdminModal = false }
        )
    }

    if (showBrandingModal) {
        BrandingStudioDialog(
            initialOrgName = orgBrandName,
            initialAccentHex = orgAccentHex,
            onApply = { name, hex ->
                orgBrandName = name
                orgAccentHex = hex
                showBrandingModal = false
            },
            onDismiss = { showBrandingModal = false }
        )
    }

    if (showComplianceModal) {
        ComplianceAuditDialog(onDismiss = { showComplianceModal = false })
    }

    if (showUpgradeModal) {
        AlertDialog(
            onDismissRequest = { showUpgradeModal = false },
            title = { Text("Switch Corporate Plan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CorporatePlan.entries.forEach { p ->
                        val selected = p == plan
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onChangePlan(p)
                                    showUpgradeModal = false
                                },
                            color = if (selected) CorpPrimaryIndigo.copy(alpha = 0.24f) else ext.subtleSurface,
                            border = BorderStroke(1.dp, if (selected) CorpPrimaryIndigo else Color.Transparent)
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.label, style = MaterialTheme.typography.titleSmall)
                                    Text("${p.priceText} • ${p.userLimit}", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                                }
                                if (selected) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF34D399))
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showUpgradeModal = false }) { Text("Close") } }
        )
    }

    if (showReportModal) {
        CreateReportDialog(
            onCreate = {
                onCreateReport(it)
                showReportModal = false
            },
            onDismiss = { showReportModal = false }
        )
    }

    if (showAskVeeModal) {
        var term by remember { mutableStateOf("Burnout Risk Index") }
        AlertDialog(
            onDismissRequest = {
                onClearTerm()
                showAskVeeModal = false
            },
            title = { Text("Ask Vee • Enterprise Glossary") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(term, { term = it }, label = { Text("Term or metric") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("Burnout Risk Index", "Wellness ROI", "Organizational Energy Map").forEach { t ->
                            FilterChip(selected = term == t, onClick = { term = t }, label = { Text(t) })
                        }
                    }
                    if (state.enterpriseTermLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    } else if (state.enterpriseTermExplanation != null) {
                        Surface(color = ext.subtleSurface, shape = RoundedCornerShape(10.dp)) {
                            Text(state.enterpriseTermExplanation, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { onExplainTerm(term) }) { Text("Explain") }
            },
            dismissButton = {
                TextButton(onClick = {
                    onClearTerm()
                    showAskVeeModal = false
                }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun UpgradeGateCard(
    featureName: String,
    requiredPlan: String,
    onUpgradeClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        VowCard(modifier = Modifier.widthIn(max = 420.dp), contentPadding = 24.dp) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(40.dp).align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(12.dp))
            Text("$featureName requires $requiredPlan+", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            Text(
                "Unlock predictive burnout analytics, department heatmaps, ROI modeling, and multi-admin governance.",
                style = MaterialTheme.typography.bodySmall,
                color = VowTheme.colors.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onUpgradeClick,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CorpPrimaryIndigo)
            ) {
                Text("Upgrade Plan")
            }
        }
    }
}

@Composable
private fun CorporateOverviewTab(
    state: VowUiState,
    plan: CorporatePlan,
    campaigns: List<com.example.model.WellnessCampaign>,
    orgName: String,
    onOpenChallengeCreator: () -> Unit,
    onRefreshInsights: () -> Unit,
    onGenerateSurvey: (String) -> Unit,
    onUpgradeClick: () -> Unit
) {
    val summary = SeedData.companySummary
    val ext = VowTheme.colors
    var surveyTopic by remember { mutableStateOf("Hybrid meeting fatigue") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // KPI Summary Row
        item {
            Row(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Company DWI", "${summary.overallDwi}", "+${summary.deltaMonth} mo", Color(0xFF3B82F6), Modifier.weight(1f))
                KpiCard("Participation", "${summary.participationRate}%", "Active", Color(0xFF10B981), Modifier.weight(1f))
                KpiCard("Employees", "${summary.employeeCount}", orgName.substringBefore(" "), Color(0xFFF59E0B), Modifier.weight(1f))
            }
        }

        // Predictive Insights (Pro+) vs Vee Lite (Starter)
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                if (plan == CorporatePlan.STARTER) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Vee Lite Assistant", style = MaterialTheme.typography.titleLarge)
                        AiChipLabel("Starter")
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Your organization averages 768 DWI. Upgrade to Professional for predictive burnout alerts and department benchmarking.", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = onUpgradeClick) { Text("Unlock Predictive Insights") }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Predictive Insights", style = MaterialTheme.typography.titleLarge)
                            AiChipLabel("Gemini")
                        }
                        IconButton(onClick = onRefreshInsights, enabled = !state.corporateInsightsLoading) {
                            if (state.corporateInsightsLoading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            else Icon(Icons.Rounded.Refresh, contentDescription = "Refresh predictive insights")
                        }
                    }
                    if (state.corporateInsightsError != null) {
                        Text(state.corporateInsightsError, style = MaterialTheme.typography.bodySmall, color = ext.alertCoral)
                    }
                    state.corporateInsights.forEach { ins ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            color = ext.subtleSurface,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(ins.text, style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(4.dp))
                                Text("${ins.confidence}% confidence • ${ins.impact} impact", style = MaterialTheme.typography.labelSmall, color = Color(0xFF818CF8))
                            }
                        }
                    }
                }
            }
        }

        // Pillar Breakdown
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Text("Company Pillar Scores", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                summary.pillars.forEach { p ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(p.pillar.displayName, style = MaterialTheme.typography.labelLarge)
                            Text("${p.score} / 200", style = MaterialTheme.typography.labelMedium, color = p.pillar.color)
                        }
                        Spacer(Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { p.score / 200f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = p.pillar.color,
                            trackColor = p.pillar.color.copy(alpha = 0.16f)
                        )
                    }
                }
            }
        }

        // Population Risk Stratification
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Text("Population Risk Stratification", style = MaterialTheme.typography.titleLarge)
                Text("Anonymized burnout & stress distribution", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                Spacer(Modifier.height(12.dp))
                RiskStratificationBar(SeedData.riskData)
            }
        }

        // Active Campaigns + Challenge Creator
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Active Programs", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onOpenChallengeCreator) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("New Challenge")
                    }
                }
                Spacer(Modifier.height(6.dp))
                campaigns.forEach { c ->
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(c.title, style = MaterialTheme.typography.titleSmall)
                            Text("${(c.progress * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = Color(0xFF34D399))
                        }
                        Text("${c.subtitle} • ${c.participants} joined • ${c.daysRemaining}d left", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                        Spacer(Modifier.height(5.dp))
                        LinearProgressIndicator(
                            progress = { c.progress },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                            color = Color(0xFF34D399)
                        )
                    }
                }
            }
        }

        // Team Pulse Survey Generator
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Team Pulse Surveys", style = MaterialTheme.typography.titleLarge)
                    AiChipLabel("Gemini")
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(surveyTopic, { surveyTopic = it }, label = { Text("Topic") }, modifier = Modifier.weight(1f), singleLine = true)
                    Button(onClick = { onGenerateSurvey(surveyTopic) }, enabled = !state.surveyLoading) {
                        if (state.surveyLoading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                        else Text("Generate")
                    }
                }
                if (state.surveyError != null) {
                    Text(state.surveyError, style = MaterialTheme.typography.bodySmall, color = ext.alertCoral, modifier = Modifier.padding(top = 6.dp))
                }
                Spacer(Modifier.height(8.dp))
                state.surveyQuestions.forEachIndexed { idx, q ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        color = ext.subtleSurface,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Q${idx + 1} • ${q.type.name}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF818CF8))
                            Text(q.prompt, style = MaterialTheme.typography.bodySmall)
                            if (q.options.isNotEmpty()) {
                                Text(q.options.joinToString(" • "), style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                            }
                        }
                    }
                }
            }
        }

        // Challenge Leaderboard (Pro+)
        if (plan.tierRank >= 2) {
            item {
                VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                    Text("Challenge Leaderboard", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    SeedData.leaderboard.forEach { u ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("#${u.rank}", style = MaterialTheme.typography.titleMedium, color = Color(0xFFF59E0B), modifier = Modifier.width(34.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(u.name, style = MaterialTheme.typography.titleSmall)
                                Text("${u.department} • ${u.streakDays}d streak", style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                            }
                            Text("${u.dwiScore}", style = MaterialTheme.typography.titleMedium, color = Color(0xFF34D399))
                        }
                    }
                }
            }
        }

        // Enterprise-only Row with Custom Canvas Visualizations
        if (plan == CorporatePlan.ENTERPRISE) {
            item {
                VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                    AiChipLabel("Enterprise Command")
                    Spacer(Modifier.height(8.dp))
                    Text("Organizational Energy Map", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    com.example.ui.components.OrganizationalEnergyMap(SeedData.departments)
                    Spacer(Modifier.height(16.dp))
                    Text("Corporate Wellness Fingerprint", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    com.example.ui.components.CorporateWellnessFingerprint(summary.pillars)
                }
            }
        }
    }
}

@Composable
private fun CorporateAnalyticsTab(plan: CorporatePlan, onExplainTerm: (String) -> Unit) {
    val ext = VowTheme.colors
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Text("ROI Dashboard", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiCard("Turnover", "$412K", "Saved/yr", Color(0xFF10B981), Modifier.weight(1f))
                    KpiCard("Productivity", "+11.4%", "Output", Color(0xFF3B82F6), Modifier.weight(1f))
                    KpiCard("Overall ROI", "3.8x", "Return", Color(0xFFF59E0B), Modifier.weight(1f))
                }
            }
        }
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Department Heatmap", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = { onExplainTerm("Department Wellness Heatmap") }) {
                        Icon(Icons.Rounded.HelpOutline, contentDescription = "Explain heatmap")
                    }
                }
                DepartmentHeatmap(SeedData.departments)
            }
        }
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Text("Biometric Trends (Sleep vs Stress)", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                com.example.ui.components.BiometricDualLineChart(SeedData.biometricTrends)
            }
        }
        if (plan == CorporatePlan.ENTERPRISE) {
            item {
                VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                    AiChipLabel("Enterprise")
                    Spacer(Modifier.height(6.dp))
                    Text("Predictive Workforce Analytics", style = MaterialTheme.typography.titleMedium)
                    Text("90-day attrition probability dropped 4.2% across high-adoption hybrid pods.", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun CorporateStrategyTab(
    plan: CorporatePlan,
    playbooks: List<String>,
    onOpenStrategyBuilder: () -> Unit
) {
    var headcount by remember { mutableFloatStateOf(340f) }
    val estimatedSavings = (headcount * 1210f).roundToInt()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Text("Interactive ROI Calculator", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text("Employees: ${headcount.roundToInt()}", style = MaterialTheme.typography.titleSmall)
                Slider(headcount, { headcount = it }, valueRange = 50f..2000f)
                Text(
                    "Projected Annual Return: $${"%,d".format(estimatedSavings)}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF34D399)
                )
            }
        }
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Strategy Playbooks", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onOpenStrategyBuilder) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Add")
                    }
                }
                playbooks.forEach { pb ->
                    Text("• $pb", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
                }
            }
        }
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Text("Incentives & Rewards Ecosystem", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                SeedData.incentives.forEach { inc ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(inc.title, style = MaterialTheme.typography.titleSmall)
                            Text("${inc.category} • ${inc.participants} enrolled", style = MaterialTheme.typography.bodySmall, color = VowTheme.colors.textSecondary)
                        }
                        Text("${inc.points} pts", style = MaterialTheme.typography.labelLarge, color = Color(0xFFF59E0B))
                    }
                }
            }
        }
        if (plan == CorporatePlan.ENTERPRISE) {
            item {
                VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                    AiChipLabel("Vee Enterprise Co-Pilot")
                    Spacer(Modifier.height(6.dp))
                    Text("Strategic Playbook Ready", style = MaterialTheme.typography.titleMedium)
                    Text("Recommended Q1 initiative: Launch async focus mornings for Engineering and Sales pods.", style = MaterialTheme.typography.bodySmall, color = VowTheme.colors.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun CorporateIntegrationsTab(plan: CorporatePlan) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Text("Benefits Hub", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                SeedData.benefitProviders.forEach { bp ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bp.name, style = MaterialTheme.typography.titleSmall)
                            Text("${bp.category} • ${bp.enrollmentRate}% enrolled", style = MaterialTheme.typography.bodySmall, color = VowTheme.colors.textSecondary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            StatusDot(Color(0xFF10B981))
                            Text(bp.status, style = MaterialTheme.typography.labelSmall, color = Color(0xFF10B981))
                        }
                    }
                }
            }
        }
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Text("Connected Platforms", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text("• Slack & Microsoft Teams (Lite)", style = MaterialTheme.typography.bodyMedium)
                Text("• Workday / BambooHR HRIS ${if (plan.tierRank >= 2) "(Active)" else "(Pro+)"}", style = MaterialTheme.typography.bodyMedium)
                Text("• Advanced REST/SDK Data Bridge ${if (plan == CorporatePlan.ENTERPRISE) "(Active)" else "(Enterprise)"}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun CorporateAdminTab(
    plan: CorporatePlan,
    reports: List<ReportConfig>,
    insights: List<com.example.model.PredictiveInsight>,
    admins: List<String>,
    brandName: String,
    brandAccentHex: Long,
    onOpenInviteAdmin: () -> Unit,
    onOpenBranding: () -> Unit,
    onOpenCompliance: () -> Unit,
    onOpenUpgrade: () -> Unit,
    onLogout: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var exportingKey by remember { mutableStateOf<String?>(null) }
    var exportFeedback by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Text("Generated Reports", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Export branded executive PDFs or RFC 4180 CSV datasets to share securely.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VowTheme.colors.textSecondary
                )
                exportFeedback?.let { msg ->
                    Spacer(Modifier.height(6.dp))
                    Text(
                        msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (msg.startsWith("Export failed")) VowTheme.colors.alertCoral else Color(0xFF34D399)
                    )
                }
                Spacer(Modifier.height(8.dp))
                reports.forEachIndexed { idx, r ->
                    val pdfKey = "pdf_$idx"
                    val csvKey = "csv_$idx"
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, tint = Color(0xFF818CF8))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(r.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${r.reportType} • ${r.dateRange}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VowTheme.colors.textSecondary
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (exportingKey != null) return@OutlinedButton
                                    exportingKey = pdfKey
                                    exportFeedback = null
                                    scope.launch {
                                        val res = com.example.system.ReportExporter.exportCorporatePdf(
                                            context = context,
                                            report = r,
                                            orgName = brandName,
                                            plan = plan,
                                            summary = SeedData.companySummary,
                                            departments = SeedData.departments,
                                            risk = SeedData.riskData,
                                            trends = SeedData.biometricTrends,
                                            insights = insights,
                                            accentColorInt = brandAccentHex.toInt()
                                        )
                                        exportingKey = null
                                        res.onSuccess { file ->
                                            val shared = com.example.system.ReportExporter.shareFile(
                                                context, file, "application/pdf", "Share Executive PDF"
                                            )
                                            exportFeedback = shared.fold(
                                                onSuccess = { "Exported ${file.name}" },
                                                onFailure = { "Export failed: ${it.localizedMessage}" }
                                            )
                                        }.onFailure {
                                            exportFeedback = "Export failed: ${it.localizedMessage}"
                                        }
                                    }
                                },
                                enabled = exportingKey == null,
                                modifier = Modifier.weight(1f).testTag("export_corp_pdf_$idx")
                            ) {
                                if (exportingKey == pdfKey) {
                                    CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Share PDF")
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    if (exportingKey != null) return@OutlinedButton
                                    exportingKey = csvKey
                                    exportFeedback = null
                                    scope.launch {
                                        val res = com.example.system.ReportExporter.exportCorporateCsv(
                                            context = context,
                                            report = r,
                                            orgName = brandName,
                                            plan = plan,
                                            summary = SeedData.companySummary,
                                            departments = SeedData.departments,
                                            risk = SeedData.riskData,
                                            trends = SeedData.biometricTrends,
                                            insights = insights
                                        )
                                        exportingKey = null
                                        res.onSuccess { file ->
                                            val shared = com.example.system.ReportExporter.shareFile(
                                                context, file, "text/csv", "Share Report CSV"
                                            )
                                            exportFeedback = shared.fold(
                                                onSuccess = { "Exported ${file.name}" },
                                                onFailure = { "Export failed: ${it.localizedMessage}" }
                                            )
                                        }.onFailure {
                                            exportFeedback = "Export failed: ${it.localizedMessage}"
                                        }
                                    }
                                },
                                enabled = exportingKey == null,
                                modifier = Modifier.weight(1f).testTag("export_corp_csv_$idx")
                            ) {
                                if (exportingKey == csvKey) {
                                    CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Rounded.BarChart, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Share CSV")
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Multi-Admin Governance", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onOpenInviteAdmin) { Text("Invite +") }
                }
                admins.forEach { a ->
                    Text("• $a", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onOpenBranding, modifier = Modifier.weight(1f)) {
                        Text("Branding")
                    }
                    OutlinedButton(onClick = onOpenCompliance, modifier = Modifier.weight(1f)) {
                        Text("Privacy Audit")
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Workspace: $brandName • Accent #${brandAccentHex.toString(16).uppercase().takeLast(6)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(brandAccentHex)
                )
            }
        }
        item {
            VowCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = Color(0xFF34D399))
                    Text("Governance & Plan", style = MaterialTheme.typography.titleLarge)
                }
                Spacer(Modifier.height(8.dp))
                Text("Active Plan: ${plan.label} (${plan.priceText})", style = MaterialTheme.typography.bodyMedium)
                Text("Zero-trust anonymization enforced for cohorts under 5.", style = MaterialTheme.typography.bodySmall, color = VowTheme.colors.textSecondary)
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = onOpenUpgrade, modifier = Modifier.fillMaxWidth()) {
                    Text("Manage Subscription Tier")
                }
                Spacer(Modifier.height(6.dp))
                TextButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = VowTheme.colors.alertCoral, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sign Out", color = VowTheme.colors.alertCoral)
                }
            }
        }
    }
}

@Composable
private fun KpiCard(title: String, value: String, subtitle: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = VowTheme.colors.cardSurface,
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = VowTheme.colors.textSecondary)
            Text(value, style = MaterialTheme.typography.headlineMedium, color = color)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = VowTheme.colors.textSecondary)
        }
    }
}

@Composable
private fun CreateReportDialog(onCreate: (ReportConfig) -> Unit, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf("Monthly Wellness Briefing") }
    var type by remember { mutableStateOf("Executive Summary") }
    var includeAi by remember { mutableStateOf(true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Corporate Report") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(title, { title = it }, label = { Text("Report title") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Executive Summary", "Burnout Risk").forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Include Gemini AI Summary", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = includeAi, onCheckedChange = { includeAi = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onCreate(ReportConfig(title.ifBlank { "Custom Report" }, type, "Last 30 Days", listOf("All Departments"), includeAi))
            }) { Text("Generate Report") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
