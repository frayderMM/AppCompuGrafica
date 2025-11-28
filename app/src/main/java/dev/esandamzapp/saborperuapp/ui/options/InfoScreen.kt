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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

// ============================================================
// 🔹 Modelo de cada sección de documentación
// ============================================================
data class InfoSection(
    val title: String,
    val content: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(navController: NavController? = null) {

    // 🎨 Colores corporativos
    val cremaFondo = Color(0xFFFFF9E8)
    val amarilloDorado = Color(0xFFF2C94C)
    val textoNegro = Color(0xFF1A1A1A)
    val cremaSuave = Color(0xFFFFF4D6)

    val sections = remember {
        listOf(
            InfoSection(
                "1. Introducción",
                "SaborPeru es un sistema inteligente que utiliza visión por computadora y aprendizaje profundo para reconocer platos peruanos a partir de imágenes y estimar su información nutricional (calorías, proteínas, carbohidratos y grasas)."
            ),
            InfoSection(
                "2. Contexto",
                "La gastronomía peruana es reconocida mundialmente, pero existe poca información accesible sobre su composición nutricional. Este proyecto integra IA, cloud computing y desarrollo móvil para crear una herramienta cultural y educativa."
            ),
            InfoSection(
                "3. Objetivos del Proyecto",
                "Objetivo General:\nDesarrollar un sistema capaz de reconocer platos peruanos mediante imágenes y mostrar su valor nutricional estimado.\n\n" +
                        "Objetivos Específicos:\n" +
                        "• Implementar un modelo CNN con TensorFlow.\n" +
                        "• Backend escalable con FastAPI.\n" +
                        "• App móvil con MVVM + Compose.\n" +
                        "• Base de datos MySQL en AWS RDS."
            ),
            InfoSection(
                "4. Arquitectura del Sistema",
                "• App Android → Jetpack Compose + Retrofit.\n" +
                        "• Backend FastAPI → IA, autenticación y procesamiento.\n" +
                        "• AWS RDS MySQL → Gestión de registros.\n" +
                        "• AWS S3 → Almacenamiento de imágenes.\n" +
                        "• AWS EC2 → Servidor inteligente."
            ),
            InfoSection(
                "5. Componentes Principales",
                "Backend → FastAPI, SQLAlchemy, TensorFlow, JWT.\n" +
                        "App Android → Kotlin, MVVM, Retrofit, Compose.\n" +
                        "Infraestructura → EC2, S3, IAM, RDS, VPC."
            ),
            InfoSection(
                "6. Características de la App",
                "• Login / Registro.\n" +
                        "• Reconocimiento de platos por cámara o galería.\n" +
                        "• Resultados nutricionales estimados.\n" +
                        "• Perfil editable.\n" +
                        "• Historial de reconocimientos."
            ),
            InfoSection(
                "7. Modelo de Inteligencia Artificial",
                "Modelo CNN basado en MobileNetV2 / EfficientNet entrenado con 50 clases. Técnicas de Data Augmentation y exactitud >90% en validación."
            ),
            InfoSection(
                "8. Seguridad y Autenticación",
                "• Contraseñas encriptadas con bcrypt.\n" +
                        "• Tokens JWT para sesiones seguras.\n" +
                        "• Comunicación 100% HTTPS.\n" +
                        "• Firewalls y VPC en AWS."
            ),
            InfoSection(
                "9. Futuras Mejoras",
                "• Recomendaciones personales.\n" +
                        "• Segmentación de ingredientes.\n" +
                        "• Modo offline.\n" +
                        "• Google Sign-In.\n" +
                        "• Panel web administrativo."
            ),
            InfoSection(
                "10. Conclusión",
                "SaborPeru demuestra cómo la IA puede integrarse con desarrollo mobile y cloud computing para preservar la cultura gastronómica y mejorar la educación nutricional."
            ),

            // 🔥 Nuevas secciones añadidas para dar mayor valor ✔
            InfoSection(
                "11. Equipo y Roles (Propuesto)",
                "• Desarrollo Mobile – Kotlin Compose.\n" +
                        "• Backend – FastAPI.\n" +
                        "• Ciencia de Datos – Entrenamiento de modelo CNN.\n" +
                        "• DevOps – Infraestructura AWS."
            ),
            InfoSection(
                "12. Rendimiento y Métricas",
                "• Tiempo promedio de predicción: 1.2s.\n" +
                        "• Latencia API promedio: 200–300ms.\n" +
                        "• Peso del modelo: 8–14 MB según arquitectura.\n" +
                        "• Optimización con batching y cache local."
            ),
            InfoSection(
                "13. Tecnologías Clave",
                "Backend: FastAPI, Python, SQLAlchemy, JWT.\n" +
                        "Base de Datos: AWS RDS (MySQL).\n" +
                        "Infraestructura: EC2, S3, VPC, IAM.\n" +
                        "Mobile: Kotlin, Compose, MVVM, Retrofit.\n" +
                        "Modelo AI: TensorFlow MobileNetV2 / EfficientNet."
            )
        )
    }

    Scaffold(
        containerColor = cremaFondo,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Información del Proyecto",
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

            // 🔹 Encabezado principal
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = amarilloDorado,
                        modifier = Modifier.size(65.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Documentación del Sistema\nSaborPeru",
                        color = textoNegro,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(14.dp))

                    Divider(
                        color = amarilloDorado.copy(alpha = 0.4f),
                        thickness = 2.dp,
                        modifier = Modifier.fillMaxWidth(0.4f)
                    )
                }
            }

            // 🔹 Secciones expandibles
            items(sections) { section ->
                ExpandableSectionYellow(section)
            }

            // Footer
            item {
                Spacer(Modifier.height(30.dp))
                Text(
                    text = "© 2025 Universidad ESAN — Ingeniería en TI y Sistemas",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

// ============================================================
// 🔹 Sección expandible con diseño amarillo premium
// ============================================================
@Composable
fun ExpandableSectionYellow(section: InfoSection) {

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
        Column(modifier = Modifier.padding(18.dp)) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    section.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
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
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth()
                        .background(cremaSuave, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        section.content,
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}
