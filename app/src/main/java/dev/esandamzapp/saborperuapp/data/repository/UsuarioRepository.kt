package dev.esandamzapp.saborperuapp.data.repository

import dev.esandamzapp.saborperuapp.data.model.S3LoadResponse
import dev.esandamzapp.saborperuapp.data.model.Usuario
import dev.esandamzapp.saborperuapp.data.remote.ApiClient
import okhttp3.MultipartBody

class UsuarioRepository {

    private val api = ApiClient.instance

    // 🔹 Obtener usuario por ID
    suspend fun getUsuario(userId: Int): Usuario {
        return api.getUsuario(userId)
    }

    // 🔹 Actualizar usuario existente
    suspend fun updateUsuario(userId: Int, usuario: Usuario): Usuario {
        return api.updateUsuario(userId, usuario)
    }

    // 🔹 Subir imagen a AWS S3 (nuevo endpoint)
    suspend fun uploadProfileImage(filePart: MultipartBody.Part): S3LoadResponse {
        return api.uploadProfileImage(filePart)
    }
}
