package dev.esandamzapp.saborperuapp.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.esandamzapp.saborperuapp.data.model.Usuario
import dev.esandamzapp.saborperuapp.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class UsuarioViewModel : ViewModel() {

    private val repository = UsuarioRepository()

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario

    // ===============================
    //  🔹 Cargar datos del usuario
    // ===============================
    fun cargarUsuario(userId: Int) {
        viewModelScope.launch {
            try {
                val user = repository.getUsuario(userId)
                _usuario.value = user
            } catch (e: Exception) {
                e.printStackTrace()
                // Aquí puedes mostrar un mensaje de error o loguear
            }
        }
    }

    // ===============================
    //  🔹 Actualizar datos del usuario
    // ===============================
    fun actualizarUsuario(usuario: Usuario) {
        viewModelScope.launch {
            try {
                repository.updateUsuario(usuario.user_id, usuario)
                _usuario.value = usuario
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // ===============================
    //  🆕 Subir imagen a AWS S3
    // ===============================
    suspend fun uploadImageToS3(context: Context, uri: Uri): String? {
        return try {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val fileName = "profile_${System.currentTimeMillis()}.jpg"

            // Crear MultipartBody.Part para Retrofit
            val requestFile = MultipartBody.Part.createFormData(
                "file",
                fileName,
                inputStream.readBytes().toRequestBody("image/*".toMediaTypeOrNull())
            )

            // Llamar al repositorio que hace la petición Retrofit
            val response = repository.uploadProfileImage(requestFile)

            // Retornar la URL pública si la subida fue exitosa
            response.url
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
