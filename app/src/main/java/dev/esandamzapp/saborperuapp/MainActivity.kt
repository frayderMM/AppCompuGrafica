package dev.esandamzapp.saborperuapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import dev.esandamzapp.saborperuapp.navigation.AppNavigation
import dev.esandamzapp.saborperuapp.ui.theme.SaborPeruAPPTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            AppNavigation(navController)
        }


    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    AppNavigation(navController = navController)
}
