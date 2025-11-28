package dev.esandamzapp.saborperuapp.ui.camera

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import dev.esandamzapp.saborperuapp.R
import dev.esandamzapp.saborperuapp.viewmodel.PredictionViewModel
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

@Composable
fun CameraScreen2(navController: NavController) {
    val context = LocalContext.current
    val viewModel: PredictionViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🔹 TÍTULO SUPERIOR
        Text(
            text = "Comida",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 🔁 Imagen circular dinámica
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(Color(0xFFF1F1F1)),
            contentAlignment = Alignment.Center
        ) {
            if (imageUri == null) {
                Image(
                    painter = painterResource(R.drawable.food_icon), // Agrega este recurso en drawable
                    contentDescription = "Food Icon",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(100.dp)
                )
            } else {
                Image(
                    painter = rememberAsyncImagePainter(imageUri),
                    contentDescription = "Selected Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 🔹 BOTÓN DE SELECCIÓN DE IMAGEN
        Button(
            onClick = { pickImageLauncher.launch("image/*") },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A3DCE)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(0.75f)
        ) {
            Icon(Icons.Default.CloudUpload, contentDescription = "Upload", tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Seleccionar imagen", color = Color.White)
        }

        Spacer(modifier = Modifier.height(20.dp))

        imageUri?.let { uri ->
            // 🔁 Procesar la imagen para enviar a API
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val tempFile = File(context.cacheDir, "temp_image.jpg")
            val outputStream = FileOutputStream(tempFile)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()

            // 🔹 BOTÓN CALCULAR
            Button(
                onClick = { viewModel.sendImageToApi(tempFile) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth(0.6f)
            ) {
                Icon(
                    imageVector = Icons.Default.RestaurantMenu,
                    contentDescription = "Calcular",
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Calcular", color = Color.White)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // 🔹 RESULTADO DE PREDICCIÓN
        val result by viewModel.predictionResult.observeAsState()
        result?.let { prediction ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8F8))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "🍽️ Plato: ${prediction.plato}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        "📊 Confianza: ${"%.2f".format(prediction.confianza)}%",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("🔥 Calorías: ${prediction.informacion_nutricional.calorias} kcal")
                    Text("🥩 Proteínas: ${prediction.informacion_nutricional.proteina} g")
                    Text("🍳 Grasas: ${prediction.informacion_nutricional.grasas} g")
                    Text("🍞 Carbohidratos: ${prediction.informacion_nutricional.carbohidratos} g")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "📖 ${prediction.informacion_nutricional.descripcion}",
                        fontSize = 14.sp
                    )
                }
            }
        }

        // 🔹 ERRORES
        val error by viewModel.error.observeAsState()
        error?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text("⚠️ Error: $it", color = Color.Red)
        }
    }
}
