package dev.esandamzapp.saborperuapp.utils



object SessionManager {
    // Puedes almacenar aquí el ID del usuario actual
    var userId: Int? = null

    // Si necesitas almacenar otros datos de sesión como token, username, etc.
    var accessToken: String? = null
    var username: String? = null

    // También podrías agregar funciones utilitarias
    fun clearSession() {
        userId = null
        accessToken = null
        username = null
    }

    fun isLoggedIn(): Boolean {
        return userId != null
    }
}
