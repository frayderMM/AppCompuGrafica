package dev.esandamzapp.saborperuapp.ui.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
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
import dev.esandamzapp.saborperuapp.viewmodel.DashboardViewModel
import java.lang.Math.toRadians
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController? = null,
    usuarioVM: UsuarioViewModel = viewModel(),
    dashboardVM: DashboardViewModel = viewModel()
) {
    val userId = SessionManager.userId
    val usuario by usuarioVM.usuario.collectAsState()

    val average by dashboardVM.average.observeAsState()
    val mealCount by dashboardVM.mealCount.observeAsState(emptyList())
    val globalStats by dashboardVM.globalStats.observeAsState()
    val nutrientRatio by dashboardVM.nutrientRatio.observeAsState()
    val weeklyCalories by dashboardVM.weeklyCalories.observeAsState(emptyList())

    LaunchedEffect(userId) {
        userId?.let {
            usuarioVM.cargarUsuario(it)
            dashboardVM.loadDashboard(it)
        }
    }

    val today = LocalDate.now()
    val scroll = rememberScrollState()

    val cremaFondo = Color(0xFFFFF9E8)
    val amarilloDorado = Color(0xFFF2C94C)
    val textoNegro = Color(0xFF1A1A1A)

    Scaffold(
        containerColor = cremaFondo,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        today.toString(),
                        fontWeight = FontWeight.Bold,
                        color = textoNegro,
                        fontSize = 20.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = cremaFondo)
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(scroll)
        ) {

            // ==========================
            // 👤 Bienvenida + Avatar
            // ==========================
            Row(verticalAlignment = Alignment.CenterVertically) {
                val imagePainter = if (!usuario?.foto_perfil.isNullOrEmpty()) {
                    rememberAsyncImagePainter(usuario?.foto_perfil)
                } else {
                    rememberAsyncImagePainter(R.drawable.alexa)
                }

                Image(
                    painter = imagePainter,
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { navController?.navigate(Screen.Profile.route) }
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "¡Bienvenido!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = amarilloDorado
                    )
                    Text(
                        text = usuario?.nombre ?: "Usuario",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textoNegro
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // ==========================
            // 🧭 Accesos rápidos
            // ==========================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QuickActionCardDashboard(
                    icon = Icons.Default.History,
                    label = "Historial",
                    color = amarilloDorado,
                    onClick = { navController?.navigate(Screen.History.route) }
                )
                QuickActionCardDashboard(
                    icon = Icons.Default.Favorite,
                    label = "Favoritos",
                    color = amarilloDorado,
                    onClick = { navController?.navigate(Screen.Favorites.route) }
                )
                QuickActionCardDashboard(
                    icon = Icons.Default.Person,
                    label = "Perfil",
                    color = amarilloDorado,
                    onClick = { navController?.navigate(Screen.Profile.route) }
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // ==========================
            // 🔥 Tarjetas resumen
            // ==========================
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                StatCardDashboard(
                    emoji = "🔥",
                    title = "Promedio calórico",
                    value = "${average?.avg_calories?.toInt() ?: 0} kcal",
                    modifier = Modifier.weight(1f)
                )
                StatCardDashboard(
                    emoji = "🥗",
                    title = "Total comidas",
                    value = "${globalStats?.total_meals ?: 0}",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ==========================
            // 🥧 Pie Chart
            // ==========================
            Text(
                "Proporción de macronutrientes",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = textoNegro
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (nutrientRatio != null) {
                PieChartDashboard(
                    proteins = nutrientRatio!!.proteins_pct.toFloat(),
                    fats = nutrientRatio!!.fats_pct.toFloat(),
                    carbs = nutrientRatio!!.carbs_pct.toFloat()
                )
            } else {
                Text("Sin datos nutricionales suficientes 🍴", color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ==========================
            // 📈 Tendencia calórica semanal
            // ==========================
            val weekNumber = today.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear())
            val monthName = today.month.getDisplayName(TextStyle.FULL, Locale("es"))

            Text(
                text = "Semana $weekNumber — $monthName",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = amarilloDorado
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Tendencia calórica semanal",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = textoNegro
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (weeklyCalories.isNotEmpty()) {
                WeeklyCaloriesChartDashboard(
                    data = weeklyCalories.map { it.day.takeLast(2) to it.avg_calories },
                    lineColor = amarilloDorado
                )
            } else {
                Text("Sin datos calóricos suficientes 🔥", color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ==========================
            // 🍽️ Platos escaneados
            // ==========================
            Text(
                "Platos escaneados en la semana",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = textoNegro
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (mealCount.isNotEmpty()) {
                BarChartDashboard(
                    data = mealCount.map { it.count },
                    labels = mealCount.map { it.day.takeLast(2) },
                    barColorBase = amarilloDorado
                )
            } else {
                Text("Sin datos suficientes 📉", color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

//
// ==============================================================
// 🔸 Tarjeta de estadísticas
// ==============================================================
@Composable
fun StatCardDashboard(
    emoji: String,
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = modifier
            .height(110.dp)
            .shadow(6.dp, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(emoji, fontSize = 24.sp)
            Text(title, fontSize = 14.sp, color = Color.Gray)
            Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF1A1A1A))
        }
    }
}

//
// ==============================================================
// 🔸 Pie Chart con PORCENTAJES (NUEVO)
// ==============================================================
@Composable
fun PieChartDashboard(proteins: Float, fats: Float, carbs: Float) {
    val total = proteins + fats + carbs
    if (total <= 0f) {
        Text("Sin datos para mostrar 🍴", color = Color.Gray)
        return
    }

    val colors = listOf(
        Color(0xFFF2C94C), // Amarillo
        Color(0xFFFFA726), // Naranja claro
        Color(0xFF6FCF97)  // Verde suave
    )

    val labels = listOf("Proteínas", "Grasas", "Carbs")
    val values = listOf(proteins, fats, carbs)
    val percentages = values.map { (it / total) * 100 }

    Canvas(
        modifier = Modifier
            .size(260.dp)
            .padding(8.dp)
    ) {
        val sweeps = values.map { (it / total) * 360f }

        var startAngle = 0f
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2, size.height / 2)

        // Fondo
        drawCircle(
            color = Color.White,
            radius = radius + 12.dp.toPx()
        )

        // Arcos
        for (i in sweeps.indices) {
            drawArc(
                color = colors[i],
                startAngle = startAngle,
                sweepAngle = sweeps[i],
                useCenter = true
            )

            // Línea divisoria
            drawArc(
                color = Color.White,
                startAngle = startAngle,
                sweepAngle = 2f,
                useCenter = false,
                style = Stroke(width = 6f)
            )

            // POSICIÓN DEL TEXTO
            val middleAngle = startAngle + sweeps[i] / 2
            val angleRad = toRadians(middleAngle.toDouble())
            val textX = (center.x + radius * 0.55f * cos(angleRad)).toFloat()
            val textY = (center.y + radius * 0.55f * sin(angleRad)).toFloat()

            // TEXTO DEL PORCENTAJE
            drawContext.canvas.nativeCanvas.apply {
                val paint = android.graphics.Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = 38f
                    isFakeBoldText = true
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                drawText("${percentages[i].toInt()}%", textX, textY, paint)
            }

            startAngle += sweeps[i]
        }
    }
}

//
// ==============================================================
// 🔸 Tendencia semanal (línea redondeada + puntos)
// ==============================================================
@Composable
fun WeeklyCaloriesChartDashboard(
    data: List<Pair<String, Float>>,
    lineColor: Color
) {
    if (data.isEmpty()) {
        Text("Sin datos suficientes 📉", color = Color.Gray)
        return
    }

    val maxCal = data.maxOf { it.second }
    val animated = animateFloatAsState(1f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        val stepX = size.width / (data.size - 1)
        val path = Path()
        val points = mutableListOf<Offset>()

        for (i in data.indices) {
            val x = i * stepX
            val y = size.height - (data[i].second / maxCal) * size.height * 0.85f
            points.add(Offset(x, y))
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 8f, cap = StrokeCap.Round),
            alpha = animated.value
        )

        points.forEach {
            drawCircle(color = lineColor, radius = 10.dp.toPx(), center = it)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        data.forEach { (day, _) ->
            Text(day, fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
        }
    }
}

//
// ==============================================================
// 🔸 Barras (Platos escaneados)
// ==============================================================
@Composable
fun BarChartDashboard(
    data: List<Int>,
    labels: List<String>,
    barColorBase: Color
) {
    if (data.isEmpty()) {
        Text("Sin datos 📉", color = Color.Gray)
        return
    }

    val maxValue = (data.maxOrNull() ?: 1).toFloat()
    val barWidth = 40.dp

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        val spacing = size.width / (data.size * 2)

        data.forEachIndexed { i, value ->
            val barHeight = (value / maxValue) * (size.height * 0.75f)
            val x = spacing * (2 * i + 1)
            val y = size.height - barHeight

            drawRoundRect(
                color = barColorBase,
                topLeft = Offset(x, y),
                size = Size(barWidth.toPx(), barHeight),
                cornerRadius = CornerRadius(20f, 20f)
            )

            drawContext.canvas.nativeCanvas.apply {
                val paint = android.graphics.Paint().apply {
                    color = android.graphics.Color.BLACK
                    textSize = 36f
                    isFakeBoldText = true
                }
                drawText(value.toString(), x + barWidth.toPx() / 2, y - 10f, paint)
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        labels.forEach {
            Text(it, color = Color.Gray, fontSize = 14.sp)
        }
    }
}

//
// ==============================================================
// 🔸 Quick Action Cards
// ==============================================================
@Composable
fun QuickActionCardDashboard(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .width(110.dp)
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                color = Color.Black,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
