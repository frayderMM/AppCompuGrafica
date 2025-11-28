package dev.esandamzapp.saborperuapp.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.esandamzapp.saborperuapp.data.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository() // puedes inyectar con Hilt si usas DI
) : ViewModel() {

    var username by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    var isLoggedIn by mutableStateOf(false)
    var isRegistered by mutableStateOf(false)

    fun login(onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (username.isBlank() || password.isBlank()) {
            onError("Todos los campos son obligatorios")
            return
        }

        isLoading = true
        viewModelScope.launch {
            delay(1000) // Simulación de red
            val success = repository.login(username, password)
            isLoading = false
            if (success) {
                isLoggedIn = true
                onSuccess()
            } else {
                onError("Credenciales incorrectas")
            }
        }
    }

    fun register(onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            onError("Todos los campos son obligatorios")
            return
        }

        isLoading = true
        viewModelScope.launch {
            delay(1000) // Simulación de red
            val success = repository.register(username, email, password)
            isLoading = false
            if (success) {
                isRegistered = true
                onSuccess()
            } else {
                onError("Error al registrar usuario")
            }
        }
    }

    fun resetState() {
        isLoggedIn = false
        isRegistered = false
        errorMessage = null
        isLoading = false
        username = ""
        email = ""
        password = ""
    }
}
