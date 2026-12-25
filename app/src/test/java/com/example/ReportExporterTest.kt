package com.example

import com.example.data.local.SeedData
import com.example.model.CorporatePlan
import com.example.model.DwiScores
import com.example.model.GoalFrequency
import com.example.model.HistoricalRecord
import com.example.model.PillarData
import com.example.model.ReportConfig
import com.example.model.WellnessGoal
import com.example.model.WellnessPillar
import com.example.system.ReportExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportExporterTest {

    @Test
    fun csvEscape_quotesCommasQuotesAndNewlines() {
        assertEquals("Simple", ReportExporter.csvEscape("Simple"))
        assertEquals("\"Sales, West\"", ReportExporter.csvEscape("Sales, West"))
        assertEquals("\"Say \"\"Hi\"\"\"", ReportExporter.csvEscape("Say \"Hi\""))
        assertEquals("\"Line1\nLine2\"", ReportExporter.csvEscape("Line1\nLine2"))
    }

    @Test
    fun sanitizeFilename_normalizesTitle() {
        assertEquals("q4_workforce_vitality.pdf", ReportExporter.sanitizeFilename("Q4 Workforce Vitality!", "pdf"))
        assertEquals("vow_os_report.csv", ReportExporter.sanitizeFilename("   ", "csv"))
    }

    @Test
    fun buildCorporateCsv_respectsAiInsightsFlag() {
        val reportWithAi = ReportConfig("Q4 Briefing", "Executive Summary", "Last 90 Days", listOf("All"), true)
        val csvWithAi = ReportExporter.buildCorporateCsv(
            report = reportWithAi,
            orgName = "Aether Labs, Inc.",
            plan = CorporatePlan.ENTERPRISE,
            summary = SeedData.companySummary,
            departments = SeedData.departments,
            risk = SeedData.riskData,
            trends = SeedData.biometricTrends,
            insights = SeedData.predictiveInsights
        )
        assertTrue(csvWithAi.contains("\"Aether Labs, Inc.\""))
        assertTrue(csvWithAi.contains("Overall DWI"))
        assertTrue(csvWithAi.contains("Engineering"))
        assertTrue(csvWithAi.contains("AI Insight,Impact,Confidence,Summary"))

        val reportNoAi = reportWithAi.copy(includeAiSummary = false)
        val csvNoAi = ReportExporter.buildCorporateCsv(
            report = reportNoAi,
            orgName = "Aether Labs",
            plan = CorporatePlan.STARTER,
            summary = SeedData.companySummary,
            departments = SeedData.departments,
            risk = SeedData.riskData,
            trends = SeedData.biometricTrends,
            insights = SeedData.predictiveInsights
        )
        assertFalse(csvNoAi.contains("AI Insight,Impact,Confidence,Summary"))
    }

    @Test
    fun buildPersonalCsv_includesHistoryAndGoals() {
        val history = listOf(
            HistoricalRecord(
                date = "2026-12-25",
                scores = DwiScores(
                    overall = 812,
                    pillars = listOf(
                        PillarData(WellnessPillar.Mind, 162),
                        PillarData(WellnessPillar.Body, 174),
                        PillarData(WellnessPillar.Emotion, 158),
                        PillarData(WellnessPillar.Environment, 164),
                        PillarData(WellnessPillar.Social, 154)
                    )
                )
            )
        )
        val goals = listOf(
            WellnessGoal("g1", "Walk, breathe & stretch", WellnessPillar.Body, 30, "min", GoalFrequency.Daily, 20, "2026-12-25", 7)
        )
        val csv = ReportExporter.buildPersonalCsv("Alex Rivera", history, goals)
        assertTrue(csv.contains("2026-12-25,812,162,174,158,164,154"))
        assertTrue(csv.contains("\"Walk, breathe & stretch\""))
    }
}
