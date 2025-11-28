package dev.esandamzapp.saborperuapp.ui.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import dev.esandamzapp.saborperuapp.R
import androidx.compose.material3.TextFieldDefaults
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.esandamzapp.saborperuapp.ui.viewmodel.UsuarioViewModel
import dev.esandamzapp.saborperuapp.utils.SessionManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: UsuarioViewModel = viewModel()
) {

    val userId = SessionManager.userId
    if (userId == null) {
        Text("Usuario no disponible")
        return
    }

    // Colores base SaborPerú
    val cremaFondo = Color(0xFFFFF9E8)
    val amarilloDorado = Color(0xFFF2C94C)
    val textoNegro = Color(0xFF1A1A1A)

    val usuario by viewModel.usuario.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    // ===========================
    // Cargar usuario real
    // ===========================
    LaunchedEffect(userId) {
        viewModel.cargarUsuario(userId)
    }

    LaunchedEffect(usuario) {
        usuario?.let {
            name = "${it.nombre} ${it.apellido}"
            email = it.email
            phone = it.telefono ?: ""
        }
    }

    Scaffold(
        containerColor = cremaFondo,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Editar Perfil",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = textoNegro
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = amarilloDorado
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        usuario?.let { user ->
                            val parts = name.split(" ", limit = 2)
                            val nombre = parts.getOrNull(0) ?: ""
                            val apellido = parts.getOrNull(1) ?: ""

                            scope.launch {
                                try {
                                    isLoading = true

                                    val newPhotoUrl = if (imageUri != null) {
                                        viewModel.uploadImageToS3(context, imageUri!!)
                                    } else user.foto_perfil

                                    val updatedUser = user.copy(
                                        nombre = nombre,
                                        apellido = apellido,
                                        email = email,
                                        telefono = phone,
                                        foto_perfil = newPhotoUrl
                                    )

                                    viewModel.actualizarUsuario(updatedUser)
                                    navController.popBackStack()

                                } finally {
                                    isLoading = false
                                }
                            }
                        }
                    }) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Save",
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

        Box(modifier = Modifier.fillMaxSize()) {

            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(20.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // ===========================
                // FOTO DE PERFIL
                // ===========================
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .shadow(8.dp, CircleShape)
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(imageUri ?: usuario?.foto_perfil ?: R.drawable.alexa),
                        contentDescription = "Profile Image",
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape)
                            .border(4.dp, amarilloDorado, CircleShape),
                        contentScale = ContentScale.Crop
                    )

                    // ☑ Botón cambiar foto (estilo amarillo, elegante)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(amarilloDorado)
                            .clickable { launcher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = "Cambiar foto",
                            tint = textoNegro,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // ===========================
                // CAMPOS DE TEXTO PREMIUM
                // ===========================
                ProfileInputField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Nombre completo",
                    icon = Icons.Default.Person
                )

                Spacer(modifier = Modifier.height(16.dp))

                ProfileInputField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email",
                    icon = Icons.Default.Email
                )

                Spacer(modifier = Modifier.height(16.dp))

                ProfileInputField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Teléfono",
                    icon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Un texto decorativo para llenar espacio
                Text(
                    "Mantén tu información siempre actualizada ✨",
                    color = amarilloDorado,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            // ===========================
            // LOADER
            // ===========================
            if (isLoading) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color(0x88000000)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = amarilloDorado)
                }
            }
        }
    }
}

// =====================================================
// 🔸 INPUT AMARILLO PREMIUM
// =====================================================
@Composable
fun ProfileInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val cremaInput = Color(0xFFFFF4D6)
    val textoNegro = Color(0xFF1A1A1A)
    val amarilloDorado = Color(0xFFF2C94C)

    Column(modifier = Modifier.fillMaxWidth()) {

        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            color = textoNegro,
            fontSize = 14.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )

        TextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            leadingIcon = {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = amarilloDorado
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(RoundedCornerShape(14.dp)),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = cremaInput,
                unfocusedContainerColor = cremaInput,
                disabledContainerColor = cremaInput,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = textoNegro,
                focusedTextColor = textoNegro,
                unfocusedTextColor = textoNegro
            )
        )
    }
}
