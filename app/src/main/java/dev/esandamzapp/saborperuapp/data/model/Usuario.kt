package dev.esandamzapp.saborperuapp.data.model

data class Usuario(
    val id: Int,
    val user_id: Int,
    val nombre: String,
    val apellido: String,
    val email: String,
    val foto_perfil: String?,
    val genero: String,
    val fecha_nacimiento: String?,
    val telefono: String?,
    val fecha_registro: String,
    val estado: String
)
