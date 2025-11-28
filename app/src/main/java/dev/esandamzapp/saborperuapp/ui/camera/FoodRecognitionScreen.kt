package dev.esandamzapp.saborperuapp.ui.camera

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import dev.esandamzapp.saborperuapp.R
import dev.esandamzapp.saborperuapp.data.model.Usuario
import dev.esandamzapp.saborperuapp.utils.SessionManager
import dev.esandamzapp.saborperuapp.viewmodel.BarcodeViewModel
import dev.esandamzapp.saborperuapp.viewmodel.PredictionViewModel
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

// =====================================================
// 🔥 COMPRESIÓN (EVITA 413/403)
// =====================================================
fun compressImageFile(context: Context, file: File): File {
    val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return file
    val outFile = File(context.cacheDir, "compressed_${System.currentTimeMillis()}.jpg")
    outFile.outputStream().use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 75, out)
    }
    return outFile
}

// =====================================================
// 🔥 CREAR TEMP FILE DESDE URI
// =====================================================
fun createTempFileFromUri(context: Context, uri: Uri): File {
    val input = context.contentResolver.openInputStream(uri)
    val outFile = File(context.cacheDir, "gallery_${System.currentTimeMillis()}.jpg")
    val output = FileOutputStream(outFile)
    input?.copyTo(output)
    input?.close()
    output.close()
    return outFile
}

// =====================================================
// 🔥 TOMAR FOTO CameraX
// =====================================================
fun takePhoto(
    context: Context,
    imageCapture: ImageCapture,
    onFileReady: (File) -> Unit
) {
    val file = File(context.cacheDir, "photo_${System.currentTimeMillis()}.jpg")
    val options = ImageCapture.OutputFileOptions.Builder(file).build()

    imageCapture.takePicture(
        options,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onError(exc: ImageCaptureException) {}

            override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                onFileReady(file)
            }
        }
    )
}

// =====================================================
// 🔥 INICIAR CÁMARA (CameraX completo bueno)
// =====================================================
fun startCamera(
    previewView: PreviewView,
    lifecycleOwner: LifecycleOwner,
    context: Context,
    onCapture: (ImageCapture) -> Unit
) {
    val providerFuture = ProcessCameraProvider.getInstance(context)

    providerFuture.addListener({
        val provider = providerFuture.get()

        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }

        val capture = ImageCapture.Builder()
            .setTargetRotation(android.view.Surface.ROTATION_0)
            .build()

        val selector = CameraSelector.DEFAULT_BACK_CAMERA

        provider.unbindAll()

        try {
            provider.bindToLifecycle(
                lifecycleOwner,
                selector,
                preview,
                capture
            )
            onCapture(capture)
        } catch (_: Exception) {}

    }, ContextCompat.getMainExecutor(context))
}

// =====================================================
// 🔷 PANTALLA PRINCIPAL COMPLETA
// =====================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodRecognitionScreen() {

    var selectedOption by remember { mutableStateOf("search") }

    val crema = Color(0xFFFFF6DD)
    val amarilloSuave = Color(0xFFFFF1B5)
    val amarilloCam = Color(0xFFFFD98F)
    val amarilloScan = Color(0xFFFFEAB0)
    val doradoTexto = Color(0xFF1F1F1F)

    val predictionVM: PredictionViewModel = viewModel()
    val usuarioInfo by predictionVM.usuarioInfo.observeAsState()
    val barcodeVM: BarcodeViewModel = viewModel()

    val headerColor =
        when (selectedOption) {
            "camera" -> amarilloCam
            "scan" -> amarilloScan
            else -> amarilloSuave
        }

    Column(
        Modifier
            .fillMaxSize()
            .background(crema),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // =====================================================
        // 🔶 HEADER AMARILLO
        // =====================================================
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                .background(headerColor)
                .padding(vertical = 24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                Text(
                    when (selectedOption) {
                        "camera" -> "Modo Cámara"
                        "scan" -> "Modo Scan"
                        else -> "Reconocimiento"
                    },
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = doradoTexto
                )

                Text(
                    when (selectedOption) {
                        "camera" -> "Toma o selecciona una foto de tu plato 📸"
                        "scan" -> "Escanea o selecciona un código 🧠"
                        else -> "Busca, captura o escanea platillos 🍽️"
                    },
                    fontSize = 15.sp,
                    color = doradoTexto.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        // =====================================================
        // 🔶 BOTONES SUPERIORES
        // =====================================================
        Row(
            Modifier
                .padding(top = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(Color.White)
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            OptionButtonVector(Icons.Default.Search, "Search", selectedOption == "search", headerColor) {
                selectedOption = "search"
            }
            OptionButtonVector(Icons.Default.CameraAlt, "Camera", selectedOption == "camera", headerColor) {
                selectedOption = "camera"
            }
            OptionButtonVector(Icons.Default.CenterFocusWeak, "Scan", selectedOption == "scan", headerColor) {
                selectedOption = "scan"
            }
        }

        Spacer(Modifier.height(10.dp))

        // =====================================================
        // 🔶 CONTENIDO DINÁMICO
        // =====================================================
        Crossfade(selectedOption, Modifier.fillMaxSize()) {
            when (it) {
                "camera" -> CameraContentUI(predictionVM, usuarioInfo)
                "scan" -> ScanContentUI(barcodeVM)
                else -> SearchContentUI()
            }
        }
    }
}
// =====================================================
// 🔶 SEARCH CONTENT
// =====================================================
@Composable
fun SearchContentUI() {

    val crema = Color(0xFFFFF6DD)
    val amarilloMuySuave = Color(0xFFFFF8D1)
    val doradoTexto = Color(0xFF1F1F1F)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(amarilloMuySuave)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        OutlinedTextField(
            value = "",
            onValueChange = {},
            placeholder = { Text("Search for a food") },
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            enabled = false,
            colors = TextFieldDefaults.colors(
                disabledTextColor = Color.Gray,
                disabledIndicatorColor = Color(0xFFE0E0E0),
                disabledContainerColor = Color.White,
                disabledPlaceholderColor = Color(0xFF9E9E9E)
            )
        )

        Spacer(modifier = Modifier.height(50.dp))

        Image(
            painter = painterResource(id = R.drawable.search),
            contentDescription = "Search Placeholder",
            modifier = Modifier
                .size(180.dp)
                .clip(RoundedCornerShape(24.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Search or use Camera / Scan to identify dishes easily.",
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            color = doradoTexto,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

// =====================================================
// 🔶 CAMERA CONTENT (DISEÑO ANTERIOR + FIX 413 + FUNCIONANDO)
// =====================================================
@Composable
fun CameraContentUI(predictionVM: PredictionViewModel,
                    usuarioInfo: Usuario?) {

    val context = LocalContext.current
    val loginUserId = SessionManager.userId

    LaunchedEffect(Unit) {
        loginUserId?.let { predictionVM.getUsuarioInfo(it) }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val amarilloCam = Color(0xFFFFD98F)
    val doradoTexto = Color(0xFF1F1F1F)

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var capturedFile by remember { mutableStateOf<File?>(null) }
    var fileToSave by remember { mutableStateOf<File?>(null) }
    var analyzing by remember { mutableStateOf(false) }

    // CameraX
    val previewView = remember { PreviewView(context) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    // ============================================
    // 🔑 PERMISOS
    // ============================================
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            startCamera(previewView, lifecycleOwner, context) { cap ->
                imageCapture = cap
            }
        }
    }

    // ============================================
    // 📂 GALERÍA
    // ============================================
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            imageUri = it
            capturedFile = createTempFileFromUri(context, it)
        }
    }

    // ============================================
    // 🔁 RESULTADOS PREDICCIÓN
    // ============================================
    val result by predictionVM.predictionResult.observeAsState()
    val error by predictionVM.error.observeAsState()

    // ============================================
    // 🟨 UI PRINCIPAL
    // ============================================
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(amarilloCam)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ============================================================
        // 🔥 PREVIEW — Cámara o imagen seleccionada
        // ============================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black)
        ) {

            val showImage: Uri? = imageUri ?: capturedFile?.let { Uri.fromFile(it) }

            if (showImage != null) {
                // ---------- IMAGEN SELECCIONADA ----------
                Image(
                    painter = rememberAsyncImagePainter(showImage),
                    contentDescription = "Selected",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

            } else if (hasPermission) {
                // ---------- CÁMARA ----------
                AndroidView(
                    factory = {
                        previewView.apply {
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("La cámara necesita permiso", color = Color.White)
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // ============================================================
        // 🔥 BOTONES (Tomar foto / Galería)
        // ============================================================
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            // -------- FOTO --------
            Button(
                onClick = {
                    imageCapture?.let { cap ->
                        takePhoto(context, cap) { file ->
                            capturedFile = file
                            imageUri = Uri.fromFile(file)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC44C)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Camera, contentDescription = null, tint = Color.Black)
                Spacer(Modifier.width(6.dp))
                Text("Tomar Foto", color = Color.Black)
            }

            // -------- GALERÍA --------
            Button(
                onClick = { galleryLauncher.launch("image/*") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFE19E)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Image, contentDescription = null, tint = Color.Black)
                Spacer(Modifier.width(6.dp))
                Text("Galería", color = Color.Black)
            }
        }

        Spacer(Modifier.height(22.dp))

        // ============================================================
        // 🔥 BOTÓN ANALIZAR (rotación animada)
        // ============================================================
        capturedFile?.let { file ->

            val rotateAnim = rememberInfiniteTransition().animateFloat(
                0f, 360f,
                infiniteRepeatable(tween(900), RepeatMode.Restart)
            )

            Button(
                onClick = {
                    analyzing = true
                    val compressed = compressImageFile(context, file)
                    fileToSave = compressed
                    predictionVM.sendImageToApi(compressed)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEBB722)),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (analyzing) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer { rotationZ = rotateAnim.value }
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Analizando...", color = Color.Black)
                } else {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black)
                    Spacer(Modifier.width(6.dp))
                    Text("Analizar", color = Color.Black)
                }
            }
        }

        // ============================================================
        // 🔥 AUTO-GUARDAR RESULTADO
        // ============================================================
        LaunchedEffect(result) {
            if (result != null && fileToSave != null) {

                val usuarioIdCorrecto = usuarioInfo?.id ?: return@LaunchedEffect

                predictionVM.uploadAndSaveMeal(
                    file = fileToSave!!,
                    usuarioId = usuarioIdCorrecto,
                    mealName = result!!.plato,
                    method = "camera"
                )

                fileToSave = null
            }
            if (result != null) analyzing = false
        }


        Spacer(Modifier.height(22.dp))

        // ============================================================
        // 🔥 RESULTADO
        // ============================================================
        PredictionResultSection(predictionVM)

        error?.let {
            Text("⚠️ Error: $it", color = Color.Red)
        }
    }
}
// =====================================================
// 🔶 SCAN CONTENT (CameraX + Select Codebar) — DISEÑO ANTERIOR
// =====================================================
@Composable
fun ScanContentUI(barcodeVM: BarcodeViewModel) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val amarilloScan = Color(0xFFFFEAB0)

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var capturedFile by remember { mutableStateOf<File?>(null) }
    var scanning by remember { mutableStateOf(false) }

    // CameraX
    val previewView = remember { PreviewView(context) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    // Permisos
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            startCamera(previewView, lifecycleOwner, context) { cap ->
                imageCapture = cap
            }
        }
    }

    // Galería
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            imageUri = it
            capturedFile = createTempFileFromUri(context, it)
        }
    }

    // Results
    val product by barcodeVM.productInfo.collectAsState()
    val error by barcodeVM.error.collectAsState()

    // ============================================================
    // UI
    // ============================================================
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(amarilloScan)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ============================================================
        // PREVIEW RECTANGULAR
        // ============================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black)
        ) {

            val showImage: Uri? = imageUri ?: capturedFile?.let { Uri.fromFile(it) }

            if (showImage != null) {
                // Imagen seleccionada
                Image(
                    painter = rememberAsyncImagePainter(showImage),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

            } else if (hasPermission) {

                // Cámara
                AndroidView(
                    factory = {
                        previewView.apply {
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

            } else {
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text("Se requiere permiso de cámara", color = Color.White)
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // ============================================================
        // DOS BOTONES — TOMAR FOTO / GALERÍA
        // ============================================================
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // TOMAR FOTO
            Button(
                onClick = {
                    imageCapture?.let { cap ->
                        takePhoto(context, cap) { file ->
                            capturedFile = file
                            imageUri = Uri.fromFile(file)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(Color(0xFFFFC44C)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Camera, null, tint = Color.Black)
                Spacer(Modifier.width(6.dp))
                Text("Foto Código", color = Color.Black)
            }

            // GALERÍA
            Button(
                onClick = { galleryLauncher.launch("image/*") },
                colors = ButtonDefaults.buttonColors(Color(0xFFFFE19E)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.ImageSearch, null, tint = Color.Black)
                Spacer(Modifier.width(6.dp))
                Text("Galería", color = Color.Black)
            }
        }

        Spacer(Modifier.height(24.dp))

        // ============================================================
        // BOTÓN DE SCAN (ANIMADO)
        // ============================================================
        capturedFile?.let { file ->

            val rotateAnim = rememberInfiniteTransition().animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(900), RepeatMode.Restart)
            )

            Button(
                onClick = {
                    scanning = true

                    val reqBody = file.asRequestBody("image/*".toMediaTypeOrNull())
                    val part = MultipartBody.Part.createFormData("file", file.name, reqBody)
                    barcodeVM.scanImage(part)
                },
                colors = ButtonDefaults.buttonColors(Color(0xFFEBB722)),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (scanning) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer { rotationZ = rotateAnim.value }
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Escaneando...", color = Color.Black)
                } else {
                    Icon(Icons.Default.QrCodeScanner, null, tint = Color.Black)
                    Spacer(Modifier.width(6.dp))
                    Text("Scan", color = Color.Black)
                }
            }

            // Auto detener animación
            LaunchedEffect(product) {
                if (product != null) scanning = false
            }
        }

        Spacer(Modifier.height(24.dp))

        // ============================================================
        // RESULTADO DEL PRODUCTO
        // ============================================================
        product?.let { prod ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "📦 ${prod.product_name ?: "Producto desconocido"}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )

                    Text(
                        text = "Marca: ${prod.brand ?: "-"}",
                        fontSize = 15.sp,
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(10.dp))

                    prod.image?.let { img ->
                        Image(
                            painter = rememberAsyncImagePainter(img),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text("🔥 Calories: ${prod.nutritional?.calorias ?: "-"} kcal")
                    Text("🥩 Protein: ${prod.nutritional?.proteina ?: "-"} g")
                    Text("🍳 Fats: ${prod.nutritional?.grasas ?: "-"} g")
                    Text("🍞 Carbs: ${prod.nutritional?.carbohidratos ?: "-"} g")
                }
            }
        }

        error?.let {
            Text("⚠️ Error: $it", color = Color.Red)
        }
    }
}

// =====================================================
// 🔶 OPTION BUTTON ORIGINAL (NO CAMBIO NOMBRE)
// =====================================================
@Composable
fun OptionButtonVector(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) selectedColor else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 22.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) Color.Black else Color(0xFF6E6E6E),
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = label,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = if (selected) Color.Black else Color(0xFF6E6E6E),
            textAlign = TextAlign.Center
        )
    }
}

// =====================================================
// 🔶 RESULTADO DE PREDICCIÓN (NO CAMBIO NOMBRE)
// =====================================================
@Composable
private fun PredictionResultSection(viewModel: PredictionViewModel) {

    val result by viewModel.predictionResult.observeAsState()
    val error by viewModel.error.observeAsState()

    result?.let {

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text("🍽️ Plato: ${it.plato}", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text("Confianza: ${"%.2f".format(it.confianza)}%", color = Color.Gray)

                Spacer(modifier = Modifier.height(10.dp))

                Text("🔥 Calorías: ${it.informacion_nutricional.calorias} kcal")
                Text("🥩 Proteínas: ${it.informacion_nutricional.proteina} g")
                Text("🍳 Grasas: ${it.informacion_nutricional.grasas} g")
                Text("🍞 Carbs: ${it.informacion_nutricional.carbohidratos} g")

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = it.informacion_nutricional.descripcion,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    error?.let {
        Spacer(modifier = Modifier.height(8.dp))
        Text("⚠️ Error: $it", color = Color.Red)
    }
}
