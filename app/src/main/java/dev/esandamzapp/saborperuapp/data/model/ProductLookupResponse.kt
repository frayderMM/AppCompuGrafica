package dev.esandamzapp.saborperuapp.data.model

data class ProductLookupResponse(
    val code: String,
    val product_name: String?,
    val brand: String?,
    val categories: String?,
    val description: String?,
    val image: String?,
    val nutritional: NutritionalInfo?,
    val source: String?
)

data class NutritionalInfo(
    val calorias: Double?,
    val proteina: Double?,
    val grasas: Double?,
    val carbohidratos: Double?
)
