package dev.esandamzapp.saborperuapp.data.repository

class AuthRepository {

    // Simulación de API (reemplaza con Retrofit luego)
    fun login(username: String, password: String): Boolean {
        return username == "admin" && password == "1234"
    }

    fun register(username: String, email: String, password: String): Boolean {
        return username.isNotBlank() && email.isNotBlank() && password.length >= 4
    }
}
