package dev.esandamzapp.saborperuapp.data.model

data class MealHistoryCreate(
    val usuario_id: Int,
    val meal_name: String,
    val method: String,
    val confidence: Double,
    val calories: Double,
    val proteins: Double,
    val fats: Double,
    val carbs: Double,
    val image_url: String
)
