package dev.esandamzapp.saborperuapp.data.model

data class AverageNutrients(
    val avg_calories: Double,
    val avg_proteins: Double,
    val avg_fats: Double,
    val avg_carbs: Double
)

data class MealCount(
    val day: String,
    val count: Int
)

data class TopMeal(
    val meal_name: String,
    val count: Int
)

data class GlobalStats(
    val total_meals: Int,
    val avg_calories: Double
)
data class NutrientRatio(
    val proteins_pct: Double,
    val fats_pct: Double,
    val carbs_pct: Double
)

data class CaloriesTrend(
    val slope: Double,
    val intercept: Double,
    val trend: String,
    val days: List<String>,
    val avg_calories: List<Double>
)
data class WeeklyCalories(
    val day: String,
    val avg_calories: Float
)
