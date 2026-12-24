package com.vitasync.health.data.food

/**
 * Catálogo offline de alimentos comuns no Brasil baseado na Tabela TACO (UNICAMP).
 * Todos os valores são por 100g.
 */
object BrazilianFoodCatalog {

    val items: List<ScannedFood> = listOf(
        ScannedFood("Arroz branco cozido", "Tabela TACO", null, 128.0, 28.1, 2.5, 0.2, 1.6, 150.0, "Tabela TACO"),
        ScannedFood("Arroz integral cozido", "Tabela TACO", null, 124.0, 25.8, 2.6, 1.0, 2.7, 150.0, "Tabela TACO"),
        ScannedFood("Feijão carioca cozido", "Tabela TACO", null, 76.0, 13.6, 4.8, 0.5, 8.5, 100.0, "Tabela TACO"),
        ScannedFood("Feijão preto cozido", "Tabela TACO", null, 77.0, 14.0, 4.5, 0.5, 8.4, 100.0, "Tabela TACO"),
        ScannedFood("Peito de frango grelhado", "Tabela TACO", null, 159.0, 0.0, 32.0, 2.5, 0.0, 150.0, "Tabela TACO"),
        ScannedFood("Sobrecoxa de frango assada", "Tabela TACO", null, 215.0, 0.0, 26.8, 11.2, 0.0, 150.0, "Tabela TACO"),
        ScannedFood("Carne bovina (Patinho grelhado)", "Tabela TACO", null, 219.0, 0.0, 35.9, 7.3, 0.0, 150.0, "Tabela TACO"),
        ScannedFood("Carne moída refogada", "Tabela TACO", null, 212.0, 0.0, 26.7, 10.9, 0.0, 120.0, "Tabela TACO"),
        ScannedFood("Filé de tilápia grelhado", "Tabela TACO", null, 128.0, 0.0, 26.2, 2.7, 0.0, 150.0, "Tabela TACO"),
        ScannedFood("Salmão grelhado", "Tabela TACO", null, 243.0, 0.0, 26.1, 14.5, 0.0, 150.0, "Tabela TACO"),
        ScannedFood("Ovo de galinha cozido", "Tabela TACO", null, 146.0, 0.6, 13.3, 9.5, 0.0, 50.0, "Tabela TACO"),
        ScannedFood("Ovo mexido", "Tabela TACO", null, 166.0, 1.6, 11.1, 12.2, 0.0, 100.0, "Tabela TACO"),
        ScannedFood("Banana prata", "Tabela TACO", null, 98.0, 26.0, 1.3, 0.1, 2.0, 90.0, "Tabela TACO"),
        ScannedFood("Banana nanica", "Tabela TACO", null, 92.0, 23.8, 1.4, 0.1, 1.9, 100.0, "Tabela TACO"),
        ScannedFood("Maçã Fuji com casca", "Tabela TACO", null, 56.0, 15.2, 0.3, 0.0, 1.3, 130.0, "Tabela TACO"),
        ScannedFood("Laranja pera", "Tabela TACO", null, 37.0, 8.9, 1.0, 0.1, 0.8, 150.0, "Tabela TACO"),
        ScannedFood("Abacate", "Tabela TACO", null, 96.0, 6.0, 1.2, 8.4, 6.3, 100.0, "Tabela TACO"),
        ScannedFood("Mamão papaia", "Tabela TACO", null, 40.0, 10.4, 0.5, 0.1, 1.0, 150.0, "Tabela TACO"),
        ScannedFood("Morango", "Tabela TACO", null, 30.0, 6.8, 0.9, 0.3, 1.7, 100.0, "Tabela TACO"),
        ScannedFood("Uva Itália", "Tabela TACO", null, 53.0, 13.6, 0.7, 0.2, 0.9, 100.0, "Tabela TACO"),
        ScannedFood("Pão francês", "Tabela TACO", null, 300.0, 58.6, 8.0, 3.1, 2.3, 50.0, "Tabela TACO"),
        ScannedFood("Pão de forma integral", "Tabela TACO", null, 253.0, 49.9, 9.4, 3.7, 6.9, 50.0, "Tabela TACO"),
        ScannedFood("Tapioca (goma hidratada)", "Tabela TACO", null, 240.0, 59.6, 0.1, 0.0, 0.2, 70.0, "Tabela TACO"),
        ScannedFood("Cuscuz de milho cozido", "Tabela TACO", null, 113.0, 25.3, 2.2, 0.7, 2.1, 130.0, "Tabela TACO"),
        ScannedFood("Aveia em flocos", "Tabela TACO", null, 394.0, 66.6, 13.9, 8.5, 9.1, 40.0, "Tabela TACO"),
        ScannedFood("Batata doce cozida", "Tabela TACO", null, 77.0, 18.4, 0.6, 0.1, 2.2, 150.0, "Tabela TACO"),
        ScannedFood("Batata inglesa cozida", "Tabela TACO", null, 52.0, 11.9, 1.2, 0.0, 1.3, 150.0, "Tabela TACO"),
        ScannedFood("Mandioca cozida", "Tabela TACO", null, 125.0, 30.1, 0.6, 0.3, 1.6, 120.0, "Tabela TACO"),
        ScannedFood("Macarrão cozido", "Tabela TACO", null, 157.0, 30.9, 5.8, 0.9, 1.8, 160.0, "Tabela TACO"),
        ScannedFood("Whey Protein Concentrado", "Suplemento", null, 400.0, 10.0, 80.0, 5.0, 0.0, 30.0, "Tabela TACO"),
        ScannedFood("Leite integral", "Tabela TACO", null, 61.0, 4.7, 3.2, 3.3, 0.0, 200.0, "Tabela TACO"),
        ScannedFood("Leite desnatado", "Tabela TACO", null, 35.0, 4.9, 3.4, 0.2, 0.0, 200.0, "Tabela TACO"),
        ScannedFood("Iogurte natural integral", "Tabela TACO", null, 51.0, 1.9, 4.1, 3.0, 0.0, 170.0, "Tabela TACO"),
        ScannedFood("Queijo minas frescal", "Tabela TACO", null, 264.0, 3.2, 17.4, 20.2, 0.0, 50.0, "Tabela TACO"),
        ScannedFood("Queijo muçarela", "Tabela TACO", null, 330.0, 3.0, 22.6, 25.2, 0.0, 40.0, "Tabela TACO"),
        ScannedFood("Requeijão cremoso", "Tabela TACO", null, 257.0, 2.4, 9.6, 23.4, 0.0, 30.0, "Tabela TACO"),
        ScannedFood("Pasta de amendoim integral", "Tabela TACO", null, 588.0, 20.0, 25.0, 50.0, 6.0, 20.0, "Tabela TACO"),
        ScannedFood("Castanha-do-pará", "Tabela TACO", null, 643.0, 15.1, 14.5, 63.5, 7.9, 20.0, "Tabela TACO"),
        ScannedFood("Salada verde (Alface + Tomate)", "Tabela TACO", null, 15.0, 2.9, 1.1, 0.2, 1.5, 100.0, "Tabela TACO"),
        ScannedFood("Brócolis cozido", "Tabela TACO", null, 25.0, 4.4, 2.1, 0.5, 3.4, 100.0, "Tabela TACO"),
        ScannedFood("Cenoura cozida", "Tabela TACO", null, 30.0, 6.7, 0.8, 0.2, 2.6, 100.0, "Tabela TACO"),
        ScannedFood("Açaí na tigela (com xarope)", "Referência BR", null, 110.0, 18.0, 1.2, 3.8, 2.2, 250.0, "Referência BR"),
        ScannedFood("Pão de queijo assado", "Tabela TACO", null, 363.0, 34.2, 5.1, 24.6, 0.6, 60.0, "Tabela TACO"),
        ScannedFood("Pizza de muçarela", "Referência BR", null, 266.0, 33.0, 11.4, 9.8, 2.3, 120.0, "Referência BR"),
        ScannedFood("Hambúrguer artesanal", "Referência BR", null, 254.0, 24.0, 14.5, 11.2, 1.4, 180.0, "Referência BR"),
        ScannedFood("Café preto sem açúcar", "Tabela TACO", null, 2.0, 0.3, 0.1, 0.0, 0.0, 150.0, "Tabela TACO")
    )

    fun search(query: String): List<ScannedFood> {
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) return items
        return items.filter {
            it.name.lowercase().contains(normalized) ||
                it.brand.lowercase().contains(normalized)
        }
    }

    /**
     * Mapeia rótulos do Google ML Kit Image Labeling (em inglês) para alimentos da Tabela TACO.
     */
    fun matchImageLabels(labels: List<String>): ScannedFood? {
        val lower = labels.map { it.lowercase() }
        val keywordMap = listOf(
            listOf("banana") to "Banana prata",
            listOf("apple") to "Maçã Fuji com casca",
            listOf("orange", "citrus", "tangerine") to "Laranja pera",
            listOf("strawberry", "berry") to "Morango",
            listOf("grape") to "Uva Itália",
            listOf("avocado") to "Abacate",
            listOf("egg") to "Ovo de galinha cozido",
            listOf("bread", "baguette", "bun", "baked goods", "toast") to "Pão francês",
            listOf("rice") to "Arroz branco cozido",
            listOf("bean") to "Feijão carioca cozido",
            listOf("chicken", "poultry") to "Peito de frango grelhado",
            listOf("steak", "beef", "meat", "roast") to "Carne bovina (Patinho grelhado)",
            listOf("fish", "salmon", "seafood") to "Salmão grelhado",
            listOf("salad", "vegetable", "leaf", "lettuce") to "Salada verde (Alface + Tomate)",
            listOf("broccoli") to "Brócolis cozido",
            listOf("carrot") to "Cenoura cozida",
            listOf("pasta", "noodle", "spaghetti") to "Macarrão cozido",
            listOf("potato") to "Batata inglesa cozida",
            listOf("pizza") to "Pizza de muçarela",
            listOf("burger", "hamburger", "sandwich") to "Hambúrguer artesanal",
            listOf("cheese", "dairy") to "Queijo minas frescal",
            listOf("yogurt") to "Iogurte natural integral",
            listOf("milk") to "Leite integral",
            listOf("coffee", "espresso", "cup") to "Café preto sem açúcar",
            listOf("oat", "cereal", "granola") to "Aveia em flocos",
            listOf("fruit") to "Banana prata",
            listOf("dish", "meal", "food", "cuisine") to "Arroz branco cozido"
        )

        for ((keywords, targetName) in keywordMap) {
            if (lower.any { label -> keywords.any { kw -> label.contains(kw) } }) {
                return items.firstOrNull { it.name == targetName }
            }
        }
        return null
    }
}
