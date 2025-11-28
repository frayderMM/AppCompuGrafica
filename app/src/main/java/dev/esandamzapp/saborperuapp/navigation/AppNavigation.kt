package dev.esandamzapp.saborperuapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import dev.esandamzapp.saborperuapp.ui.auth.LoginScreen
import dev.esandamzapp.saborperuapp.ui.auth.RegisterScreen
import dev.esandamzapp.saborperuapp.ui.auth.RegisterScreen0
import dev.esandamzapp.saborperuapp.ui.camera.CameraScreen2
import dev.esandamzapp.saborperuapp.ui.camera.ScanScreen2
import dev.esandamzapp.saborperuapp.ui.camera.FoodRecognitionScreen
import dev.esandamzapp.saborperuapp.ui.dashboard.DashboardScreen
import dev.esandamzapp.saborperuapp.ui.home.HomeScreen
import dev.esandamzapp.saborperuapp.ui.main.MainScreen
import dev.esandamzapp.saborperuapp.ui.notifications.NotificationsScreen
import dev.esandamzapp.saborperuapp.ui.options.*
import dev.esandamzapp.saborperuapp.ui.profile.EditProfileScreen
import dev.esandamzapp.saborperuapp.ui.profile.ProfileScreen

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        // 🔐 Autenticación
        composable(Screen.Login.route) { LoginScreen(navController) }
        composable(Screen.Register0.route) { RegisterScreen0(navController) }
        composable("register_profile/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")?.toInt() ?: 0
            RegisterScreen(navController, userId)
        }

        // 🏠 Pantalla principal (con BottomBar)
        composable(Screen.Home.route) {
            MainScreen(navController) {
                HomeScreen(navController)
            }
        }

        composable(Screen.Profile.route) {
            MainScreen(navController) {
                ProfileScreen(navController = navController)
            }
        }

        // 📸 Cámara
        composable(Screen.Camera.route) {
            MainScreen(navController) {
                CameraScreen2(navController)
            }
        }

        // 🔍 Nueva pantalla de reconocimiento general (menú principal)
        composable(Screen.FoodRecognition.route) {
            MainScreen(navController) {
                FoodRecognitionScreen()
            }
        }

        // 🧭 Nueva pantalla de escaneo
        composable(Screen.Scan.route) {
            MainScreen(navController) {
                ScanScreen2(navController)
            }
        }

        // 🔔 Notificaciones
        composable(Screen.Notifications.route) {
            NotificationsScreen(navController)
        }

        // ⚙️ Opciones
        composable(Screen.Favorites.route) { FavoritesScreen(navController) }
        composable(Screen.History.route) { HistoryScreen(navController) }
        composable(Screen.NutritionInfo.route) { NutritionInfoScreen(navController) }
        composable(Screen.Language.route) { LanguageScreen(navController) }
        composable(Screen.Settings.route) { SettingsScreen(navController) }
        //InfoScreen
        composable(Screen.InfoScreen.route) { InfoScreen(navController) }
        //HelpScreen
        composable(Screen.HelpScreen.route) { HelpScreen(navController) }
        // ✏️ Edición de perfil
        composable("editar-perfil/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")?.toIntOrNull() ?: 0
            EditProfileScreen(navController = navController)
        }

        // 📊 Dashboard
        composable(Screen.Dashboard.route) {
            MainScreen(navController) {
                DashboardScreen(navController)
            }
        }
    }
}
