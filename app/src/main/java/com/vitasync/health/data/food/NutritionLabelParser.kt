package com.vitasync.health.data.food

/**
 * Extrai informações nutricionais (Calorias, Carboidratos, Proteínas, Gorduras e Porção)
 * a partir de texto OCR capturado de rótulos de alimentos no padrão brasileiro (ANVISA) ou inglês.
 */
object NutritionLabelParser {

    fun parseFromOcrText(rawText: String): ScannedFood? {
        val text = rawText.replace('\n', ' ').replace(Regex("\\s+"), " ")
        if (text.isBlank()) return null

        val calories = extractNumber(
            text,
            listOf(
                Regex("""(?:valor\s*energ[eé]tico|energia|calorias|calories)\D{0,25}(\d+(?:[.,]\d+)?)\s*kcal""", RegexOption.IGNORE_CASE),
                Regex("""(\d+(?:[.,]\d+)?)\s*kcal""", RegexOption.IGNORE_CASE)
            )
        )

        val carbs = extractNumber(
            text,
            listOf(
                Regex("""(?:carboidratos?|carbohydrates?|carbs?)\D{0,20}(\d+(?:[.,]\d+)?)\s*g""", RegexOption.IGNORE_CASE)
            )
        )

        val protein = extractNumber(
            text,
            listOf(
                Regex("""(?:prote[ií]nas?|protein)\D{0,20}(\d+(?:[.,]\d+)?)\s*g""", RegexOption.IGNORE_CASE)
            )
        )

        val fat = extractNumber(
            text,
            listOf(
                Regex("""(?:gorduras?\s*totais?|total\s*fat|gorduras?)\D{0,20}(\d+(?:[.,]\d+)?)\s*g""", RegexOption.IGNORE_CASE)
            )
        ) ?: 0.0

        val fiber = extractNumber(
            text,
            listOf(
                Regex("""(?:fibra\s*alimentar|fibras?|dietary\s*fiber)\D{0,20}(\d+(?:[.,]\d+)?)\s*g""", RegexOption.IGNORE_CASE)
            )
        ) ?: 0.0

        val serving = extractNumber(
            text,
            listOf(
                Regex("""por[çc][aã]o\D{0,15}(\d+(?:[.,]\d+)?)\s*(?:g|ml)""", RegexOption.IGNORE_CASE),
                Regex("""serving\s*size\D{0,15}(\d+(?:[.,]\d+)?)\s*(?:g|ml)""", RegexOption.IGNORE_CASE)
            )
        ) ?: 100.0

        // Precisa ter encontrado ao menos calorias ou dois macros para ser um rótulo válido
        if (calories == null && (carbs == null || protein == null)) {
            return null
        }

        val resolvedCarbs = carbs ?: 0.0
        val resolvedProtein = protein ?: 0.0
        val resolvedCalories = calories ?: (resolvedCarbs * 4.0 + resolvedProtein * 4.0 + fat * 9.0)

        // Normaliza para valores por 100g mantendo a porção detectada como padrão
        val factor = if (serving > 0.0) 100.0 / serving else 1.0

        return ScannedFood(
            name = "Alimento escaneado (Rótulo)",
            brand = "Leitura OCR",
            barcode = null,
            caloriesPer100g = resolvedCalories * factor,
            carbsPer100g = resolvedCarbs * factor,
            proteinPer100g = resolvedProtein * factor,
            fatPer100g = fat * factor,
            fiberPer100g = fiber * factor,
            defaultServingGrams = serving.coerceIn(10.0, 1000.0),
            sourceLabel = "OCR de Rótulo Nutricional"
        )
    }

    private fun extractNumber(text: String, patterns: List<Regex>): Double? {
        for (regex in patterns) {
            val match = regex.find(text) ?: continue
            val parsed = match.groupValues[1].replace(',', '.').toDoubleOrNull()
            if (parsed != null && parsed >= 0.0) return parsed
        }
        return null
    }
}
