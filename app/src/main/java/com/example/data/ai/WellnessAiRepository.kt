package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AssessmentData
import com.example.model.CompanySummary
import com.example.model.DailyLog
import com.example.model.DwiScores
import com.example.model.FoodItem
import com.example.model.GoalFrequency
import com.example.model.HistoricalRecord
import com.example.model.Insight
import com.example.model.MealCategory
import com.example.model.PredictiveInsight
import com.example.model.Recommendation
import com.example.model.SuggestedGoalCard
import com.example.model.SurveyQuestion
import com.example.model.SurveyQuestionType
import com.example.model.WeeklySummaryData
import com.example.model.WellnessGoal
import com.example.model.WellnessPillar
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private const val TAG = "WellnessAiRepo"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

class WellnessAiRepository {

    private fun baseModel(modelName: String, level: ThinkingLevel, systemPrompt: String? = null): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = systemPrompt?.let { content { text(it) } }
        )

    private fun schemaModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int = 4096
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig { thinkingLevel = level }
        }
    )

    private val primaryTextModel by lazy { baseModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackTextModel by lazy { baseModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary model hit transient failure; failing over to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        schema: Schema,
        prompt: String,
        maxTokens: Int = 4096
    ): String {
        val primary = schemaModel(PRIMARY_MODEL, ThinkingLevel.LOW, schema, maxTokens)
        val fallback = schemaModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, schema, maxTokens)
        return runWithFallback(primary, fallback) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
    }

    private fun parsePillar(value: String): WellnessPillar =
        WellnessPillar.entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) }
            ?: WellnessPillar.Mind

    // 1. Daily Insights
    suspend fun generateDailyInsights(log: DailyLog, scores: DwiScores): List<Insight> {
        val schema = Schema.obj(
            properties = mapOf(
                "insights" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "title" to Schema.string(),
                            "content" to Schema.string(),
                            "pillar" to Schema.enumeration(WellnessPillar.entries.map { it.name })
                        )
                    )
                )
            )
        )
        val prompt = """
            Generate 2 concise holistic wellness insights for today's check-in.
            DWI Overall: ${scores.overall}/1000.
            Pillars: ${scores.pillars.joinToString { "${it.pillar.name}=${it.score}/200" }}.
            Log: sleep=${log.sleepHours}h (q=${log.sleepQuality}/5), mood=${log.mood.label},
            stress=${log.stressLevel}/5, energy=${log.energyLevel}/5,
            activity=${log.physicalActivityMinutes}m, mindful=${log.mindfulMinutes}m,
            social=${log.socialInteractions}, HRV=${log.heartRateVariability}, RHR=${log.restingHeartRate}.
            Keep each insight under 24 words.
        """.trimIndent()

        val raw = streamJson(schema, prompt)
        val arr = JSONObject(raw).getJSONArray("insights")
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            Insight(
                id = UUID.randomUUID().toString(),
                date = log.date,
                title = obj.getString("title"),
                content = obj.getString("content"),
                pillar = parsePillar(obj.getString("pillar"))
            )
        }
    }

    // 2. Adaptive Recommendations
    suspend fun generateRecommendations(scores: DwiScores): List<Recommendation> {
        val schema = Schema.obj(
            properties = mapOf(
                "recommendations" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "title" to Schema.string(),
                            "description" to Schema.string(),
                            "pillar" to Schema.enumeration(WellnessPillar.entries.map { it.name })
                        )
                    )
                )
            )
        )
        val prompt = """
            Generate 2 actionable, realistic wellness recommendations targeting the lowest pillars.
            Scores: ${scores.pillars.joinToString { "${it.pillar.name}=${it.score}/200" }}.
            Lowest pillar: ${scores.lowestPillar.name}.
            Keep descriptions under 22 words.
        """.trimIndent()

        val raw = streamJson(schema, prompt)
        val arr = JSONObject(raw).getJSONArray("recommendations")
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            Recommendation(
                id = UUID.randomUUID().toString(),
                title = obj.getString("title"),
                description = obj.getString("description"),
                pillar = parsePillar(obj.getString("pillar"))
            )
        }
    }

    // 3. Onboarding Goal Suggestions
    suspend fun suggestOnboardingGoals(assessment: AssessmentData): List<WellnessGoal> {
        val schema = Schema.obj(
            properties = mapOf(
                "goals" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "description" to Schema.string(),
                            "pillar" to Schema.enumeration(WellnessPillar.entries.map { it.name }),
                            "target" to Schema.integer(),
                            "unit" to Schema.string()
                        )
                    )
                )
            )
        )
        val prompt = """
            Suggest 3 achievable weekly wellness goals tailored to this baseline assessment:
            Energy: ${assessment.energyLevel}/5, Stress: ${assessment.stressLevel}/5,
            Sleep Quality: ${assessment.sleepQuality}/5, Active Days/Week: ${assessment.activityDays}/7,
            Main Motivation: ${assessment.mainMotivation}.
            Use short action-oriented descriptions and realistic integer targets (e.g. 3 sessions, 120 min, 5 walks).
        """.trimIndent()

        val raw = streamJson(schema, prompt)
        val arr = JSONObject(raw).getJSONArray("goals")
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            WellnessGoal(
                id = UUID.randomUUID().toString(),
                description = obj.getString("description"),
                pillar = parsePillar(obj.getString("pillar")),
                target = obj.getInt("target").coerceAtLeast(1),
                unit = obj.getString("unit"),
                frequency = GoalFrequency.Weekly,
                progress = 0,
                lastUpdated = "Today",
                streak = 0
            )
        }
    }

    // 4. Meal Suggestions
    suspend fun suggestMeals(promptText: String, category: MealCategory): List<FoodItem> {
        val schema = Schema.obj(
            properties = mapOf(
                "meals" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "name" to Schema.string(),
                            "calories" to Schema.integer(),
                            "protein" to Schema.integer(),
                            "carbs" to Schema.integer(),
                            "fat" to Schema.integer()
                        )
                    )
                )
            )
        )
        val prompt = """
            Suggest 2 balanced ${category.label} ideas matching: "$promptText".
            Provide realistic calories, protein (g), carbs (g), and fat (g) as integers.
        """.trimIndent()

        val raw = streamJson(schema, prompt)
        val arr = JSONObject(raw).getJSONArray("meals")
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            FoodItem(
                id = UUID.randomUUID().toString(),
                category = category,
                name = obj.getString("name"),
                calories = obj.getInt("calories").coerceAtLeast(50),
                protein = obj.getInt("protein").coerceAtLeast(0),
                carbs = obj.getInt("carbs").coerceAtLeast(0),
                fat = obj.getInt("fat").coerceAtLeast(0)
            )
        }
    }

    // 5. Weekly Summary
    suspend fun generateWeeklySummary(history: List<HistoricalRecord>): WeeklySummaryData {
        val schema = Schema.obj(
            properties = mapOf(
                "summaryText" to Schema.string(),
                "highestPillar" to Schema.enumeration(WellnessPillar.entries.map { it.name }),
                "focusPillar" to Schema.enumeration(WellnessPillar.entries.map { it.name }),
                "voiceScript" to Schema.string()
            )
        )
        val recent = history.takeLast(7)
        val summaryInput = recent.joinToString("\n") { r ->
            "${r.date}: overall=${r.scores.overall}, " + r.scores.pillars.joinToString { "${it.pillar.name}=${it.score}" }
        }
        val prompt = """
            Summarize the last 7 days of Dynamic Wellness Index (0-1000) data warmly and insightfully.
            $summaryInput
            Provide a concise summaryText (2-3 sentences), highestPillar, focusPillar, and a natural spoken voiceScript (2 sentences).
        """.trimIndent()

        val raw = streamJson(schema, prompt)
        val obj = JSONObject(raw)
        return WeeklySummaryData(
            summaryText = obj.getString("summaryText"),
            highestPillar = obj.getString("highestPillar"),
            focusPillar = obj.getString("focusPillar"),
            voiceScript = obj.getString("voiceScript"),
            generatedDate = "Just now"
        )
    }

    // 7. Facial Sentiment Analysis (Multimodal)
    suspend fun analyzeFacialSentiment(bitmap: Bitmap): String {
        val input = content {
            image(bitmap)
            text(
                "Analyze the person's facial expression for a wellness mood check-in. " +
                    "Respond with ONLY one word from: Happy, Sad, Neutral, Surprised, Calm."
            )
        }
        val result = runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            model.generateContent(input).text.orEmpty()
        }.trim()
        val allowed = listOf("Happy", "Sad", "Neutral", "Surprised", "Calm")
        return allowed.firstOrNull { result.contains(it, ignoreCase = true) } ?: "Calm"
    }

    // 8. Vee Multi-turn Coaching Chat (Streaming + Goal Card Extraction)
    suspend fun sendVeeChatMessage(
        userName: String,
        scores: DwiScores,
        goalsSummary: String,
        trendLabel: String,
        latestMood: String,
        latestStress: Int,
        historyPairs: List<Pair<Boolean, String>>,
        userMessage: String,
        onPartial: (String) -> Unit
    ): Pair<String, SuggestedGoalCard?> {
        val systemPrompt = """
            You are Vee, the warm, evidence-based AI wellness coach inside VOW OS.
            Live user context:
            - Name: $userName
            - Dynamic Wellness Index: ${scores.overall}/1000
            - Pillar scores: ${scores.pillars.joinToString { "${it.pillar.name}=${it.score}/200" }}
            - Lowest pillar: ${scores.lowestPillar.name}
            - 3-day trend: $trendLabel
            - Latest mood: $latestMood | Stress: $latestStress/5
            - Current goals: $goalsSummary

            Keep answers empathetic, structured, and concise (2-4 short sentences).
            If the user asks to suggest a goal (or a concrete goal clearly helps), append a single JSON block wrapped in <GOAL_JSON>...</GOAL_JSON> at the very end using this exact format:
            <GOAL_JSON>{"description":"...","pillar":"Mind","target":10,"unit":"min","frequency":"Daily"}</GOAL_JSON>
            Valid pillars: Mind, Body, Emotion, Environment, Social. Valid frequency: Daily or Weekly.
        """.trimIndent()

        val primary = baseModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemPrompt)
        val fallback = baseModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemPrompt)

        val chatHistory: List<Content> = historyPairs.takeLast(8).map { (isUser, text) ->
            content(if (isUser) "user" else "model") { text(text) }
        }

        val fullReply = runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = chatHistory)
            val sb = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onPartial(stripGoalBlock(sb.toString()))
                }
            }
            sb.toString()
        }

        val goalCard = parseGoalCard(fullReply)
        return stripGoalBlock(fullReply) to goalCard
    }

    private fun stripGoalBlock(text: String): String {
        val start = text.indexOf("<GOAL_JSON>")
        return if (start >= 0) text.substring(0, start).trim() else text.trim()
    }

    private fun parseGoalCard(text: String): SuggestedGoalCard? {
        val start = text.indexOf("<GOAL_JSON>")
        val end = text.indexOf("</GOAL_JSON>")
        if (start < 0 || end <= start) return null
        val jsonStr = text.substring(start + "<GOAL_JSON>".length, end).trim()
        return runCatching {
            val obj = JSONObject(jsonStr)
            SuggestedGoalCard(
                description = obj.getString("description"),
                pillar = parsePillar(obj.optString("pillar", "Mind")),
                target = obj.optInt("target", 10).coerceAtLeast(1),
                unit = obj.optString("unit", "min"),
                frequency = if (obj.optString("frequency", "Daily").equals("Weekly", ignoreCase = true)) {
                    GoalFrequency.Weekly
                } else {
                    GoalFrequency.Daily
                }
            )
        }.getOrNull()
    }

    // 9. Corporate AI: Predictive Insights
    suspend fun generateCorporatePredictiveInsights(summary: CompanySummary): List<PredictiveInsight> {
        val schema = Schema.obj(
            properties = mapOf(
                "insights" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "text" to Schema.string(),
                            "confidence" to Schema.integer(),
                            "impact" to Schema.enumeration(listOf("High", "Medium", "Low"))
                        )
                    )
                )
            )
        )
        val prompt = """
            Analyze this anonymized corporate wellness summary for ${summary.companyName}:
            Overall DWI: ${summary.overallDwi}/1000, Participation: ${summary.participationRate}%, Employees: ${summary.employeeCount}.
            Pillars: ${summary.pillars.joinToString { "${it.pillar.name}=${it.score}/200" }}.
            Return 3 predictive workforce insights with likelihood/confidence percentage (70-96) and impact level.
        """.trimIndent()

        val raw = streamJson(schema, prompt)
        val arr = JSONObject(raw).getJSONArray("insights")
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            PredictiveInsight(
                id = UUID.randomUUID().toString(),
                text = obj.getString("text"),
                confidence = obj.getInt("confidence").coerceIn(50, 99),
                impact = obj.optString("impact", "Medium")
            )
        }
    }

    // 9b. Corporate AI: Pulse Survey Generator
    suspend fun generatePulseSurveyQuestions(topic: String): List<SurveyQuestion> {
        val schema = Schema.obj(
            properties = mapOf(
                "questions" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "prompt" to Schema.string(),
                            "type" to Schema.enumeration(listOf("SCALE", "MULTIPLE_CHOICE", "OPEN_TEXT")),
                            "options" to Schema.array(items = Schema.string())
                        )
                    )
                )
            )
        )
        val prompt = """
            Create 3 short anonymized corporate pulse survey questions on "$topic".
            Include one SCALE (empty options), one MULTIPLE_CHOICE (3-4 short options), and one OPEN_TEXT (empty options).
        """.trimIndent()

        val raw = streamJson(schema, prompt)
        val arr = JSONObject(raw).getJSONArray("questions")
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            val optsArr = obj.optJSONArray("options") ?: JSONArray()
            val opts = (0 until optsArr.length()).map { idx -> optsArr.getString(idx) }
            val type = runCatching {
                SurveyQuestionType.valueOf(obj.getString("type"))
            }.getOrDefault(SurveyQuestionType.SCALE)
            SurveyQuestion(
                id = UUID.randomUUID().toString(),
                prompt = obj.getString("prompt"),
                type = type,
                options = opts
            )
        }
    }

    // 9c. Corporate AI: Concise tooltip term explanation (< 25 words)
    suspend fun explainEnterpriseTerm(term: String): String {
        val prompt = "Define the corporate wellness analytics term '$term' in one clear sentence under 25 words."
        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            model.generateContent(prompt).text.orEmpty().trim()
        }
    }

    // Quick Watch AI Wrist prompt
    suspend fun quickWatchPrompt(prompt: String, scores: DwiScores): String {
        val full = "You are Vee on a smartwatch screen. Reply in 1-2 crisp sentences (max 28 words). " +
            "User DWI: ${scores.overall}/1000, lowest pillar: ${scores.lowestPillar.name}. Request: $prompt"
        return runWithFallback(fallbackTextModel, primaryTextModel) { model ->
            model.generateContent(full).text.orEmpty().trim()
        }
    }

    // Gemini TTS Audio Note synthesis (falls back to on-device TextToSpeech in ViewModel if unavailable)
    suspend fun generateVoiceNotePcm(script: String): ByteArray? {
        return try {
            val ttsModel = Firebase.ai.generativeModel(
                modelName = "gemini-3.1-flash-tts-preview",
                generationConfig = generationConfig {
                    responseModalities = listOf(com.google.firebase.ai.type.ResponseModality.AUDIO)
                }
            )
            val response = withTimeout(18_000L) {
                ttsModel.generateContent("Read warmly and clearly as a wellness coach: $script")
            }
            val inlinePart = response.candidates.firstOrNull()?.content?.parts
                ?.filterIsInstance<com.google.firebase.ai.type.InlineDataPart>()
                ?.firstOrNull { it.mimeType.startsWith("audio/") }
            inlinePart?.inlineData
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Gemini TTS unavailable, using on-device TTS fallback: ${e.message}")
            null
        }
    }
}

