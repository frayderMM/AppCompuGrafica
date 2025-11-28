package dev.esandamzapp.saborperuapp.ui.auth

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import dev.esandamzapp.saborperuapp.data.model.RegisterRequest
import dev.esandamzapp.saborperuapp.data.model.RegisterResponse
import dev.esandamzapp.saborperuapp.data.model.Usuario
import dev.esandamzapp.saborperuapp.data.model.UsuarioRequest
import dev.esandamzapp.saborperuapp.data.remote.ApiClient
import dev.esandamzapp.saborperuapp.navigation.Screen
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// ✅ Pantalla 1
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen0(navController: NavController) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // ⭐ Fondo superior
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Color(0xFFFF5722))
        )

        // ⭐ Burbuja inferior
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(200.dp)
                .offset(x = 50.dp, y = 50.dp)
                .clip(CircleShape)
                .background(Color(0xFFFF5722))
        )

        // Contenido
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text("Crear Cuenta", fontSize = 28.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Usuario") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (username.isBlank() || password.isBlank()) {
                        message = "Por favor, completa todos los campos."
                        return@Button
                    }

                    isLoading = true
                    ApiClient.instance.register(RegisterRequest(username, password))
                        .enqueue(object : Callback<RegisterResponse> {
                            override fun onResponse(
                                call: Call<RegisterResponse>,
                                response: Response<RegisterResponse>
                            ) {
                                isLoading = false
                                val userId = response.body()?.user_id
                                if (response.isSuccessful && userId != null) {
                                    navController.navigate("register_profile/$userId")
                                } else {
                                    message = "Este usuario ya existe ❌"
                                }
                            }

                            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                                isLoading = false
                                message = "Error de conexión: ${t.localizedMessage}"
                            }
                        })
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White)
                else Text("Registrar", color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (message.isNotEmpty()) Text(message, color = Color.Red)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "¿Ya tienes cuenta? Inicia sesión",
                modifier = Modifier.clickable { navController.navigate(Screen.Login.route) }
            )
        }
    }
}


// ✅ Pantalla 2
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController, userId: Int) {
    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        imageUri = uri
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // ⭐ Fondo superior
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(Color(0xFFFF5722))
        )

        // ⭐ Burbuja inferior
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(200.dp)
                .offset(x = 50.dp, y = 50.dp)
                .clip(CircleShape)
                .background(Color(0xFFFF5722))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(50.dp))

            // Imagen
            Box(modifier = Modifier.size(100.dp)) {
                Image(
                    painter = rememberAsyncImagePainter(imageUri ?: ""),
                    contentDescription = null,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.LightGray),
                    contentScale = ContentScale.Crop
                )

                IconButton(
                    onClick = { launcher.launch("image/*") },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.Black)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(apellido, { apellido = it }, label = { Text("Apellido") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(telefono, { telefono = it }, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    loading = true
                    ApiClient.instance.crearUsuario(
                        UsuarioRequest(userId, nombre, apellido, email, imageUri?.toString() ?: "", "otro", "1990-01-01", telefono, "activo")
                    ).enqueue(object : Callback<Usuario> {
                        override fun onResponse(call: Call<Usuario>, response: Response<Usuario>) {
                            loading = false
                            if (response.isSuccessful)
                                navController.navigate(Screen.Login.route) { popUpTo(0) }
                            else mensaje = "Error del servidor"
                        }

                        override fun onFailure(call: Call<Usuario>, t: Throwable) {
                            loading = false
                            mensaje = "Error de red"
                        }
                    })
                },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
            ) {
                Text(if (loading) "Guardando..." else "Guardar perfil", color = Color.White)
            }

            if (mensaje.isNotEmpty()) Text(mensaje, color = Color.Red)
        }
    }
}
