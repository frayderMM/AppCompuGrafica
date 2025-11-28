package dev.esandamzapp.saborperuapp.ui.barcode

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Upload
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import dev.esandamzapp.saborperuapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodeScreen(navController: NavController) {
    var scannedCode by remember { mutableStateOf<String?>(null) }
    var productInfo by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Escanear Producto") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF3A3DCE),
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Imagen o ícono central
            Image(
                painter = painterResource(id = R.drawable.barcode_icon),
                contentDescription = "Barcode Icon",
                modifier = Modifier
                    .size(180.dp)
                    .padding(8.dp),
                contentScale = ContentScale.Fit
            )

            Text(
                text = "Apunta tu cámara al código de barras o carga una imagen.",
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            // Botones principales
            Button(
                onClick = { /* abrir cámara */ },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A3DCE)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = "Escanear", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Escanear Código", color = Color.White)
            }

            Button(
                onClick = { /* subir imagen */ },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A3DCE)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Upload, contentDescription = "Subir", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Subir Imagen", color = Color.White)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Resultado mock (placeholder)
            if (scannedCode != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Código detectado:", fontWeight = FontWeight.Bold)
                        Text(scannedCode!!, color = Color(0xFF3A3DCE))

                        if (productInfo != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Producto:", fontWeight = FontWeight.Bold)
                            Text(productInfo!!)
                        } else {
                            Text("Buscando información del producto...", color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}
