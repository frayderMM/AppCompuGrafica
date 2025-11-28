package dev.esandamzapp.saborperuapp.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import dev.esandamzapp.saborperuapp.R
import dev.esandamzapp.saborperuapp.navigation.Screen
import dev.esandamzapp.saborperuapp.ui.viewmodel.UsuarioViewModel
import dev.esandamzapp.saborperuapp.utils.SessionManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController? = null,
    viewModel: UsuarioViewModel = viewModel()
) {
    val userId = SessionManager.userId
    val usuario by viewModel.usuario.collectAsState()

    // Cargar usuario
    LaunchedEffect(userId) {
        userId?.let { id ->
            viewModel.cargarUsuario(id)
        }
    }

    val cremaFondo = Color(0xFFFFF9E8)
    val amarilloDorado = Color(0xFFF2C94C)
    val textoNegro = Color(0xFF1A1A1A)

    Scaffold(
        containerColor = cremaFondo,
        topBar = { ProfileTopBar(navController) }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            if (usuario == null) {
                CircularProgressIndicator(
                    color = amarilloDorado,
                    modifier = Modifier.padding(top = 32.dp)
                )
                return@Column
            }

            // ==========================
            // FOTO DE PERFIL
            // ==========================
            val imagePainter = if (!usuario?.foto_perfil.isNullOrEmpty()) {
                rememberAsyncImagePainter(usuario?.foto_perfil)
            } else {
                rememberAsyncImagePainter(R.drawable.alexa)
            }

            Image(
                painter = imagePainter,
                contentDescription = "Profile Image",
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .border(4.dp, amarilloDorado, CircleShape)
                    .shadow(12.dp, CircleShape),
                contentScale = ContentScale.Crop
            )

            // (❌ Eliminado el ícono de cámara)

            Spacer(modifier = Modifier.height(14.dp))

            // ==========================
            // NOMBRE + EMAIL
            // ==========================
            Text(
                "${usuario?.nombre} ${usuario?.apellido}",
                fontSize = 24.sp,
                color = textoNegro,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                usuario?.email ?: "",
                fontSize = 16.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ==========================
            // BOTÓN EDITAR PERFIL
            // ==========================
            Button(
                onClick = {
                    userId?.let { id ->
                        navController?.navigate("editar-perfil/$id")
                    }
                },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = amarilloDorado,
                    contentColor = textoNegro
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .shadow(6.dp, RoundedCornerShape(24.dp))
            ) {
                Text(
                    "Editar Perfil",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // ==========================
            // LISTA DE OPCIONES
            // ==========================
            val options = listOf(
                "Platos Favoritos" to Icons.Default.Favorite,
                "Historial de Reconocimientos" to Icons.Default.History,
                "Información Nutricional" to Icons.Default.Info,
                "Cambiar Idioma" to Icons.Default.Language,
                "Ajustes de Cuenta" to Icons.Default.Settings,
                "Cerrar sesión" to Icons.Default.ExitToApp
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                options.forEachIndexed { index, item ->

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                when (item.first) {
                                    "Platos Favoritos" -> navController?.navigate(Screen.Favorites.route)
                                    "Historial de Reconocimientos" -> navController?.navigate(Screen.History.route)
                                    "Información Nutricional" -> navController?.navigate(Screen.NutritionInfo.route)
                                    "Cambiar Idioma" -> navController?.navigate(Screen.Language.route)
                                    "Ajustes de Cuenta" -> navController?.navigate(Screen.Settings.route)
                                    "Cerrar sesión" -> {
                                        SessionManager.clearSession()
                                        navController?.navigate(Screen.Login.route) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                }
                            }
                            .padding(vertical = 18.dp)
                    ) {

                        Icon(
                            imageVector = item.second,
                            contentDescription = item.first,
                            tint = amarilloDorado,
                            modifier = Modifier.size(26.dp)
                        )

                        Spacer(modifier = Modifier.width(20.dp))

                        Text(
                            text = item.first,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textoNegro,
                            modifier = Modifier.weight(1f)
                        )

                        Icon(
                            Icons.Default.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    if (index < options.lastIndex) {
                        Divider(
                            thickness = 1.dp,
                            color = Color(0xFFE3E3E3)
                        )
                    }
                }
            }
        }
    }
}

//
// ===============================
// 🔸 TopBar (Estilo amarillo)
// ===============================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileTopBar(navController: NavController?) {

    val cremaFondo = Color(0xFFFFF9E8)
    val amarilloDorado = Color(0xFFF2C94C)
    val textoNegro = Color(0xFF1A1A1A)
    val canNavigateBack = navController?.previousBackStackEntry != null

    TopAppBar(
        title = {
            Text(
                text = "Mi Perfil",
                fontWeight = FontWeight.ExtraBold,
                color = textoNegro,
                fontSize = 22.sp
            )
        },
        navigationIcon = {
            IconButton(onClick = {
                if (canNavigateBack) {
                    navController.popBackStack()
                } else {
                    navController?.navigate(Screen.Home.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Atrás",
                    tint = amarilloDorado
                )
            }
        },
        actions = {
            IconButton(onClick = { navController?.navigate(Screen.Settings.route) }) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "Ajustes",
                    tint = amarilloDorado
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = cremaFondo
        )
    )
}
