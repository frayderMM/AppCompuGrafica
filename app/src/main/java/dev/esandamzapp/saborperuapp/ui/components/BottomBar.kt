package dev.esandamzapp.saborperuapp.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import dev.esandamzapp.saborperuapp.navigation.Screen

data class BottomNavItem(val label: String, val icon: ImageVector, val screen: Screen)

@Composable
fun BottomBar(navController: NavController) {
    val items = listOf(
        BottomNavItem("Home", Icons.Default.Home, Screen.Home),
        BottomNavItem("Dashboard", Icons.Default.BarChart, Screen.Dashboard),
        BottomNavItem("Vision", Icons.Default.Add, Screen.FoodRecognition),
        BottomNavItem("Profile", Icons.Default.Person, Screen.Profile)
    )

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.screen.route,
                onClick = {
                    // Navega siempre a la ruta definida en el item (ej: "perfil")
                    if (currentRoute != item.screen.route) {
                        navController.navigate(item.screen.route) {
                            // Esta lógica es buena para la BottomBar
                            navController.graph.startDestinationRoute?.let { route ->
                                popUpTo(route) {
                                    saveState = true
                                }
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}
