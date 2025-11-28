package dev.esandamzapp.saborperuapp.data.model


data class UsuarioRequest(
    val user_id: Int,
    val nombre: String,
    val apellido: String,
    val email: String,
    val foto_perfil: String? = null,
    val genero: String,
    val fecha_nacimiento: String,
    val telefono: String,
    val estado: String = "activo"
)


