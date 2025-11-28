package dev.esandamzapp.saborperuapp.data.model

data class FavoriteDish(
    val name: String,
    val imageRes: Int,  // Este será un recurso local tipo R.drawable.plato
    val calories: Int,
    val proteins: Int,
    val carbs: Int
)
