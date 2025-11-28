package dev.esandamzapp.saborperuapp.ui.auth

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import dev.esandamzapp.saborperuapp.navigation.Screen
import dev.esandamzapp.saborperuapp.data.model.LoginRequest
import dev.esandamzapp.saborperuapp.data.model.LoginResponse
import dev.esandamzapp.saborperuapp.data.remote.ApiClient
import dev.esandamzapp.saborperuapp.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController) {

    // ⚠️ Estructura original intacta
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // 🎨 PALETA
    val dorado = Color(0xFFFFC107)
    val fondoSuave = Color(0xFFFFF8E1) // blanco crema sutil
    val textoNegro = Color(0xFF111111)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoSuave)
    ) {

        // ⭐ Fondo decorativo superior — estilo dorado pastel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(dorado.copy(alpha = 0.65f))
        )

        // ⭐ Fondo decorativo círculo inferior
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(200.dp)
                .offset(x = (40).dp, y = 40.dp)
                .clip(CircleShape)
                .background(dorado.copy(alpha = 0.55f))
        )

        // ⭐ Contenido principal — Login MÁS ARRIBA como pediste
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Top,   // <--- AHORA ARRIBA
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(60.dp))

            // ⭐ TÍTULO LOGIN BLANCO COMO PEDISTE
            Text(
                text = "Login",
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(40.dp))

            // ⭐ CAMPOS
            Column(modifier = Modifier.fillMaxWidth()) {

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = {
                        Text("Usuario", color = textoNegro.copy(alpha = 0.7f))
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Person, tint = dorado, contentDescription = null)
                    },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = dorado,
                        unfocusedIndicatorColor = dorado.copy(alpha = 0.5f),
                        cursorColor = textoNegro,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedTextColor = textoNegro,
                        unfocusedTextColor = textoNegro
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = {
                        Text("Contraseña", color = textoNegro.copy(alpha = 0.7f))
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, tint = dorado, contentDescription = null)
                    },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    enabled = !isLoading,
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = dorado,
                        unfocusedIndicatorColor = dorado.copy(alpha = 0.5f),
                        cursorColor = textoNegro,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedTextColor = textoNegro,
                        unfocusedTextColor = textoNegro
                    )
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ⭐ BOTÓN LOGIN (SIN CAMBIAR LÓGICA)
            if (isLoading) {
                CircularProgressIndicator(color = dorado, modifier = Modifier.size(48.dp))
            } else {
                IconButton(
                    onClick = {
                        if (username.isBlank() || password.isBlank()) {
                            Toast.makeText(context, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
                            return@IconButton
                        }

                        isLoading = true
                        val request = LoginRequest(username = username, password = password)

                        ApiClient.instance.login(request).enqueue(object :
                            Callback<LoginResponse> {
                            override fun onResponse(
                                call: Call<LoginResponse>,
                                response: Response<LoginResponse>
                            ) {
                                isLoading = false
                                if (response.isSuccessful) {
                                    val user = response.body()
                                    SessionManager.userId = user?.user_id
                                    SessionManager.username = user?.username
                                    SessionManager.accessToken = user?.access_token

                                    Toast.makeText(
                                        context,
                                        "Bienvenido ${user?.username}",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                } else {
                                    Toast.makeText(context, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
                                }
                            }

                            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                                isLoading = false
                                Toast.makeText(
                                    context,
                                    "Error de conexión: ${t.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        })
                    },
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(dorado)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Login",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(80.dp))

            // ⭐ BOTÓN REGISTRAR — SIN CAMBIAR LÓGICA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                OutlinedButton(
                    onClick = { navController.navigate(Screen.Register0.route) },
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(2.dp, dorado),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = dorado
                    ),
                    modifier = Modifier
                        .width(140.dp)
                        .height(48.dp),
                    enabled = !isLoading
                ) {
                    Text(text = "Registrar", fontSize = 16.sp)
                }
            }
        }
    }
}
