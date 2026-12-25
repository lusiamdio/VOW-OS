package com.example

import com.example.data.network.BarcodeLookupSource
import com.example.data.network.OpenFoodFactsClient
import com.example.widget.DwiWidgetVisuals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OpenFoodFactsAndWidgetTest {

    @Test
    fun parseProductJson_prefersServingNutritionWhenPresent() {
        val json = """
            {
              "status": 1,
              "product": {
                "product_name": "Greek Yogurt",
                "brands": "Chobani, Other",
                "serving_size": "170g",
                "nutriments": {
                  "energy-kcal_serving": 130,
                  "proteins_serving": 12.4,
                  "carbohydrates_serving": 14.2,
                  "fat_serving": 2.8,
                  "energy-kcal_100g": 76
                }
              }
            }
        """.trimIndent()

        val result = OpenFoodFactsClient.parseProductJson("089470", json)
        assertNotNull(result)
        assertEquals(BarcodeLookupSource.OPEN_FOOD_FACTS, result!!.source)
        assertEquals("Chobani Greek Yogurt", result.item.name)
        assertEquals("170g", result.servingLabel)
        assertEquals(130, result.item.calories)
        assertEquals(12, result.item.protein)
        assertEquals(14, result.item.carbs)
        assertEquals(3, result.item.fat)
    }

    @Test
    fun parseProductJson_fallsBackTo100gAndConvertsKj() {
        val json = """
            {
              "status": 1,
              "product": {
                "product_name_en": "Oat Milk",
                "nutriments": {
                  "energy_100g": 209.2,
                  "proteins_100g": 1.0,
                  "carbohydrates_100g": 6.6,
                  "fat_100g": 1.5
                }
              }
            }
        """.trimIndent()

        val result = OpenFoodFactsClient.parseProductJson("012345", json)
        assertNotNull(result)
        assertEquals("Oat Milk", result!!.item.name)
        assertEquals("100g", result.servingLabel)
        assertEquals(50, result.item.calories)
        assertEquals(1, result.item.protein)
        assertEquals(7, result.item.carbs)
        assertEquals(2, result.item.fat)
    }

    @Test
    fun parseProductJson_returnsNullWhenProductNotFound() {
        val json = """{"status": 0, "status_verbose": "product not found"}"""
        assertNull(OpenFoodFactsClient.parseProductJson("999999", json))
    }

    @Test
    fun widgetVisuals_mapsScoreThresholdsCorrectly() {
        assertEquals("Optimal", DwiWidgetVisuals.scoreLabel(820))
        assertEquals("Moderate", DwiWidgetVisuals.scoreLabel(750))
        assertEquals("Moderate", DwiWidgetVisuals.scoreLabel(401))
        assertEquals("Focus", DwiWidgetVisuals.scoreLabel(400))
    }
}
