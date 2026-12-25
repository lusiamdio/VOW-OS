package com.example.ui.entry

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CorporatePlan
import com.example.ui.components.VowBrandLogo
import com.example.ui.components.VowCard
import com.example.ui.theme.PillarBodyColor
import com.example.ui.theme.PillarEmotionColor
import com.example.ui.theme.PillarEnvironmentColor
import com.example.ui.theme.PillarMindColor
import com.example.ui.theme.PillarSocialColor
import com.example.ui.theme.VowTheme
import kotlinx.coroutines.launch

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onQuickPersonalDemo: () -> Unit,
    onQuickCorporateDemo: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_welcome_hero)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1120))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VowBrandLogo(showWordmark = false, iconSize = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "VOW OS",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color.White,
                            letterSpacing = 1.4.sp
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        "DWI 0–1000",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF34D399))
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_welcome_hero,
                    contentDescription = "Luminous five-pillar Dynamic Wellness Ring illustration",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xAA0B1120))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "Mind" to PillarMindColor,
                        "Body" to PillarBodyColor,
                        "Emotion" to PillarEmotionColor,
                        "Env" to PillarEnvironmentColor,
                        "Social" to PillarSocialColor
                    ).forEach { (label, color) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(color.copy(alpha = 0.24f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = "Holistic Vitality,\nQuantified in Real Time",
                style = MaterialTheme.typography.headlineLarge.copy(
                    color = Color.White,
                    fontSize = 30.sp,
                    lineHeight = 36.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "One Dynamic Wellness Index across Mind, Body, Emotion, Environment & Social—powered by Vee AI and paired with your smartwatch.",
                style = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFCBD5E1)),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 460.dp)
            )

            Spacer(Modifier.height(28.dp))

            Button(
                onClick = onGetStarted,
                modifier = Modifier
                    .testTag("get_started_button")
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Text(
                    "Get Started",
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                )
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color.White)
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onQuickPersonalDemo,
                    modifier = Modifier
                        .testTag("quick_personal_btn")
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                ) {
                    Text("Personal Demo", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onQuickCorporateDemo,
                    modifier = Modifier
                        .testTag("quick_corporate_btn")
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFF818CF8).copy(alpha = 0.6f))
                ) {
                    Text("Corporate Demo", color = Color(0xFFC7D2FE), style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Watch, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
                Text(
                    "Wear OS companion & smartwatch preview included",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}

@Composable
fun RoleSelectionScreen(
    onBack: () -> Unit,
    onSelectPersonal: () -> Unit,
    onSelectCorporate: () -> Unit
) {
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
            Spacer(Modifier.width(4.dp))
            VowBrandLogo(iconSize = 28.dp)
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "Choose your experience",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Tailored dashboards for personal mastery or organization-wide wellbeing.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 420.dp)
        )

        Spacer(Modifier.height(28.dp))

        RoleCard(
            title = "For Individuals",
            subtitle = "Personal Dynamic Wellness Index, daily check-ins, Vee AI Coach, nutrition, telehealth & smartwatch companion.",
            badge = "Light & Dark Themes",
            icon = Icons.Rounded.Person,
            accent = PillarEnvironmentColor,
            tag = "role_personal_card",
            onClick = onSelectPersonal
        )
        Spacer(Modifier.height(16.dp))
        RoleCard(
            title = "For Organizations",
            subtitle = "Anonymized workforce DWI analytics, predictive burnout insights, ROI dashboards, pulse surveys & team challenges.",
            badge = "Starter • Pro • Enterprise",
            icon = Icons.Rounded.Business,
            accent = Color(0xFF4F46E5),
            tag = "role_corporate_card",
            onClick = onSelectCorporate
        )
    }
}

@Composable
private fun RoleCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    val ext = VowTheme.colors
    Surface(
        modifier = Modifier
            .testTag(tag)
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = ext.cardSurface,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f)),
        shadowElevation = if (ext.isDark) 0.dp else 3.dp
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accent.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(badge, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(title, style = MaterialTheme.typography.headlineMedium, color = ext.textPrimary)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = ext.textSecondary)
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Continue",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun CorporatePricingScreen(
    onBack: () -> Unit,
    onSelectPlan: (CorporatePlan) -> Unit,
    onSignInCorporate: () -> Unit
) {
    val tiers = listOf(
        Triple(
            CorporatePlan.STARTER,
            false,
            listOf(
                "Basic Wellness Index Dashboard",
                "Anonymized Profiles & Engagement Tracker",
                "Team Pulse Surveys & Basic Reports (PDF/CSV)",
                "Lite Integrations (Slack, Teams)",
                "Vee Lite AI Assistant"
            )
        ),
        Triple(
            CorporatePlan.PROFESSIONAL,
            true,
            listOf(
                "Everything in Starter + Full DWI",
                "Wellness Strategy Builder & ROI Calculator",
                "Predictive Burnout Detection & AI Reports",
                "Advanced Analytics & HRIS Integrations",
                "Team Challenges & Rewards Ecosystem"
            )
        ),
        Triple(
            CorporatePlan.ENTERPRISE,
            false,
            listOf(
                "Everything in Pro + Organizational Energy Map",
                "Corporate Wellness Fingerprint",
                "Executive Command & Predictive Analytics",
                "AI Strategy Co-Pilot & Advanced API/SDK",
                "Global Wellness Compliance & Privacy Audit"
            )
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111827))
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
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            TextButton(onClick = onSignInCorporate) {
                Text("Corporate Login", color = Color(0xFF818CF8))
            }
        }

        Text(
            "Corporate Plans",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Scale holistic wellbeing across every team and department.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF9CA3AF),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))

        tiers.forEach { (plan, popular, features) ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(bottom = 14.dp),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF1F2937),
                border = BorderStroke(
                    if (popular) 2.dp else 1.dp,
                    if (popular) Color(0xFF4F46E5) else Color(0xFF374151)
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(plan.label, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        if (popular) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFF4F46E5))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(12.dp))
                                Text("Most Popular", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(plan.priceText, style = MaterialTheme.typography.headlineMedium, color = Color(0xFF818CF8))
                    Text(plan.userLimit, style = MaterialTheme.typography.bodySmall, color = Color(0xFF9CA3AF))
                    Spacer(Modifier.height(14.dp))
                    features.forEach { feat ->
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(feat, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE5E7EB))
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { onSelectPlan(plan) },
                        modifier = Modifier
                            .testTag("select_plan_${plan.name.lowercase()}")
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (popular) Color(0xFF4F46E5) else Color(0xFF374151)
                        )
                    ) {
                        Text("Start with ${plan.label}", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun AuthScreen(
    isCorporate: Boolean,
    isSignUp: Boolean,
    onBack: () -> Unit,
    onToggleMode: () -> Unit,
    onGoogleSignedIn: (uid: String, email: String?, displayName: String?) -> Unit,
    onSubmit: (name: String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var name by remember { mutableStateOf(if (isCorporate) "Jordan Hayes" else "Alex Rivera") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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
            VowBrandLogo(iconSize = 28.dp)
        }
        Spacer(Modifier.height(24.dp))

        VowCard(modifier = Modifier.widthIn(max = 480.dp), contentPadding = 24.dp) {
            Text(
                text = when {
                    isCorporate && isSignUp -> "Create Organization"
                    isCorporate -> "Corporate Sign In"
                    isSignUp -> "Create Personal Account"
                    else -> "Welcome Back"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isCorporate) {
                    "Sign in with Google to sync your organization workspace securely."
                } else {
                    "Sign in with Google to back up your DWI history, goals, and logs across devices."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))

            if (isSignUp) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (isCorporate) "Organization / Admin Name" else "Preferred Display Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(14.dp))
            }

            if (errorMsg != null) {
                Surface(
                    color = VowTheme.colors.alertCoral.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = VowTheme.colors.alertCoral,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Button(
                onClick = {
                    if (isLoading) return@Button
                    errorMsg = null
                    isLoading = true
                    scope.launch {
                        when (val result = com.example.system.GoogleAuthHelper.signInWithGoogle(context)) {
                            is com.example.system.AuthResult.Success -> {
                                isLoading = false
                                val user = result.user
                                onGoogleSignedIn(user.uid, user.email, user.displayName ?: name)
                                onSubmit(user.displayName ?: name.ifBlank { "VOW Member" })
                            }
                            is com.example.system.AuthResult.Cancelled -> {
                                isLoading = false
                            }
                            is com.example.system.AuthResult.Error -> {
                                isLoading = false
                                errorMsg = result.message
                            }
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .testTag("google_sign_in_button")
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isLoading) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Connecting…")
                } else {
                    Text("Continue with Google")
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = { onSubmit(name.ifBlank { "Alex Rivera" }) },
                modifier = Modifier
                    .testTag("auth_submit_button")
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Continue on Device (Local Mode)")
            }

            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = onToggleMode,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(if (isSignUp) "Already have an account? Sign In" else "New to VOW OS? Create Account")
            }
        }
    }
}

