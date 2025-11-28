package dev.esandamzapp.saborperuapp.data.model

data class LoginResponse(
    val access_token: String,
    val username: String,
    val user_id: Int // ✅ Agregado
)

