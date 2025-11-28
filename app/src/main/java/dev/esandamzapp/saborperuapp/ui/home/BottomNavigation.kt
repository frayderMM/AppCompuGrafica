package dev.esandamzapp.saborperuapp.ui.home

import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import dev.esandamzapp.saborperuapp.navigation.Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomNavigation(navController: NavController) {
    val items = listOf(
        Screen.Barcode,
        Screen.Search,
        Screen.Photo,
        Screen.MyFoods,
        Screen.Voice
    )
    NavigationBar {
        val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
        items.forEach { screen ->
            NavigationBarItem(
                icon = {
                    when (screen) {
                        Screen.Barcode -> Icon(Icons.Default.QrCodeScanner, contentDescription = "Barcode")
                        Screen.Search -> Icon(Icons.Default.Search, contentDescription = "Search")
                        Screen.Photo -> Icon(Icons.Default.Camera, contentDescription = "Photo")
                        Screen.MyFoods -> Icon(Icons.Default.Star, contentDescription = "My Foods")
                        Screen.Voice -> Icon(Icons.Default.Mic, contentDescription = "Voice")
                        else -> Icon(Icons.Default.Home, contentDescription = "Default")
                    }
                },
                label = { Text(screen.route.replaceFirstChar { it.uppercase() }) },
                selected = currentRoute == screen.route,
                onClick = { navController.navigate(screen.route) }
            )
        }
    }
}
