package com.example.data.network

import com.example.model.FoodItem
import com.example.model.MealCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID
import kotlin.math.roundToInt

enum class BarcodeLookupSource(val label: String) {
    OPEN_FOOD_FACTS("Open Food Facts"),
    LOCAL_CATALOG("Quick Catalog"),
    MANUAL_FALLBACK("Manual Entry")
}

data class BarcodeLookupResult(
    val barcode: String,
    val item: FoodItem,
    val source: BarcodeLookupSource,
    val servingLabel: String = "100g"
)

object OpenFoodFactsClient {
    private const val BASE_URL = "https://world.openfoodfacts.org/api/v2/product/"
    private const val FIELDS = "product_name,product_name_en,brands,serving_size,nutriments"

    private val localFallbackCatalog: Map<String, FoodItem> = mapOf(
        "041220" to FoodItem("upc_041220", MealCategory.Snacks, "Protein Oat Bar", 220, 14, 26, 7),
        "852911" to FoodItem("upc_852911", MealCategory.Snacks, "Organic Matcha Kefir", 140, 11, 14, 4),
        "038000" to FoodItem("upc_038000", MealCategory.Breakfast, "Toasted Berry Granola", 280, 8, 42, 9),
        "071430" to FoodItem("upc_071430", MealCategory.Lunch, "Mediterranean Chickpea Bowl", 390, 16, 48, 14)
    )

    val quickPresets: List<Pair<String, FoodItem>> = localFallbackCatalog.entries.map { it.key to it.value }

    suspend fun lookup(rawBarcode: String): BarcodeLookupResult = withContext(Dispatchers.IO) {
        val code = rawBarcode.trim().filter { it.isLetterOrDigit() || it == '-' }
        if (code.isBlank()) {
            return@withContext fallback(rawBarcode)
        }

        val remote = runCatching {
            val encoded = URLEncoder.encode(code, "UTF-8")
            val url = URL("$BASE_URL$encoded.json?fields=$FIELDS")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("User-Agent", "VOW-OS-Android/1.0 (holistic wellness tracker)")
            }
            try {
                if (conn.responseCode in 200..299) {
                    val body = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                    parseProductJson(code, body)
                } else {
                    null
                }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()

        remote ?: fallback(code)
    }

    internal fun parseProductJson(barcode: String, jsonBody: String): BarcodeLookupResult? {
        val root = runCatching { JSONObject(jsonBody) }.getOrNull() ?: return null
        if (root.optInt("status", 0) != 1) return null
        val product = root.optJSONObject("product") ?: return null
        val nutriments = product.optJSONObject("nutriments") ?: return null

        val rawName = product.optString("product_name").ifBlank {
            product.optString("product_name_en")
        }.trim()
        val brand = product.optString("brands").substringBefore(",").trim()
        val displayName = when {
            rawName.isNotBlank() && brand.isNotBlank() && !rawName.contains(brand, ignoreCase = true) ->
                "$brand $rawName"
            rawName.isNotBlank() -> rawName
            brand.isNotBlank() -> "$brand Item"
            else -> return null
        }

        val hasServing = nutriments.has("energy-kcal_serving") &&
            nutriments.optDouble("energy-kcal_serving", -1.0) >= 0.0
        val suffix = if (hasServing) "_serving" else "_100g"
        val servingLabel = if (hasServing) {
            product.optString("serving_size").ifBlank { "1 serving" }
        } else {
            "100g"
        }

        val calories = nutriments.optDouble("energy-kcal$suffix", Double.NaN).let { kcal ->
            if (!kcal.isNaN() && kcal >= 0.0) kcal.roundToInt()
            else {
                val kj = nutriments.optDouble("energy$suffix", Double.NaN)
                if (!kj.isNaN() && kj >= 0.0) (kj / 4.184).roundToInt() else 0
            }
        }.coerceIn(0, 5000)

        val protein = nutriments.optDouble("proteins$suffix", 0.0)
            .let { if (it.isNaN() || it < 0) 0 else it.roundToInt() }.coerceIn(0, 500)
        val carbs = nutriments.optDouble("carbohydrates$suffix", 0.0)
            .let { if (it.isNaN() || it < 0) 0 else it.roundToInt() }.coerceIn(0, 500)
        val fat = nutriments.optDouble("fat$suffix", 0.0)
            .let { if (it.isNaN() || it < 0) 0 else it.roundToInt() }.coerceIn(0, 500)

        return BarcodeLookupResult(
            barcode = barcode,
            item = FoodItem(
                id = UUID.randomUUID().toString(),
                category = MealCategory.Snacks,
                name = displayName.take(80),
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat
            ),
            source = BarcodeLookupSource.OPEN_FOOD_FACTS,
            servingLabel = servingLabel
        )
    }

    private fun fallback(code: String): BarcodeLookupResult {
        val hit = localFallbackCatalog.entries.firstOrNull { code.contains(it.key) }?.value
        return if (hit != null) {
            BarcodeLookupResult(
                barcode = code,
                item = hit.copy(id = UUID.randomUUID().toString()),
                source = BarcodeLookupSource.LOCAL_CATALOG,
                servingLabel = "1 serving"
            )
        } else {
            BarcodeLookupResult(
                barcode = code,
                item = FoodItem(
                    id = UUID.randomUUID().toString(),
                    category = MealCategory.Snacks,
                    name = if (code.isNotBlank()) "Item ($code)" else "Scanned Item",
                    calories = 200,
                    protein = 8,
                    carbs = 24,
                    fat = 7
                ),
                source = BarcodeLookupSource.MANUAL_FALLBACK,
                servingLabel = "Edit macros"
            )
        }
    }
}
