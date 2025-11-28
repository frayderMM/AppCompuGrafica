package dev.esandamzapp.saborperuapp.ui.options

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import dev.esandamzapp.saborperuapp.R
import dev.esandamzapp.saborperuapp.data.model.FavoriteDish

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(navController: NavController? = null) {

    val cremaFondo = Color(0xFFFFF9E8)
    val amarilloDorado = Color(0xFFF2C94C)
    val textoNegro = Color(0xFF1A1A1A)

    Scaffold(
        containerColor = cremaFondo,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Platos Favoritos",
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
    ) { paddingValues ->

        // mock mejorado, más variedad
        val mockFavorites = listOf(
            FavoriteDish("Lomo Saltado", R.drawable.plato, 550, 30, 45),
            FavoriteDish("Ceviche", R.drawable.plato, 250, 22, 10),
            FavoriteDish("Ají de Gallina", R.drawable.plato, 480, 28, 35),
            FavoriteDish("Pollo a la Brasa", R.drawable.plato, 650, 40, 50),
            FavoriteDish("Tallarines Verdes", R.drawable.plato, 530, 18, 60)
        )

        LazyColumn(
            contentPadding = paddingValues,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            items(mockFavorites) { dish ->
                FavoriteDishCard(dish = dish)
            }
        }
    }
}

@Composable
fun FavoriteDishCard(
    dish: FavoriteDish,
    onClick: () -> Unit = {},
    onRemove: (() -> Unit)? = {}
) {
    val cremaFondo = Color(0xFFFFF9E8)
    val amarilloDorado = Color(0xFFF2C94C)
    val textoNegro = Color(0xFF1A1A1A)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(18.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {

            // Imagen del plato
            Image(
                painter = painterResource(id = dish.imageRes),
                contentDescription = dish.name,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {

                Text(
                    dish.name,
                    fontWeight = FontWeight.ExtraBold,
                    color = textoNegro,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text("Calorías: ${dish.calories} kcal",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
                Text("Proteínas: ${dish.proteins}g",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
                Text("Carbohidratos: ${dish.carbs}g",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }

            // Botón eliminar dorado
            if (onRemove != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(amarilloDorado)
                        .clickable { onRemove() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = textoNegro,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
