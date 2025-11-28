package dev.esandamzapp.saborperuapp.ui.options

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import dev.esandamzapp.saborperuapp.R
import dev.esandamzapp.saborperuapp.data.model.HistoryItem
import dev.esandamzapp.saborperuapp.utils.SessionManager
import dev.esandamzapp.saborperuapp.viewmodel.HistoryViewModel
import dev.esandamzapp.saborperuapp.viewmodel.PredictionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    navController: NavController? = null,
    predictionVM: PredictionViewModel = viewModel(),
    historyVM: HistoryViewModel = viewModel()
) {
    // 1️⃣ ID que devolvió el LOGIN (es user_id)
    val loginUserId = SessionManager.userId

    // 2️⃣ Observar la info del usuario REAL (usuario.id)
    val usuarioInfo by predictionVM.usuarioInfo.observeAsState()

    // 3️⃣ Si tengo user_id del login → solicitar usuario real
    LaunchedEffect(loginUserId) {
        loginUserId?.let { predictionVM.getUsuarioInfo(it) }
    }

    // 4️⃣ Cuando ya se obtuvo usuario.id → cargar historial REAL
    LaunchedEffect(usuarioInfo) {
        usuarioInfo?.id?.let { realUserId ->
            historyVM.loadHistory(realUserId)
        }
    }

    // 5️⃣ Observar lista del historial
    val historyList by historyVM.history.collectAsState()

    // 🎨 Colores SaborPerú Style
    val cremaFondo = Color(0xFFFFF9E8)
    val amarilloDorado = Color(0xFFF2C94C)
    val textoNegro = Color(0xFF1A1A1A)

    Scaffold(
        containerColor = cremaFondo,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Historial de Reconocimientos",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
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

        if (historyList.isEmpty()) {
            // ❗ Mensaje cuando no hay historial
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No hay reconocimientos aún",
                    color = Color.Gray,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(historyList) { item ->
                    HistoryCard(item)
                }
            }
        }
    }
}

@Composable
fun HistoryCard(item: HistoryItem) {

    val amarilloDorado = Color(0xFFF2C94C)
    val textoNegro = Color(0xFF1A1A1A)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            AsyncImage(
                model = item.image_url ?: R.drawable.plato,
                contentDescription = item.meal_name,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.meal_name,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = textoNegro
                )

                Spacer(modifier = Modifier.height(4.dp))

                InfoRow(label = "Método:", value = item.method)
                InfoRow(label = "Confianza:", value = "${"%.2f".format(item.confidence ?: 0.0)}")
                InfoRow(label = "Calorías:", value = "${"%.0f".format(item.calories ?: 0.0)} kcal")

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    "Fecha: ${item.created_at}",
                    fontSize = 13.sp,
                    color = amarilloDorado,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color(0xFF303030)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            color = Color.DarkGray
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryScreenPreview() {
    val mockItem = HistoryItem(
        id = 1,
        meal_name = "Tallarín Verde",
        method = "predict_url",
        confidence = 0.94,
        calories = 630.0,
        proteins = 12.0,
        fats = 22.0,
        carbs = 80.0,
        image_url = null,
        created_at = "2025-11-08"
    )
    Column(Modifier.padding(16.dp)) {
        HistoryCard(mockItem)
    }
}
