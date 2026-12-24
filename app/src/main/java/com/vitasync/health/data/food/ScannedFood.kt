package com.vitasync.health.data.food

data class ScannedFood(
    val name: String,
    val brand: String = "",
    val barcode: String? = null,
    val caloriesPer100g: Double,
    val carbsPer100g: Double,
    val proteinPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double = 0.0,
    val defaultServingGrams: Double = 100.0,
    val sourceLabel: String = "Open Food Facts"
) {
    fun scaledCalories(grams: Double): Double = caloriesPer100g * (grams / 100.0)
    fun scaledCarbs(grams: Double): Double = carbsPer100g * (grams / 100.0)
    fun scaledProtein(grams: Double): Double = proteinPer100g * (grams / 100.0)
    fun scaledFat(grams: Double): Double = fatPer100g * (grams / 100.0)
    fun scaledFiber(grams: Double): Double = fiberPer100g * (grams / 100.0)
}
