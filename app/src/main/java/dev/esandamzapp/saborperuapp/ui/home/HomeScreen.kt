package dev.esandamzapp.saborperuapp.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import dev.esandamzapp.saborperuapp.R
import dev.esandamzapp.saborperuapp.navigation.Screen
import dev.esandamzapp.saborperuapp.ui.viewmodel.UsuarioViewModel
import dev.esandamzapp.saborperuapp.utils.SessionManager
import dev.esandamzapp.saborperuapp.viewmodel.HistoryViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: UsuarioViewModel = viewModel()
) {
    val userId = SessionManager.userId
    val usuario by viewModel.usuario.collectAsState()
    val historyVM: HistoryViewModel = viewModel()
    val latestMeal by historyVM.latestMeal.collectAsState()

    LaunchedEffect(userId) {
        userId?.let {
            viewModel.cargarUsuario(it)
            historyVM.loadLatestMeal(it)
        }
    }

    val today = LocalDate.now().toString()
    val scrollState = rememberScrollState()

    val cremaFondo = Color(0xFFFFF9E8)
    val amarilloDorado = Color(0xFFF2C94C)
    val textoNegro = Color(0xFF1A1A1A)

    Scaffold(
        containerColor = cremaFondo,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "SaborPerú",
                        fontWeight = FontWeight.Bold,
                        color = textoNegro,
                        fontSize = 22.sp
                    )
                },
                navigationIcon = {
                    val imagePainter = if (!usuario?.foto_perfil.isNullOrEmpty()) {
                        rememberAsyncImagePainter(usuario?.foto_perfil)
                    } else {
                        rememberAsyncImagePainter(R.drawable.alexa)
                    }

                    Image(
                        painter = imagePainter,
                        contentDescription = "Perfil",
                        modifier = Modifier
                            .padding(8.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { navController.navigate(Screen.Profile.route) }
                    )
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { navController.navigate(Screen.Notifications.route) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notificaciones",
                            tint = amarilloDorado,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = cremaFondo
                ),
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Tu última comida",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = textoNegro,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            if (latestMeal != null) {
                NutritionalCard(
                    dishName = latestMeal?.meal_name ?: "Desconocido",
                    calories = (latestMeal?.calories ?: 0.0).toInt(),
                    protein = (latestMeal?.proteins ?: 0.0).toInt(),
                    fats = (latestMeal?.fats ?: 0.0).toInt(),
                    carbs = (latestMeal?.carbs ?: 0.0).toInt(),
                    description = "Confianza del ${"%.2f".format(latestMeal?.confidence ?: 0.0)}%",
                    imageUrl = latestMeal?.image_url
                )
            } else {
                Text(
                    "Aún no has registrado ninguna comida 🍽️",
                    color = Color.Gray,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "Hoy: $today",
                fontSize = 16.sp,
                color = textoNegro,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Plan semanal de comidas 🍽️",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = textoNegro,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            val weekMeals = listOf(
                DayMeals("Lunes", listOf(
                    SuggestedMeal("Desayuno", "Pan con palta", R.drawable.desayuno1),
                    SuggestedMeal("Almuerzo", "Lomo saltado", R.drawable.almuerzo1),
                    SuggestedMeal("Cena", "Sopa criolla", R.drawable.cena1)
                )),
                DayMeals("Martes", listOf(
                    SuggestedMeal("Desayuno", "Avena con frutas", R.drawable.desayuno2),
                    SuggestedMeal("Almuerzo", "Ají de gallina", R.drawable.almuerzo2),
                    SuggestedMeal("Cena", "Ensalada de atún", R.drawable.cena2)
                )),
                DayMeals("Miércoles", listOf(
                    SuggestedMeal("Desayuno", "Pan con huevo", R.drawable.desayuno1),
                    SuggestedMeal("Almuerzo", "Tallarines verdes", R.drawable.almuerzo1),
                    SuggestedMeal("Cena", "Sándwich de pollo", R.drawable.cena1)
                )),
                DayMeals("Jueves", listOf(
                    SuggestedMeal("Desayuno", "Yogurt con granola", R.drawable.desayuno2),
                    SuggestedMeal("Almuerzo", "Arroz chaufa", R.drawable.almuerzo2),
                    SuggestedMeal("Cena", "Crema de verduras", R.drawable.cena2)
                )),
                DayMeals("Viernes", listOf(
                    SuggestedMeal("Desayuno", "Pan con queso", R.drawable.desayuno1),
                    SuggestedMeal("Almuerzo", "Seco con frejoles", R.drawable.almuerzo1),
                    SuggestedMeal("Cena", "Tostadas con palta", R.drawable.cena1)
                )),
                DayMeals("Sábado", listOf(
                    SuggestedMeal("Desayuno", "Batido de plátano", R.drawable.desayuno2),
                    SuggestedMeal("Almuerzo", "Ceviche", R.drawable.almuerzo2),
                    SuggestedMeal("Cena", "Sopa de quinua", R.drawable.cena2)
                )),
                DayMeals("Domingo", listOf(
                    SuggestedMeal("Desayuno", "Tamales", R.drawable.desayuno1),
                    SuggestedMeal("Almuerzo", "Pollo a la brasa", R.drawable.almuerzo1),
                    SuggestedMeal("Cena", "Té con pan dulce", R.drawable.cena1)
                ))
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(weekMeals) { day ->
                    DayMealColumn(day)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun NutritionalCard(
    dishName: String,
    calories: Int,
    protein: Int,
    fats: Int,
    carbs: Int,
    description: String,
    imageUrl: String?
) {
    val amarilloDorado = Color(0xFFF2C94C)
    val textoNegro = Color(0xFF1A1A1A)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = rememberAsyncImagePainter(imageUrl ?: R.drawable.plato),
                    contentDescription = dishName,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(dishName, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = textoNegro)
                    Text("$calories kcal", color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                NutrientInfo(label = "Proteína", value = "$protein g")
                NutrientInfo(label = "Grasas", value = "$fats g")
                NutrientInfo(label = "Carbs", value = "$carbs g")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                description,
                fontSize = 14.sp,
                color = amarilloDorado,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Justify
            )
        }
    }
}

@Composable
fun NutrientInfo(label: String, value: String) {
    val textoNegro = Color(0xFF1A1A1A)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textoNegro)
        Text(label, fontSize = 12.sp, color = Color.Gray)
    }
}

data class SuggestedMeal(
    val type: String,
    val name: String,
    val imageRes: Int
)

data class DayMeals(
    val day: String,
    val meals: List<SuggestedMeal>
)

@Composable
fun DayMealColumn(dayMeals: DayMeals) {
    val textoNegro = Color(0xFF1A1A1A)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(160.dp)
    ) {
        Text(
            text = dayMeals.day,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = textoNegro,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        dayMeals.meals.forEach { meal ->
            SuggestedMealMiniCard(meal)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun SuggestedMealMiniCard(meal: SuggestedMeal) {
    val amarilloDorado = Color(0xFFF2C94C)

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable { }
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Image(
                painter = rememberAsyncImagePainter(meal.imageRes),
                contentDescription = meal.name,
                modifier = Modifier
                    .height(70.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
            )

            Text(
                text = meal.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Text(
                text = meal.type,
                color = amarilloDorado,
                fontSize = 12.sp
            )
        }
    }
}
