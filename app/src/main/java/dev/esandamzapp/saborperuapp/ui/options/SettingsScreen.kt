package dev.esandamzapp.saborperuapp.ui.options

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import dev.esandamzapp.saborperuapp.navigation.Screen
import dev.esandamzapp.saborperuapp.ui.viewmodel.UsuarioViewModel
import dev.esandamzapp.saborperuapp.utils.SessionManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController? = null,
    viewModel: UsuarioViewModel = viewModel()
) {

    // 🎨 Colores corporativos
    val crema = Color(0xFFFFF9E8)
    val amarillo = Color(0xFFF2C94C)
    val doradoOscuro = Color(0xFFE0B043)
    val negro = Color(0xFF1A1A1A)

    // 🔹 Lista de opciones
    val options = remember {
        listOf(
            SettingOption("Editar Perfil", Icons.Default.Person) {
                val userId = SessionManager.userId
                userId?.let { id -> navController?.navigate("editar-perfil/$id") }
            },
            SettingOption("Idioma", Icons.Default.Language) {
                navController?.navigate(Screen.Language.route)
            },
            SettingOption("Notificaciones", Icons.Default.Notifications) {
                navController?.navigate(Screen.Notifications.route)
            },
            SettingOption("Ayuda", Icons.Default.Help) {
                navController?.navigate(Screen.HelpScreen.route)
            },
            SettingOption("Información de la App", Icons.Default.Info) {
                navController?.navigate(Screen.InfoScreen.route)
            },
            SettingOption("Cerrar Sesión", Icons.Default.ExitToApp) {
                SessionManager.clearSession()
                navController?.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }

    // 🔹 UI General
    Scaffold(
        containerColor = crema,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Ajustes de Cuenta",
                        fontSize = MaterialTheme.typography.titleLarge.fontSize,
                        fontWeight = FontWeight.ExtraBold,
                        color = negro
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController?.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = amarillo
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = crema)
            )
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // -----------------------------------------------------
            // 🔶 CONTENEDOR DE OPCIONES
            // -----------------------------------------------------
            items(options) { option ->
                SettingItem(option = option, amarillo = amarillo, negro = negro)
            }
        }
    }
}

// ===========================================================
// 🔹 Data class de opción
// ===========================================================
data class SettingOption(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

// ===========================================================
// 🔹 Ítem individual de ajustes (Rediseñado)
// ===========================================================
@Composable
fun SettingItem(option: SettingOption, amarillo: Color, negro: Color) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .clickable { option.onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .fillMaxWidth()
        ) {

            // 🔹 Icono dorado
            Icon(
                imageVector = option.icon,
                contentDescription = option.title,
                tint = amarillo,
                modifier = Modifier.size(26.dp)
            )

            Spacer(modifier = Modifier.width(18.dp))

            // 🔹 Texto de la opción
            Text(
                text = option.title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                color = negro,
                modifier = Modifier.weight(1f)
            )

            // 🔹 Flecha dorada derecha
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = null,
                tint = amarillo,
                modifier = Modifier
                    .size(22.dp)
                    .rotate(180f)
            )
        }
    }
}
