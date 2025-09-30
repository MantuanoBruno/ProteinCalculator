package com.example.metadeproteina.components

data class FoodItem(
    val name: String,
    val quantity: String,
    val protein: Double
)

class ProteinCalculator(
    private val proteinTable: Map<String, Double?> = defaultProteinTable
) {
    private val foodList = mutableListOf<FoodItem>()

    fun calculateProteinGoal(weight: Double): Pair<Double, Double> {
        if (weight <= 0) return Pair(0.0, 0.0)  // Validação
        return Pair(weight * 1.6, weight * 2.2)  // Mínimo e máximo recomendado
    }

    fun addFood(food: String, quantity: String): FoodItem? {
        val protein = calculateProtein(food, quantity)
        if (protein <= 0) return null
        val item = FoodItem(food.trim(), quantity.trim(), protein)
        foodList.add(item)
        return item
    }

    fun calculateProtein(food: String, quantity: String): Double {
        val key = food.lowercase().trim()
        val qtyStr = quantity.filter { it.isDigit() || it == '.' }.trim()  // Extrai número
        var qty = qtyStr.toDoubleOrNull() ?: 0.0
        val unitMultiplier = when (key) {
            "ovo" -> {  // 1 ovo = ~50g
                if (qtyStr.endsWith("un") || qtyStr.contains(" ")) qty * 50.0 else qty
            }
            "whey" -> qty  // Já tratado abaixo
            else -> qty  // Outros em gramas
        }
        if (key == "whey") {
            return unitMultiplier  // Whey em g totais
        }
        val proteinPer100g = proteinTable[key] ?: 0.0
        return proteinPer100g * (unitMultiplier / 100.0)
    }

    fun getFoodList(): List<FoodItem> = foodList.toList()  // Retorna cópia imutável

    fun totalProtein(): Double = foodList.sumOf { it.protein }

    fun clearFoods() {
        foodList.clear()
    }

    // NOVO: Método para substituir a lista interna de alimentos
    fun setFoods(newFoods: List<FoodItem>) {
        foodList.clear()
        foodList.addAll(newFoods)
    }

    // NOVO: Sugestões básicas de receitas baseadas na meta (para bot no chat)
    fun getRecipeSuggestions(targetProtein: Double, currentTotal: Double): List<String> {
        val remaining = targetProtein - currentTotal
        if (remaining <= 0) return listOf("Parabéns! Você atingiu a meta de $targetProtein g de proteína hoje.")

        val suggestions = mutableListOf<String>()
        val foods = mapOf(
            "frango" to 31.0, "ovo" to 13.0, "atum" to 30.0, "tofu" to 8.0,
            "iogurte" to 10.0, "lentilha" to 9.0
        )

        suggestions.add("Você precisa de mais ${String.format("%.1f", remaining)}g de proteína.")
        foods.forEach { (food, prot) ->
            val neededQty = (remaining / prot) * 100  // Gramagem necessária
            if (neededQty < 500) {  // Sugestões realistas
                suggestions.add("Ideia: $food grelhado ($neededQty g) para ~${String.format("%.1f", remaining)}g de proteína.")
            }
        }
        suggestions.add("Exemplo de refeição: 100g de frango + 2 ovos + salada = ~60g proteína.")
        return suggestions
    }

    companion object {
        val defaultProteinTable = mapOf(
            "frango" to 31.0,
            "ovo" to 13.0,
            "arroz" to 2.7,
            "feijão" to 8.0,
            "carne bovina" to 26.0,
            "whey" to null,
            "queijo" to 25.0,
            "iogurte" to 10.0,
            "tofu" to 8.0,
            "lentilha" to 9.0,
            "amendoim" to 25.0,
            "atum" to 30.0,
            "salmão" to 20.0
        )
    }
}
