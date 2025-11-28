package dev.esandamzapp.saborperuapp.ui.voice

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun VoiceScreen(navController: NavController) {
    var isListening by remember { mutableStateOf(false) }
    var recognizedText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎙️ Log your meal using voice", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(20.dp))

        IconButton(
            onClick = { isListening = !isListening },
            modifier = Modifier.size(100.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Record",
                tint = if (isListening) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(80.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
        Text(if (isListening) "Listening..." else "Tap to start")

        Spacer(Modifier.height(24.dp))
        if (recognizedText.isNotEmpty()) {
            Text("You said: \"$recognizedText\"")
        }
    }
}
