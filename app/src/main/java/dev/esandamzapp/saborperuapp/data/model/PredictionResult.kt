package dev.esandamzapp.saborperuapp.data.model

data class NutritionInfo(
    val calorias: Int,
    val proteina: Int,
    val grasas: Int,
    val carbohidratos: Int,
    val descripcion: String
)

data class PredictionResult(
    val plato: String,
    val confianza: Double,
    val informacion_nutricional: NutritionInfo
)
