package dev.esandamzapp.saborperuapp.navigation

sealed class Screen(val route: String, val title: String) {

    // 🔐 Autenticación
    object Login : Screen("login", "Iniciar Sesión")
    object Register0 : Screen("register0", "Registro Paso 1")
    object Register : Screen("register", "Registrarse")

    // 🏠 Inicio
    object Home : Screen("home", "Inicio")
    object Home2 : Screen("home2", "Dashboard")

    // 📸 Cámara y reconocimiento
    object Camera : Screen("camera", "Cámara")
    object Scan : Screen("scan", "Escanear")
    object FoodRecognition : Screen("food-recognition", "Reconocimiento de Comida")

    // 👤 Perfil y ajustes
    object Profile : Screen("perfil", "Perfil")
    object EditProfile : Screen("edit_profile", "Editar Perfil")
    object Settings : Screen("settings", "Ajustes")
    object Language : Screen("language", "Idioma")

    // ⭐ Opciones del usuario
    object Favorites : Screen("favorites", "Favoritos")
    object History : Screen("history", "Historial")
    object NutritionInfo : Screen("nutrition_info", "Info Nutricional")

    //InfoScreen
    object InfoScreen : Screen("info_screen", "Información")
    // help screen
    object HelpScreen : Screen("help_screen", "Ayuda")
    // 📱 Tabs extra (si se usan)
    object Barcode : Screen("barcode", "Escanear Código")
    object Search : Screen("search", "Buscar")
    object Photo : Screen("photo", "Foto")
    object MyFoods : Screen("myfoods", "Mis Platos")
    object Voice : Screen("voice", "Voz")

    // 🔔 Notificaciones
    object Notifications : Screen("notifications", "Notificaciones")

    // 📊 Dashboard
    object Dashboard : Screen("dashboard", "Dashboard")
}
