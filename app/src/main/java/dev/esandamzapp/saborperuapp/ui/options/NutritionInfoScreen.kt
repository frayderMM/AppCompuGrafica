package dev.esandamzapp.saborperuapp.ui.options

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import dev.esandamzapp.saborperuapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionInfoScreen(navController: NavController? = null) {

    val crema = Color(0xFFFFF7E2)
    val amarillo = Color(0xFFF2C94C)
    val doradoOscuro = Color(0xFFE0B043)
    val textoNegro = Color(0xFF1A1A1A)

    Scaffold(
        containerColor = crema,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Información Nutricional",
                        fontWeight = FontWeight.ExtraBold,
                        color = textoNegro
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = crema
                )
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {

            // -------------------------------------------------------------
            // 🔶 Introducción
            // -------------------------------------------------------------
            Text(
                "¿Por qué es importante conocer la información nutricional?",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = textoNegro
            )

            InfoCard(crema, textoNegro) {
                Text(
                    "Conocer la composición nutricional de los platos típicos te permite tomar mejores decisiones alimentarias, controlar tus porciones y mantener un estilo de vida equilibrado.",
                    fontSize = 15.sp,
                    color = textoNegro
                )
            }

            // -------------------------------------------------------------
            // 🔶 Sección Macronutrientes
            // -------------------------------------------------------------
            SectionTitle(text = "Principales Nutrientes", color = textoNegro)

            NutrientBox(
                title = "Carbohidratos",
                desc = "Principal fuente de energía del cuerpo.",
                progressColor = Color(0xFFE8B849),
                percentage = 0.60f
            )

            NutrientBox(
                title = "Proteínas",
                desc = "Forman tejidos, músculos y hormonas.",
                progressColor = Color(0xFFB68934),
                percentage = 0.25f
            )

            NutrientBox(
                title = "Grasas",
                desc = "Energía de reserva y absorción de vitaminas.",
                progressColor = Color(0xFF8F6A2C),
                percentage = 0.15f
            )

            // -------------------------------------------------------------
            // 🔶 Valores recomendados
            // -------------------------------------------------------------
            SectionTitle(text = "Valores recomendados", color = textoNegro)

            InfoCard(crema, textoNegro) {
                Text(
                    "- Calorías: 2000 kcal / día\n" +
                            "- Proteínas: 50 g\n" +
                            "- Carbohidratos: 275 g\n" +
                            "- Grasas: 70 g",
                    fontSize = 15.sp,
                    color = textoNegro
                )
            }

            // -------------------------------------------------------------
            // 🔶 Ejemplo de un plato
            // -------------------------------------------------------------
            SectionTitle(text = "Ejemplo de Plato", color = textoNegro)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    Image(
                        painter = painterResource(R.drawable.plato),
                        contentDescription = "Plato ejemplo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "Ají de Gallina",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = textoNegro
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MacroTag(label = "Calorías", value = "480 kcal", color = amarillo)
                        MacroTag(label = "Proteína", value = "28 g", color = amarillo)
                        MacroTag(label = "Carbs", value = "35 g", color = amarillo)
                        MacroTag(label = "Grasas", value = "20 g", color = amarillo)
                    }
                }
            }

            // -------------------------------------------------------------
            // 🔶 Tip saludable
            // -------------------------------------------------------------
            SectionTitle(text = "Tip saludable", color = textoNegro)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(amarillo.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Text(
                    "Incluye verduras en tus comidas, controla porciones y mantén una hidratación adecuada.",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = textoNegro
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// 🔶 COMPONENTES AUXILIARES
// ---------------------------------------------------------------------------

@Composable
fun InfoCard(fondo: Color, texto: Color, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun SectionTitle(text: String, color: Color) {
    Text(
        text = text,
        fontSize = 20.sp,
        fontWeight = FontWeight.ExtraBold,
        color = color
    )
}

// Nutriente con barra de progreso elegante
@Composable
fun NutrientBox(title: String, desc: String, progressColor: Color, percentage: Float) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(14.dp))
            .background(Color.White, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
        Spacer(Modifier.height(6.dp))
        Text(desc, fontSize = 14.sp, color = Color.DarkGray)
        Spacer(Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = percentage,
            color = progressColor,
            trackColor = Color(0xFFF0F0F0),
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(6.dp))
        )
    }
}

@Composable
fun MacroTag(label: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(75.dp)
            .background(color.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp)
    ) {
        Text(label, fontSize = 13.sp, color = Color.Black, fontWeight = FontWeight.Bold)
        Text(value, fontSize = 12.sp, color = Color.Black)
    }
}

@Preview(showBackground = true)
@Composable
fun NutritionInfoScreenPreview() {
    NutritionInfoScreen()
}
