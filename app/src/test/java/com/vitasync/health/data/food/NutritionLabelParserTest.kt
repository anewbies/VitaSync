package com.vitasync.health.data.food

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class NutritionLabelParserTest {

    @Test
    fun parsesBrazilianAnvisaLabelCorrectly() {
        val sampleOcr = """
            INFORMAÇÃO NUTRICIONAL
            Porção 50g (2 fatias)
            Valor energético 130 kcal
            Carboidratos 24,5 g
            Proteínas 5,2 g
            Gorduras totais 1,8 g
            Fibra alimentar 3,1 g
        """.trimIndent()

        val parsed = NutritionLabelParser.parseFromOcrText(sampleOcr)
        assertNotNull(parsed)
        // Porção de 50g normalizada para 100g -> dobra os valores por 100g, e ao escalar para 50g volta ao original
        assertEquals(50.0, parsed!!.defaultServingGrams, 0.01)
        assertEquals(130.0, parsed.scaledCalories(50.0), 0.1)
        assertEquals(24.5, parsed.scaledCarbs(50.0), 0.1)
        assertEquals(5.2, parsed.scaledProtein(50.0), 0.1)
        assertEquals(1.8, parsed.scaledFat(50.0), 0.1)
        assertEquals(3.1, parsed.scaledFiber(50.0), 0.1)
    }

    @Test
    fun matchesMlKitVisualLabelsToTacoCatalog() {
        val food = BrazilianFoodCatalog.matchImageLabels(listOf("Food", "Banana", "Fruit"))
        assertNotNull(food)
        assertEquals("Banana prata", food!!.name)
    }
}
