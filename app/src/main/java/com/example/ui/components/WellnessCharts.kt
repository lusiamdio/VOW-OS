package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DepartmentWellness
import com.example.model.DwiScores
import com.example.model.HistoricalRecord
import com.example.model.RiskData
import com.example.model.WellnessPillar
import com.example.ui.theme.VowTheme
import com.example.ui.theme.dwiScoreColor
import com.example.ui.theme.dwiScoreStatus
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DynamicWellnessRing(
    scores: DwiScores,
    onPillarClick: (WellnessPillar) -> Unit,
    modifier: Modifier = Modifier,
    ringSize: Dp = 236.dp,
    strokeWidth: Dp = 20.dp
) {
    val haptic = LocalHapticFeedback.current
    val ext = VowTheme.colors
    val animatedOverall by animateIntAsState(
        targetValue = scores.overall,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "dwiOverall"
    )
    val scoreColor = dwiScoreColor(scores.overall, ext)
    val status = dwiScoreStatus(scores.overall)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(ringSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val sw = strokeWidth.toPx()
                val pad = sw / 2f + 6.dp.toPx()
                val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                val topLeft = Offset(pad, pad)
                val gap = 7f
                val segmentSpan = (360f / 5f) - gap

                scores.pillars.forEachIndexed { index, pillarData ->
                    val startAngle = -90f + index * 72f + gap / 2f
                    drawArc(
                        color = pillarData.pillar.color.copy(alpha = 0.16f),
                        startAngle = startAngle,
                        sweepAngle = segmentSpan,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = sw, cap = StrokeCap.Round)
                    )
                    val fraction = (pillarData.score / pillarData.fullMark.toFloat()).coerceIn(0f, 1f)
                    drawArc(
                        color = pillarData.pillar.color,
                        startAngle = startAngle,
                        sweepAngle = segmentSpan * fraction,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = sw, cap = StrokeCap.Round)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "DYNAMIC INDEX",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$animatedOverall",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp),
                    color = scoreColor
                )
                Text(
                    text = "/ 1000",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(scoreColor.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = status,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = scoreColor
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            scores.pillars.forEach { data ->
                Column(
                    modifier = Modifier
                        .testTag("pillar_btn_${data.pillar.name.lowercase()}")
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPillarClick(data.pillar)
                        }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(data.pillar.color.copy(alpha = 0.15f))
                            .border(1.dp, data.pillar.color.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = pillarIcon(data.pillar),
                            contentDescription = "${data.pillar.displayName} pillar details",
                            tint = data.pillar.color,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${data.score}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = data.pillar.displayName.take(4),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun MetricProgressRing(
    valueText: String,
    label: String,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 104.dp
) {
    val animProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f),
        label = "metricRing"
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            val pad = stroke / 2f + 2.dp.toPx()
            val arcSize = Size(this.size.width - pad * 2, this.size.height - pad * 2)
            drawArc(
                color = color.copy(alpha = 0.16f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * animProgress,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DwiLineChart(
    records: List<HistoricalRecord>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    if (records.size < 2) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(170.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Log a few days to see your trend line.", style = MaterialTheme.typography.bodySmall)
        }
        return
    }
    val gridColor = VowTheme.colors.border.copy(alpha = 0.35f)
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .padding(horizontal = 4.dp, vertical = 8.dp)
        ) {
            val minV = (records.minOf { it.scores.overall } - 40).coerceAtLeast(0).toFloat()
            val maxV = (records.maxOf { it.scores.overall } + 40).coerceAtMost(1000).toFloat()
            val range = (maxV - minV).coerceAtLeast(100f)

            for (i in 0..3) {
                val y = size.height * (i / 3f)
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            }

            val pts = records.mapIndexed { idx, rec ->
                val x = size.width * (idx.toFloat() / (records.size - 1))
                val y = size.height * (1f - (rec.scores.overall - minV) / range)
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(pts.first().x, pts.first().y)
                for (i in 1 until pts.size) {
                    val prev = pts[i - 1]
                    val curr = pts[i]
                    val cx = (prev.x + curr.x) / 2f
                    cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(pts.last().x, size.height)
                lineTo(pts.first().x, size.height)
                close()
            }

            drawPath(
                fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.01f))
                )
            )
            drawPath(
                linePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            drawCircle(color = lineColor, radius = 5.dp.toPx(), center = pts.last())
            drawCircle(color = Color.White, radius = 2.5.dp.toPx(), center = pts.last())
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = records.first().date.takeLast(5),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${records.size}-day trend",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = records.last().date.takeLast(5),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PillarRadarChart(
    scores: DwiScores,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val gridColor = VowTheme.colors.border.copy(alpha = 0.45f)
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(
            modifier = Modifier
                .size(210.dp)
                .padding(12.dp)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = size.minDimension / 2f
            val count = 5
            val stepAngle = (2.0 * PI / count)

            listOf(0.33f, 0.66f, 1.0f).forEach { ring ->
                val p = Path()
                for (i in 0 until count) {
                    val ang = -PI / 2.0 + i * stepAngle
                    val x = cx + cos(ang).toFloat() * maxR * ring
                    val y = cy + sin(ang).toFloat() * maxR * ring
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close()
                drawPath(p, color = gridColor, style = Stroke(width = 1.dp.toPx()))
            }

            for (i in 0 until count) {
                val ang = -PI / 2.0 + i * stepAngle
                drawLine(
                    gridColor,
                    Offset(cx, cy),
                    Offset(cx + cos(ang).toFloat() * maxR, cy + sin(ang).toFloat() * maxR),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val dataPath = Path()
            scores.pillars.forEachIndexed { i, pd ->
                val ang = -PI / 2.0 + i * stepAngle
                val ratio = (pd.score / 200f).coerceIn(0.1f, 1f)
                val x = cx + cos(ang).toFloat() * maxR * ratio
                val y = cy + sin(ang).toFloat() * maxR * ratio
                if (i == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
            }
            dataPath.close()
            drawPath(dataPath, color = accentColor.copy(alpha = 0.25f))
            drawPath(dataPath, color = accentColor, style = Stroke(width = 2.5.dp.toPx()))

            scores.pillars.forEachIndexed { i, pd ->
                val ang = -PI / 2.0 + i * stepAngle
                val ratio = (pd.score / 200f).coerceIn(0.1f, 1f)
                val x = cx + cos(ang).toFloat() * maxR * ratio
                val y = cy + sin(ang).toFloat() * maxR * ratio
                drawCircle(pd.pillar.color, radius = 4.5.dp.toPx(), center = Offset(x, y))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            scores.pillars.forEach { pd ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(pd.pillar.color))
                    Text(
                        pd.pillar.displayName.take(4),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "${pd.score}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@Composable
fun RiskStratificationBar(risk: RiskData, modifier: Modifier = Modifier) {
    val ext = VowTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .clip(RoundedCornerShape(9.dp))
        ) {
            Box(
                Modifier
                    .weight(risk.lowRiskPercent.toFloat().coerceAtLeast(1f))
                    .fillMaxSize()
                    .background(Color(0xFF10B981))
            )
            Box(
                Modifier
                    .weight(risk.mediumRiskPercent.toFloat().coerceAtLeast(1f))
                    .fillMaxSize()
                    .background(ext.accent)
            )
            Box(
                Modifier
                    .weight(risk.highRiskPercent.toFloat().coerceAtLeast(1f))
                    .fillMaxSize()
                    .background(ext.alertCoral)
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            RiskLegendDot(Color(0xFF10B981), "Low ${risk.lowRiskPercent}%")
            RiskLegendDot(ext.accent, "Medium ${risk.mediumRiskPercent}%")
            RiskLegendDot(ext.alertCoral, "High ${risk.highRiskPercent}%")
        }
    }
}

@Composable
private fun RiskLegendDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(color))
        Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun DepartmentHeatmap(departments: List<DepartmentWellness>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Dept",
                modifier = Modifier.weight(1.6f),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            listOf("Mind", "Body", "Emot", "Env", "Soc").forEach { lbl ->
                Text(
                    lbl,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        departments.forEach { dept ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    dept.name.substringBefore(" "),
                    modifier = Modifier.weight(1.6f),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                listOf(dept.mind, dept.body, dept.emotion, dept.environment, dept.social).forEach { v ->
                    val cellColor = when {
                        v >= 160 -> Color(0xFF10B981)
                        v >= 145 -> Color(0xFF3B82F6)
                        else -> Color(0xFFF59E0B)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(cellColor.copy(alpha = 0.25f))
                            .border(0.8.dp, cellColor.copy(alpha = 0.55f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "$v",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = cellColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EcgWaveform(
    color: Color = Color(0xFF34D399),
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "ecg")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ecgPhase"
    )
    Canvas(modifier = modifier) {
        val midY = size.height / 2f
        val path = Path()
        val samples = 60
        for (i in 0..samples) {
            val u = i / samples.toFloat()
            val t = (u + phase) % 1f
            val amp = when {
                t in 0.16f..0.24f -> -0.18f * sin(((t - 0.16f) / 0.08f) * PI).toFloat()
                t in 0.30f..0.33f -> 0.2f * sin(((t - 0.30f) / 0.03f) * PI).toFloat()
                t in 0.33f..0.37f -> -0.85f * sin(((t - 0.33f) / 0.04f) * PI).toFloat()
                t in 0.37f..0.41f -> 0.45f * sin(((t - 0.37f) / 0.04f) * PI).toFloat()
                t in 0.56f..0.68f -> -0.25f * sin(((t - 0.56f) / 0.12f) * PI).toFloat()
                else -> 0f
            }
            val x = u * size.width
            val y = midY + amp * (size.height * 0.44f)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color = color, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
fun BiometricDualLineChart(
    points: List<com.example.model.BiometricTrendPoint>,
    modifier: Modifier = Modifier
) {
    if (points.size < 2) return
    val gridColor = VowTheme.colors.border.copy(alpha = 0.35f)
    val sleepColor = Color(0xFF3B82F6)
    val stressColor = Color(0xFFF59E0B)
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .padding(horizontal = 6.dp, vertical = 8.dp)
        ) {
            for (i in 0..3) {
                val y = size.height * (i / 3f)
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            }
            val sleepPts = points.mapIndexed { idx, p ->
                val x = size.width * (idx / (points.size - 1f))
                val y = size.height * (1f - ((p.avgSleepHours - 5f) / 4f).coerceIn(0f, 1f))
                Offset(x, y)
            }
            val stressPts = points.mapIndexed { idx, p ->
                val x = size.width * (idx / (points.size - 1f))
                val y = size.height * (1f - ((p.avgStressLevel - 1f) / 4f).coerceIn(0f, 1f))
                Offset(x, y)
            }
            val sleepPath = Path().apply {
                moveTo(sleepPts.first().x, sleepPts.first().y)
                for (i in 1 until sleepPts.size) {
                    val prev = sleepPts[i - 1]; val curr = sleepPts[i]
                    val cx = (prev.x + curr.x) / 2f
                    cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                }
            }
            val stressPath = Path().apply {
                moveTo(stressPts.first().x, stressPts.first().y)
                for (i in 1 until stressPts.size) {
                    val prev = stressPts[i - 1]; val curr = stressPts[i]
                    val cx = (prev.x + curr.x) / 2f
                    cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                }
            }
            drawPath(sleepPath, sleepColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            drawPath(stressPath, stressColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            sleepPts.forEach { drawCircle(sleepColor, 4.dp.toPx(), it) }
            stressPts.forEach { drawCircle(stressColor, 4.dp.toPx(), it) }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            points.forEach { pt ->
                Text(pt.label, style = MaterialTheme.typography.labelSmall, color = VowTheme.colors.textSecondary)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            RiskLegendDot(sleepColor, "Avg Sleep (hrs)")
            RiskLegendDot(stressColor, "Avg Stress (1–5)")
        }
    }
}

@Composable
fun OrganizationalEnergyMap(
    departments: List<DepartmentWellness>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0F172A))
                .padding(14.dp)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rx = size.width * 0.36f
            val ry = size.height * 0.34f
            val nodePositions = departments.mapIndexed { idx, dept ->
                val angle = -PI / 2.0 + (2.0 * PI * idx / departments.size.coerceAtLeast(1))
                Triple(dept, Offset(cx + cos(angle).toFloat() * rx, cy + sin(angle).toFloat() * ry), idx)
            }
            // Draw energy connections between adjacent nodes and center hub
            nodePositions.forEach { (_, pos, _) ->
                drawLine(Color(0xFF4F46E5).copy(alpha = 0.35f), Offset(cx, cy), pos, strokeWidth = 2.dp.toPx())
            }
            for (i in nodePositions.indices) {
                val a = nodePositions[i].second
                val b = nodePositions[(i + 1) % nodePositions.size].second
                drawLine(Color(0xFF34D399).copy(alpha = 0.25f), a, b, strokeWidth = 1.5.dp.toPx())
            }
            // Central hub
            drawCircle(Color(0xFF4F46E5).copy(alpha = 0.28f), 28.dp.toPx(), Offset(cx, cy))
            drawCircle(Color(0xFF818CF8), 12.dp.toPx(), Offset(cx, cy))
            // Department nodes scaled by DWI score
            nodePositions.forEach { (dept, pos, _) ->
                val nodeColor = when {
                    dept.overallDwi >= 780 -> Color(0xFF34D399)
                    dept.overallDwi >= 730 -> Color(0xFF38BDF8)
                    else -> Color(0xFFFBBF24)
                }
                val radius = (10f + ((dept.overallDwi - 650).coerceAtLeast(0) / 20f)).dp.toPx()
                drawCircle(nodeColor.copy(alpha = 0.22f), radius * 1.45f, pos)
                drawCircle(nodeColor, radius, pos)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            departments.take(4).forEach { dept ->
                Text("${dept.name.take(4)} ${dept.overallDwi}", style = MaterialTheme.typography.labelSmall, color = VowTheme.colors.textSecondary)
            }
        }
    }
}

@Composable
fun CorporateWellnessFingerprint(
    pillars: List<com.example.model.PillarData>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.size(180.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = size.minDimension / 2f - 8.dp.toPx()
            pillars.forEachIndexed { idx, pd ->
                val ringR = maxR * (0.28f + idx * 0.17f)
                val sweep = 360f * (pd.score / 200f).coerceIn(0.15f, 1f)
                val startAngle = -90f + idx * 42f
                drawArc(
                    color = pd.pillar.color.copy(alpha = 0.16f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(cx - ringR, cy - ringR),
                    size = Size(ringR * 2, ringR * 2),
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = pd.pillar.color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(cx - ringR, cy - ringR),
                    size = Size(ringR * 2, ringR * 2),
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("Unique 5-ring organizational signature", style = MaterialTheme.typography.labelSmall, color = VowTheme.colors.textSecondary)
    }
}

