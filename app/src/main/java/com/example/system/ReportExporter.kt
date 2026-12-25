package com.example.system

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.model.BiometricTrendPoint
import com.example.model.CompanySummary
import com.example.model.CorporatePlan
import com.example.model.DepartmentWellness
import com.example.model.HistoricalRecord
import com.example.model.PredictiveInsight
import com.example.model.ReportConfig
import com.example.model.RiskData
import com.example.model.WellnessGoal
import com.example.model.WellnessPillar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    internal fun csvEscape(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }

    internal fun sanitizeFilename(raw: String, extension: String): String {
        val base = raw.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(40)
            .ifBlank { "vow_os_report" }
        return "$base.$extension"
    }

    private fun reportsDir(context: Context): File =
        File(context.cacheDir, "reports").apply { mkdirs() }

    private fun timestampNow(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())

    internal fun buildCorporateCsv(
        report: ReportConfig,
        orgName: String,
        plan: CorporatePlan,
        summary: CompanySummary,
        departments: List<DepartmentWellness>,
        risk: RiskData,
        trends: List<BiometricTrendPoint>,
        insights: List<PredictiveInsight>
    ): String = buildString {
        appendLine("Section,Metric,Value,Detail")
        appendLine("Report,Title,${csvEscape(report.title)},${csvEscape(report.reportType)}")
        appendLine("Report,Organization,${csvEscape(orgName)},${csvEscape(plan.label)}")
        appendLine("Report,Date Range,${csvEscape(report.dateRange)},Generated ${csvEscape(timestampNow())}")
        appendLine("Report,AI Insights Included,${if (report.includeAiSummary) "Yes" else "No"},${csvEscape(report.departments.joinToString("; "))}")
        appendLine("Summary,Overall DWI,${summary.overallDwi},Out of 1000")
        appendLine("Summary,Participation Rate,${summary.participationRate}%,${summary.employeeCount} employees")
        appendLine("Summary,Monthly Delta,+${summary.deltaMonth},vs prior month")
        summary.pillars.forEach { p ->
            appendLine("Pillar,${csvEscape(p.pillar.displayName)},${p.score},Out of 200")
        }
        appendLine("Risk,Low Risk,${risk.lowRiskPercent}%,Healthy baseline")
        appendLine("Risk,Medium Risk,${risk.mediumRiskPercent}%,Monitor workload")
        appendLine("Risk,High Risk,${risk.highRiskPercent}%,Needs intervention")
        appendLine()
        appendLine("Department,Employees,Avg DWI,Mind,Body,Emotion,Environment,Social,Burnout Risk")
        departments.forEach { d ->
            appendLine(
                listOf(
                    csvEscape(d.name),
                    d.employeeCount.toString(),
                    d.overallDwi.toString(),
                    d.mind.toString(),
                    d.body.toString(),
                    d.emotion.toString(),
                    d.environment.toString(),
                    d.social.toString(),
                    csvEscape(d.burnoutRisk)
                ).joinToString(",")
            )
        }
        appendLine()
        appendLine("Week,Avg Sleep Hours,Avg Stress (1-5),Org DWI")
        trends.forEach { t ->
            appendLine("${csvEscape(t.label)},${t.avgSleepHours},${t.avgStressLevel},${t.avgDwi}")
        }
        if (report.includeAiSummary && insights.isNotEmpty()) {
            appendLine()
            appendLine("AI Insight,Impact,Confidence,Summary")
            insights.forEach { ins ->
                appendLine("Insight,${csvEscape(ins.impact)},${ins.confidence}%,${csvEscape(ins.text)}")
            }
        }
    }

    internal fun buildPersonalCsv(
        userName: String,
        history: List<HistoricalRecord>,
        goals: List<WellnessGoal>
    ): String = buildString {
        appendLine("VOW OS Personal Wellness Export,Member,${csvEscape(userName)},Generated ${csvEscape(timestampNow())}")
        appendLine()
        appendLine("Date,Overall DWI,Mind,Body,Emotion,Environment,Social")
        history.sortedByDescending { it.date }.forEach { h ->
            appendLine(
                listOf(
                    csvEscape(h.date),
                    h.scores.overall.toString(),
                    h.scores.scoreFor(WellnessPillar.Mind).toString(),
                    h.scores.scoreFor(WellnessPillar.Body).toString(),
                    h.scores.scoreFor(WellnessPillar.Emotion).toString(),
                    h.scores.scoreFor(WellnessPillar.Environment).toString(),
                    h.scores.scoreFor(WellnessPillar.Social).toString()
                ).joinToString(",")
            )
        }
        appendLine()
        appendLine("Goal,Pillar,Progress,Target,Unit,Frequency,Streak")
        goals.forEach { g ->
            appendLine(
                listOf(
                    csvEscape(g.description),
                    csvEscape(g.pillar.displayName),
                    g.progress.toString(),
                    g.target.toString(),
                    csvEscape(g.unit),
                    csvEscape(g.frequency.name),
                    g.streak.toString()
                ).joinToString(",")
            )
        }
    }

    suspend fun exportCorporateCsv(
        context: Context,
        report: ReportConfig,
        orgName: String,
        plan: CorporatePlan,
        summary: CompanySummary,
        departments: List<DepartmentWellness>,
        risk: RiskData,
        trends: List<BiometricTrendPoint>,
        insights: List<PredictiveInsight>
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val content = buildCorporateCsv(report, orgName, plan, summary, departments, risk, trends, insights)
            val file = File(reportsDir(context), sanitizeFilename(report.title, "csv"))
            file.writeText(content, Charsets.UTF_8)
            file
        }
    }

    suspend fun exportPersonalCsv(
        context: Context,
        userName: String,
        history: List<HistoricalRecord>,
        goals: List<WellnessGoal>
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val content = buildPersonalCsv(userName, history, goals)
            val file = File(reportsDir(context), sanitizeFilename("vow_personal_${userName}", "csv"))
            file.writeText(content, Charsets.UTF_8)
            file
        }
    }

    suspend fun exportCorporatePdf(
        context: Context,
        report: ReportConfig,
        orgName: String,
        plan: CorporatePlan,
        summary: CompanySummary,
        departments: List<DepartmentWellness>,
        risk: RiskData,
        trends: List<BiometricTrendPoint>,
        insights: List<PredictiveInsight>,
        accentColorInt: Int = Color.rgb(79, 70, 229)
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val pdf = PdfDocument()
            try {
                // Page 1: Executive Overview, Pillars, Risk & Departments
                val page1 = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create())
                drawCorporatePage1(page1.canvas, report, orgName, plan, summary, departments, risk, trends, accentColorInt)
                pdf.finishPage(page1)

                // Page 2: AI Predictive Insights & Governance Summary
                val page2 = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 2).create())
                drawCorporatePage2(page2.canvas, report, orgName, insights, accentColorInt)
                pdf.finishPage(page2)

                val file = File(reportsDir(context), sanitizeFilename(report.title, "pdf"))
                FileOutputStream(file).use { out -> pdf.writeTo(out) }
                file
            } finally {
                pdf.close()
            }
        }
    }

    suspend fun exportPersonalPdf(
        context: Context,
        userName: String,
        history: List<HistoricalRecord>,
        goals: List<WellnessGoal>
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val pdf = PdfDocument()
            try {
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create())
                val canvas = page.canvas
                val accent = Color.rgb(16, 185, 129)
                drawHeaderBanner(
                    canvas,
                    title = "Personal Wellness Summary",
                    subtitle = "$userName • Generated ${timestampNow()}",
                    badge = "VOW OS",
                    accentColor = accent
                )

                var y = 128f
                val latest = history.maxByOrNull { it.date }
                if (latest != null) {
                    val labelPaint = textPaint(10f, Color.rgb(100, 116, 139), bold = true)
                    val scorePaint = textPaint(30f, Color.rgb(15, 23, 42), bold = true)
                    canvas.drawText("LATEST DYNAMIC WELLNESS INDEX (${latest.date})", MARGIN, y, labelPaint)
                    y += 32f
                    canvas.drawText("${latest.scores.overall} / 1000", MARGIN, y, scorePaint)
                    y += 22f
                    y = drawPillarBars(
                        canvas = canvas,
                        startY = y,
                        pillars = listOf(
                            Triple("Mind", latest.scores.scoreFor(WellnessPillar.Mind), Color.rgb(59, 130, 246)),
                            Triple("Body", latest.scores.scoreFor(WellnessPillar.Body), Color.rgb(0, 169, 143)),
                            Triple("Emotion", latest.scores.scoreFor(WellnessPillar.Emotion), Color.rgb(251, 191, 36)),
                            Triple("Environment", latest.scores.scoreFor(WellnessPillar.Environment), Color.rgb(16, 185, 129)),
                            Triple("Social", latest.scores.scoreFor(WellnessPillar.Social), Color.rgb(139, 92, 246))
                        )
                    )
                    y += 18f
                }

                // Active Goals Table
                canvas.drawText("ACTIVE GOALS & STREAKS", MARGIN, y, textPaint(11f, accent, bold = true))
                y += 18f
                val rowPaint = textPaint(10f, Color.rgb(30, 41, 59))
                val mutedPaint = textPaint(9.5f, Color.rgb(100, 116, 139))
                goals.take(10).forEach { g ->
                    canvas.drawText(g.description.take(46), MARGIN, y, rowPaint)
                    canvas.drawText("${g.progress}/${g.target} ${g.unit} • ${g.streak}d streak", 360f, y, mutedPaint)
                    y += 16f
                    canvas.drawLine(MARGIN, y - 4f, PAGE_WIDTH - MARGIN, y - 4f, linePaint())
                }

                y += 18f
                canvas.drawText("RECENT DWI HISTORY", MARGIN, y, textPaint(11f, accent, bold = true))
                y += 16f
                history.sortedByDescending { it.date }.take(12).forEach { h ->
                    val summaryRow = "${h.date}    Overall: ${h.scores.overall}    " +
                        "M:${h.scores.scoreFor(WellnessPillar.Mind)}  " +
                        "B:${h.scores.scoreFor(WellnessPillar.Body)}  " +
                        "E:${h.scores.scoreFor(WellnessPillar.Emotion)}  " +
                        "En:${h.scores.scoreFor(WellnessPillar.Environment)}  " +
                        "S:${h.scores.scoreFor(WellnessPillar.Social)}"
                    canvas.drawText(summaryRow, MARGIN, y, rowPaint)
                    y += 15f
                }

                drawFooter(canvas, 1, 1, "Personal export generated on device by VOW OS.")
                pdf.finishPage(page)

                val file = File(reportsDir(context), sanitizeFilename("vow_personal_${userName}", "pdf"))
                FileOutputStream(file).use { out -> pdf.writeTo(out) }
                file
            } finally {
                pdf.close()
            }
        }
    }

    private fun drawCorporatePage1(
        canvas: Canvas,
        report: ReportConfig,
        orgName: String,
        plan: CorporatePlan,
        summary: CompanySummary,
        departments: List<DepartmentWellness>,
        risk: RiskData,
        trends: List<BiometricTrendPoint>,
        accentColor: Int
    ) {
        drawHeaderBanner(
            canvas = canvas,
            title = report.title.take(42),
            subtitle = "$orgName • ${report.reportType} • ${report.dateRange}",
            badge = plan.label.uppercase(Locale.US),
            accentColor = accentColor
        )

        var y = 122f
        val kpis = listOf(
            Triple("OVERALL DWI", "${summary.overallDwi}", "out of 1000"),
            Triple("PARTICIPATION", "${summary.participationRate}%", "${summary.employeeCount} employees"),
            Triple("MOM CHANGE", "+${summary.deltaMonth}", "index pts"),
            Triple("HIGH RISK", "${risk.highRiskPercent}%", "of cohort")
        )
        val cardW = (PAGE_WIDTH - MARGIN * 2 - 24f) / 4f
        kpis.forEachIndexed { idx, (label, value, sub) ->
            val left = MARGIN + idx * (cardW + 8f)
            val rect = RectF(left, y, left + cardW, y + 66f)
            canvas.drawRoundRect(rect, 10f, 10f, fillPaint(Color.rgb(241, 245, 249)))
            canvas.drawRoundRect(rect, 10f, 10f, strokePaint(Color.rgb(203, 213, 225)))
            canvas.drawText(label, left + 10f, y + 18f, textPaint(8.5f, Color.rgb(100, 116, 139), bold = true))
            canvas.drawText(value, left + 10f, y + 43f, textPaint(20f, Color.rgb(15, 23, 42), bold = true))
            canvas.drawText(sub, left + 10f, y + 57f, textPaint(8.5f, Color.rgb(100, 116, 139)))
        }

        y += 90f
        canvas.drawText("FIVE WELLNESS PILLARS (AVG / 200)", MARGIN, y, textPaint(11f, accentColor, bold = true))
        y += 14f
        val pillarColorMap = mapOf(
            WellnessPillar.Mind to Color.rgb(59, 130, 246),
            WellnessPillar.Body to Color.rgb(0, 169, 143),
            WellnessPillar.Emotion to Color.rgb(251, 191, 36),
            WellnessPillar.Environment to Color.rgb(16, 185, 129),
            WellnessPillar.Social to Color.rgb(139, 92, 246)
        )
        y = drawPillarBars(
            canvas,
            y,
            summary.pillars.map { Triple(it.pillar.displayName, it.score, pillarColorMap[it.pillar] ?: accentColor) }
        )

        y += 18f
        canvas.drawText("BURNOUT RISK STRATIFICATION", MARGIN, y, textPaint(11f, accentColor, bold = true))
        y += 12f
        val barWidth = PAGE_WIDTH - MARGIN * 2
        val lowW = barWidth * (risk.lowRiskPercent / 100f)
        val medW = barWidth * (risk.mediumRiskPercent / 100f)
        canvas.drawRect(MARGIN, y, MARGIN + lowW, y + 18f, fillPaint(Color.rgb(16, 185, 129)))
        canvas.drawRect(MARGIN + lowW, y, MARGIN + lowW + medW, y + 18f, fillPaint(Color.rgb(245, 158, 11)))
        canvas.drawRect(MARGIN + lowW + medW, y, MARGIN + barWidth, y + 18f, fillPaint(Color.rgb(239, 68, 68)))
        y += 32f
        canvas.drawText(
            "Low Risk: ${risk.lowRiskPercent}%     •     Medium Risk: ${risk.mediumRiskPercent}%     •     High Risk: ${risk.highRiskPercent}%",
            MARGIN, y, textPaint(9.5f, Color.rgb(51, 65, 85), bold = true)
        )

        y += 28f
        canvas.drawText("DEPARTMENT WELLNESS BREAKDOWN", MARGIN, y, textPaint(11f, accentColor, bold = true))
        y += 16f
        val cols = listOf(MARGIN, 175f, 222f, 272f, 314f, 356f, 404f, 448f, 495f)
        val headers = listOf("Department", "Size", "DWI", "Mind", "Body", "Emo", "Env", "Soc", "Risk")
        canvas.drawRect(MARGIN, y - 11f, PAGE_WIDTH - MARGIN, y + 7f, fillPaint(Color.rgb(226, 232, 240)))
        headers.forEachIndexed { i, h ->
            canvas.drawText(h, cols[i] + 2f, y + 1f, textPaint(8.5f, Color.rgb(30, 41, 59), bold = true))
        }
        y += 18f
        departments.forEach { d ->
            val values = listOf(
                d.name.take(20), "${d.employeeCount}", "${d.overallDwi}",
                "${d.mind}", "${d.body}", "${d.emotion}", "${d.environment}", "${d.social}", d.burnoutRisk
            )
            values.forEachIndexed { i, v ->
                val color = if (i == 8 && d.burnoutRisk.equals("Elevated", true)) {
                    Color.rgb(220, 38, 38)
                } else {
                    Color.rgb(51, 65, 85)
                }
                canvas.drawText(v, cols[i] + 2f, y, textPaint(9f, color, bold = i == 0 || i == 2))
            }
            y += 18f
            canvas.drawLine(MARGIN, y - 6f, PAGE_WIDTH - MARGIN, y - 6f, linePaint())
        }

        y += 18f
        canvas.drawText("BIOMETRIC TREND SNAPSHOT", MARGIN, y, textPaint(11f, accentColor, bold = true))
        y += 16f
        trends.forEach { t ->
            canvas.drawText(
                "${t.label}:   Avg Sleep ${t.avgSleepHours} hrs   •   Avg Stress ${t.avgStressLevel}/5   •   Org DWI ${t.avgDwi}",
                MARGIN + 4f,
                y,
                textPaint(9.5f, Color.rgb(51, 65, 85))
            )
            y += 16f
        }

        drawFooter(canvas, 1, 2, "Confidential • Generated ${timestampNow()} by VOW OS Enterprise")
    }

    private fun drawCorporatePage2(
        canvas: Canvas,
        report: ReportConfig,
        orgName: String,
        insights: List<PredictiveInsight>,
        accentColor: Int
    ) {
        drawHeaderBanner(
            canvas = canvas,
            title = "AI Insights & Governance",
            subtitle = "$orgName • ${report.title}",
            badge = "PAGE 2",
            accentColor = accentColor
        )

        var y = 128f
        canvas.drawText("PREDICTIVE WELLNESS INSIGHTS", MARGIN, y, textPaint(11f, accentColor, bold = true))
        y += 16f

        if (!report.includeAiSummary) {
            canvas.drawText(
                "AI predictive summaries were excluded when creating this report.",
                MARGIN, y, textPaint(10.5f, Color.rgb(100, 116, 139))
            )
            y += 26f
        } else if (insights.isEmpty()) {
            canvas.drawText("No predictive insights available at export time.", MARGIN, y, textPaint(10.5f, Color.rgb(100, 116, 139)))
            y += 26f
        } else {
            insights.forEachIndexed { idx, ins ->
                val wrapped = wrapText(ins.text, 74)
                val boxH = 38f + wrapped.size * 14f
                val rect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxH)
                canvas.drawRoundRect(rect, 10f, 10f, fillPaint(Color.rgb(248, 250, 252)))
                canvas.drawRoundRect(rect, 10f, 10f, strokePaint(Color.rgb(203, 213, 225)))

                canvas.drawText(
                    "INSIGHT #${idx + 1}   •   IMPACT: ${ins.impact.uppercase(Locale.US)}   •   CONFIDENCE: ${ins.confidence}%",
                    MARGIN + 12f,
                    y + 18f,
                    textPaint(9f, accentColor, bold = true)
                )
                var textY = y + 36f
                wrapped.forEach { line ->
                    canvas.drawText(line, MARGIN + 12f, textY, textPaint(10f, Color.rgb(30, 41, 59)))
                    textY += 14f
                }
                y += boxH + 12f
            }
        }

        y += 20f
        canvas.drawText("DATA GOVERNANCE & PRIVACY", MARGIN, y, textPaint(11f, accentColor, bold = true))
        y += 18f
        val notes = listOf(
            "• Zero-trust anonymization enforced for cohorts with fewer than 5 employees.",
            "• Individual medical records, notes, and raw biometrics are never exposed in org exports.",
            "• Dynamic Wellness Index (DWI) equally weights Mind, Body, Emotion, Environment, and Social (200 pts each)."
        )
        notes.forEach { n ->
            wrapText(n, 78).forEach { line ->
                canvas.drawText(line, MARGIN, y, textPaint(10f, Color.rgb(71, 85, 105)))
                y += 15f
            }
            y += 4f
        }

        drawFooter(canvas, 2, 2, "Confidential • Generated ${timestampNow()} by VOW OS Enterprise")
    }

    private fun drawHeaderBanner(
        canvas: Canvas,
        title: String,
        subtitle: String,
        badge: String,
        accentColor: Int
    ) {
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 96f, fillPaint(Color.rgb(15, 23, 42)))
        canvas.drawRect(0f, 92f, PAGE_WIDTH.toFloat(), 96f, fillPaint(accentColor))
        canvas.drawText(title, MARGIN, 46f, textPaint(21f, Color.WHITE, bold = true))
        canvas.drawText(subtitle, MARGIN, 70f, textPaint(10.5f, Color.rgb(203, 213, 225)))

        val pillRect = RectF(PAGE_WIDTH - MARGIN - 86f, 30f, PAGE_WIDTH - MARGIN, 54f)
        canvas.drawRoundRect(pillRect, 12f, 12f, fillPaint(accentColor))
        canvas.drawText(badge, pillRect.left + 12f, pillRect.top + 16f, textPaint(9.5f, Color.WHITE, bold = true))
    }

    private fun drawPillarBars(
        canvas: Canvas,
        startY: Float,
        pillars: List<Triple<String, Int, Int>>
    ): Float {
        var y = startY
        val barStart = 140f
        val barMaxW = PAGE_WIDTH - MARGIN - barStart - 46f
        pillars.forEach { (name, score, color) ->
            canvas.drawText(name, MARGIN, y + 11f, textPaint(10f, Color.rgb(30, 41, 59), bold = true))
            val bgRect = RectF(barStart, y, barStart + barMaxW, y + 14f)
            canvas.drawRoundRect(bgRect, 7f, 7f, fillPaint(Color.rgb(226, 232, 240)))
            val fillW = barMaxW * (score.coerceIn(0, 200) / 200f)
            val fillRect = RectF(barStart, y, barStart + fillW, y + 14f)
            canvas.drawRoundRect(fillRect, 7f, 7f, fillPaint(color))
            canvas.drawText("$score/200", barStart + barMaxW + 8f, y + 11f, textPaint(9.5f, Color.rgb(51, 65, 85), bold = true))
            y += 24f
        }
        return y
    }

    private fun drawFooter(canvas: Canvas, page: Int, total: Int, text: String) {
        canvas.drawLine(MARGIN, PAGE_HEIGHT - 36f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 36f, linePaint())
        canvas.drawText(text, MARGIN, PAGE_HEIGHT - 20f, textPaint(8.5f, Color.rgb(100, 116, 139)))
        canvas.drawText("Page $page of $total", PAGE_WIDTH - MARGIN - 48f, PAGE_HEIGHT - 20f, textPaint(8.5f, Color.rgb(100, 116, 139), bold = true))
    }

    private fun wrapText(text: String, maxChars: Int): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        words.forEach { w ->
            if (current.isEmpty()) {
                current.append(w)
            } else if (current.length + w.length + 1 <= maxChars) {
                current.append(' ').append(w)
            } else {
                lines.add(current.toString())
                current = StringBuilder(w)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    private fun textPaint(size: Float, color: Int, bold: Boolean = false) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        this.color = color
        typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
    }

    private fun fillPaint(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        this.color = color
    }

    private fun strokePaint(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f
        this.color = color
    }

    private fun linePaint() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 0.7f
        color = Color.rgb(226, 232, 240)
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String): Result<Unit> =
        runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, file.nameWithoutExtension)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(chooser)
            } catch (e: ActivityNotFoundException) {
                throw IllegalStateException("No app available to share ${file.extension.uppercase(Locale.US)} files.", e)
            }
        }
}
