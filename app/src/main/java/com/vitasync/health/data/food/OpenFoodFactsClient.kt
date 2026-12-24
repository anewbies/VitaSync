package com.vitasync.health.data.food

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Cliente HTTP para a API aberta Open Food Facts (sem necessidade de chave de API).
 * Consulta primeiro a base brasileira (br.openfoodfacts.org) e faz fallback para a base global.
 */
class OpenFoodFactsClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    suspend fun lookupBarcode(barcode: String): ScannedFood? = withContext(Dispatchers.IO) {
        val cleanCode = barcode.trim().filter { it.isDigit() }
        if (cleanCode.isEmpty()) return@withContext null

        val endpoints = listOf(
            "https://br.openfoodfacts.org/api/v2/product/$cleanCode.json",
            "https://world.openfoodfacts.org/api/v2/product/$cleanCode.json"
        )

        for (url in endpoints) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "VitaSync-Android/1.0 (health-monitor)")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use
                    val body = response.body?.string() ?: return@use
                    val json = JSONObject(body)
                    if (json.optInt("status", 0) != 1) return@use
                    val product = json.optJSONObject("product") ?: return@use
                    parseProduct(product, cleanCode)?.let { return@withContext it }
                }
            } catch (_: Exception) {
                // Tenta o próximo endpoint
            }
        }
        null
    }

    suspend fun searchProducts(query: String): List<ScannedFood> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()

        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val url = "https://br.openfoodfacts.org/cgi/search.pl?search_terms=$encoded&search_simple=1&action=process&json=1&page_size=12"

        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "VitaSync-Android/1.0 (health-monitor)")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext emptyList()
                val body = response.body?.string() ?: return@withContext emptyList()
                val json = JSONObject(body)
                val products = json.optJSONArray("products") ?: return@withContext emptyList()
                val results = mutableListOf<ScannedFood>()
                for (i in 0 until products.length()) {
                    val obj = products.optJSONObject(i) ?: continue
                    val code = obj.optString("code", "").ifBlank { null }
                    parseProduct(obj, code)?.let { results.add(it) }
                }
                results
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseProduct(product: JSONObject, barcode: String?): ScannedFood? {
        val name = product.optString("product_name_pt")
            .ifBlank { product.optString("product_name") }
            .ifBlank { product.optString("generic_name_pt") }
            .ifBlank { product.optString("generic_name") }
            .trim()
        if (name.isBlank()) return null

        val brand = product.optString("brands", "").split(",").firstOrNull()?.trim().orEmpty()
        val nutriments = product.optJSONObject("nutriments") ?: JSONObject()

        val kcal = readDouble(nutriments, "energy-kcal_100g")
            ?: readDouble(nutriments, "energy-kcal")
            ?: readDouble(nutriments, "energy_100g")?.div(4.184)
            ?: 0.0

        val carbs = readDouble(nutriments, "carbohydrates_100g")
            ?: readDouble(nutriments, "carbohydrates")
            ?: 0.0

        val protein = readDouble(nutriments, "proteins_100g")
            ?: readDouble(nutriments, "proteins")
            ?: 0.0

        val fat = readDouble(nutriments, "fat_100g")
            ?: readDouble(nutriments, "fat")
            ?: 0.0

        val fiber = readDouble(nutriments, "fiber_100g")
            ?: readDouble(nutriments, "fiber")
            ?: 0.0

        val servingQty = parseServingGrams(product.optString("serving_size", "")) ?: 100.0

        return ScannedFood(
            name = name,
            brand = brand,
            barcode = barcode,
            caloriesPer100g = kcal.coerceAtLeast(0.0),
            carbsPer100g = carbs.coerceAtLeast(0.0),
            proteinPer100g = protein.coerceAtLeast(0.0),
            fatPer100g = fat.coerceAtLeast(0.0),
            fiberPer100g = fiber.coerceAtLeast(0.0),
            defaultServingGrams = servingQty.coerceIn(10.0, 1000.0),
            sourceLabel = "Open Food Facts"
        )
    }

    private fun readDouble(obj: JSONObject, key: String): Double? {
        if (!obj.has(key) || obj.isNull(key)) return null
        val value = obj.optDouble(key, Double.NaN)
        return if (value.isNaN()) null else value
    }

    private fun parseServingGrams(servingSize: String): Double? {
        val match = Regex("""(\d+(?:[.,]\d+)?)\s*(?:g|ml)\b""", RegexOption.IGNORE_CASE)
            .find(servingSize) ?: return null
        return match.groupValues[1].replace(',', '.').toDoubleOrNull()
    }
}
