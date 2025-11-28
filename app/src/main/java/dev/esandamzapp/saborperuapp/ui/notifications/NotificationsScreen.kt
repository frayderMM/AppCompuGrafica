package dev.esandamzapp.saborperuapp.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class NotificationItem(
    val title: String,
    val description: String,
    val icon: @Composable () -> Unit,
    val time: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(navController: NavController) {

    val cremaFondo = Color(0xFFFFF9E8)
    val amarilloDorado = Color(0xFFF2C94C)
    val textoNegro = Color(0xFF1A1A1A)

    // ==========================
    // Lista mejorada de mockups
    // ==========================
    val notifications = listOf(
        NotificationItem(
            title = "Análisis completado",
            description = "Tu plato Ají de Gallina fue analizado correctamente.",
            icon = {
                Icon(
                    Icons.Default.Analytics,
                    contentDescription = null,
                    tint = amarilloDorado
                )
            },
            time = "Hace 2 horas"
        ),
        NotificationItem(
            title = "Consejo saludable",
            description = "Recomendación del día: agrega más verduras a tu dieta 🥗.",
            icon = {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = amarilloDorado
                )
            },
            time = "Hoy 08:15 AM"
        ),
        NotificationItem(
            title = "Actualización disponible",
            description = "Nueva versión disponible. ¡Incluye mejoras en rendimiento!",
            icon = {
                Icon(
                    Icons.Default.Update,
                    contentDescription = null,
                    tint = amarilloDorado
                )
            },
            time = "Ayer"
        ),
        NotificationItem(
            title = "Objetivo semanal",
            description = "Vas alcanzando 80% de tu objetivo de escaneos 🎯.",
            icon = {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = amarilloDorado
                )
            },
            time = "Esta semana"
        ),
        NotificationItem(
            title = "Nuevo logro desbloqueado",
            description = "Has escaneado 50 platos este mes. 🎉 ¡Buen trabajo!",
            icon = {
                Icon(
                    Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = amarilloDorado
                )
            },
            time = "Hace 3 días"
        )
    )

    Scaffold(
        containerColor = cremaFondo,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Notificaciones",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = textoNegro
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = amarilloDorado
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = cremaFondo
                )
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            notifications.forEach { notification ->
                NotificationCard(notification)
            }
        }
    }
}

@Composable
fun NotificationCard(notification: NotificationItem) {

    val amarilloDorado = Color(0xFFF2C94C)
    val textoNegro = Color(0xFF1A1A1A)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .padding(18.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono circular elegante
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFF3C4)), // pastel amarillo
                contentAlignment = Alignment.Center
            ) {
                notification.icon()
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    notification.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = textoNegro
                )
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    notification.description,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    notification.time,
                    fontSize = 12.sp,
                    color = amarilloDorado,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
