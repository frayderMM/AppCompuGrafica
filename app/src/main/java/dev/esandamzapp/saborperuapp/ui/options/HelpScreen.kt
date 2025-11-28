package dev.esandamzapp.saborperuapp.ui.options

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

// ============================================================
// 🔹 Data class para preguntas frecuentes
// ============================================================
data class HelpItem(
    val question: String,
    val answer: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(navController: NavController? = null) {

    // 🎨 Estilo unificado SaborPeru
    val cremaFondo = Color(0xFFFFF9E8)
    val amarilloDorado = Color(0xFFF2C94C)
    val textoNegro = Color(0xFF1A1A1A)

    val faqList = remember {
        listOf(
            HelpItem(
                "¿Qué es SaborPeru?",
                "SaborPeru es una aplicación que usa IA para reconocer platos peruanos y mostrar información nutricional estimada. Busca promover educación alimentaria y la gastronomía peruana."
            ),
            HelpItem(
                "¿Cómo funciona el reconocimiento de platos?",
                "Capturas una foto, la app la envía a la nube donde un modelo CNN (MobileNetV2 / EfficientNet) reconoce el plato y devuelve sus valores nutricionales."
            ),
            HelpItem(
                "¿Mis datos personales están seguros?",
                "Sí. Usamos JWT, contraseñas encriptadas con bcrypt y comunicación totalmente cifrada mediante HTTPS."
            ),
            HelpItem(
                "¿Qué hacer si la app reconoce mal un plato?",
                "Intenta una foto con buena iluminación y un fondo neutro. En próximas versiones añadiremos segmentación para mayor precisión."
            ),
            HelpItem(
                "¿Cómo contacto a soporte?",
                "Puedes escribirnos a soporte@saborperuapp.com o visitar github.com/frayderMM/saborperu-api."
            )
        )
    }

    Scaffold(
        containerColor = cremaFondo,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Centro de Ayuda",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = textoNegro
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController?.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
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
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // Encabezado
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Help,
                        contentDescription = null,
                        tint = amarilloDorado,
                        modifier = Modifier.size(70.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "¿Necesitas ayuda?",
                        color = textoNegro,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        "Encuentra respuestas rápidas y canales de soporte.",
                        color = Color.DarkGray,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    Divider(
                        color = amarilloDorado.copy(alpha = 0.4f),
                        thickness = 2.dp,
                        modifier = Modifier.fillMaxWidth(0.5f)
                    )
                }
            }

            // Preguntas frecuentes
            items(faqList) { faq ->
                ExpandableHelpItem(faq)
            }

            // Contacto final
            item {
                Spacer(Modifier.height(30.dp))

                Divider(color = amarilloDorado.copy(alpha = 0.3f))

                Spacer(Modifier.height(20.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "¿Aún tienes dudas?",
                        fontWeight = FontWeight.Bold,
                        color = textoNegro,
                        fontSize = 16.sp
                    )

                    Spacer(Modifier.height(10.dp))

                    Text("📧 soporte@saborperuapp.com", color = textoNegro, fontSize = 14.sp)
                    Text("🌐 github.com/frayderMM/saborperu-api", color = textoNegro, fontSize = 14.sp)

                    Spacer(Modifier.height(25.dp))

                    Text(
                        "© 2025 SaborPeru — Universidad ESAN",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

// ============================================================
// 🔹 Ítems expandibles con diseño amarillo premium
// ============================================================
@Composable
fun ExpandableHelpItem(faq: HelpItem) {

    val amarilloDorado = Color(0xFFF2C94C)
    val cremaSuave = Color(0xFFFFF4D6)
    val textoNegro = Color(0xFF1A1A1A)

    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = faq.question,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = textoNegro,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = amarilloDorado,
                    modifier = Modifier.size(26.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Spacer(Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(cremaSuave)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = faq.answer,
                            fontSize = 14.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }
    }
}
