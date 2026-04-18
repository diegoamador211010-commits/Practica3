package com.example.clasesdemenus

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.clasesdemenus.screens.*
import com.example.clasesdemenus.ui.theme.ClasesdemenusTheme
import java.util.Locale

// ─────────────────────────────────────────────────────────────────────────────
// Utilidad: recrea la Activity con el nuevo locale
// ─────────────────────────────────────────────────────────────────────────────
fun ComponentActivity.applyLocale(languageTag: String) {
    val locale = Locale.forLanguageTag(languageTag)
    Locale.setDefault(locale)
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    // Actualiza la configuración en tiempo de ejecución
    @Suppress("DEPRECATION")
    resources.updateConfiguration(config, resources.displayMetrics)
    // Reinicia la Activity para que los strings se recargen
    recreate()
}

class MainActivity : ComponentActivity() {

    // Controla si la Splash Screen puede ocultarse.
    // Ponla en 'true' cuando tus datos ya estén listos.
    private var isSplashReady = false

    override fun onCreate(savedInstanceState: Bundle?) {

        // ── 1. Instalar la Splash Screen ANTES de super.onCreate ──────────────
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        // ── 2. Mantener la Splash Screen hasta que la app esté lista ──────────
        //
        //    setKeepOnScreenCondition: mientras la lambda devuelva 'true',
        //    la Splash Screen permanece visible.
        //    Aquí simulamos una carga de 1.5 s con un Handler; en producción
        //    reemplaza esto por tu ViewModel/estado real.
        splashScreen.setKeepOnScreenCondition { !isSplashReady }

        android.os.Handler(mainLooper).postDelayed({
            isSplashReady = true
        }, 1500) // ← Ajusta según tu tiempo de carga real

        // ── 3. Animación de SALIDA personalizada ──────────────────────────────
        //
        //    setOnExitAnimationListener se ejecuta cuando la Splash Screen
        //    está por desaparecer. Aquí la desvanecemos hacia arriba.
        splashScreen.setOnExitAnimationListener { splashScreenView ->
            val slideUp = android.animation.ObjectAnimator.ofFloat(
                splashScreenView.view,
                android.view.View.TRANSLATION_Y,
                0f,
                -splashScreenView.view.height.toFloat()
            ).apply {
                duration = 500
                interpolator = android.view.animation.AccelerateInterpolator()
            }

            val fadeOut = android.animation.ObjectAnimator.ofFloat(
                splashScreenView.view,
                android.view.View.ALPHA,
                1f,
                0f
            ).apply {
                duration = 500
            }

            android.animation.AnimatorSet().run {
                playTogether(slideUp, fadeOut)
                addListener(object : android.animation.AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        // Eliminar la vista de splash al terminar la animación
                        splashScreenView.remove()
                    }
                })
                start()
            }
        }

        // ── 4. Contenido principal con Jetpack Compose ────────────────────────
        setContent {
            ClasesdemenusTheme(darkTheme = false) {
                val navController = rememberNavController()
                val currentRoute = navController
                    .currentBackStackEntryAsState().value?.destination?.route

                Scaffold(
                    bottomBar = {
                        if (currentRoute != "ubication") {
                            NavigationBar {
                                val items = listOf(
                                    BottomNavItem("home",      Icons.Default.Home,       R.string.home),
                                    BottomNavItem("favorites", Icons.Default.Favorite,   R.string.favorites),
                                    BottomNavItem("email",     Icons.Default.Email,      R.string.email),
                                    BottomNavItem("profile",   Icons.Default.Person,     R.string.profile),
                                    BottomNavItem("ubication", Icons.Default.LocationOn, R.string.ubication)
                                )
                                items.forEach { item ->
                                    NavigationBarItem(
                                        icon = { Icon(item.icon, contentDescription = null) },
                                        label = { Text(stringResource(item.labelRes)) },
                                        selected = currentRoute == item.route,
                                        onClick = {
                                            navController.navigate(item.route) {
                                                popUpTo(navController.graph.startDestinationId) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    },
                    floatingActionButton = {
                        MultiActionFAB(navController)
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home")         { HomeScreen(navController) }
                        composable("favorites")    { FavoritesScreen(navController) }
                        composable("email")        { EmailScreen(navController) }
                        composable("profile")      { ProfileScreen(navController) }
                        composable("ubication")    { UbicationScreen(navController) }
                        composable("extra_screen") { ExtraScreen(navController) }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
data class BottomNavItem(
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val labelRes: Int
)

// ─────────────────────────────────────────────────────────────────────────────
// FAB con menú de acciones + selector de idioma inteligente
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiActionFAB(navController: NavController) {
    val context = LocalContext.current
    val activity = context as? MainActivity
    var showSheet by rememberSaveable { mutableStateOf(false) }

    // Detecta el idioma actual del sistema para ofrecer opciones relevantes
    val currentLang = remember {
        Locale.getDefault().language // "es", "en", "ru"
    }

    FloatingActionButton(
        onClick = { showSheet = true },
        containerColor = MaterialTheme.colorScheme.primary
    ) {
        Icon(Icons.Default.Add, contentDescription = "Más")
    }

    if (showSheet) {
        ModalBottomSheet(onDismissRequest = { showSheet = false }) {
            Column(modifier = Modifier.padding(bottom = 16.dp)) {

                // ── Opción: Cambiar idioma ────────────────────────────────────
                LanguageOption(
                    currentLang = currentLang,
                    onLanguageSelected = { tag ->
                        showSheet = false
                        activity?.applyLocale(tag)
                    }
                )

                HorizontalDivider()

                // ── Opción: Compartir ─────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showSheet = false
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "¡Descarga Clases de Menús!")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Compartir"))
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(stringResource(R.string.share))
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Sección del selector de idioma dentro del BottomSheet
//
// Lógica:
//   • Si el idioma actual es Español → ofrece Inglés y Ruso
//   • Si el idioma actual es Inglés  → ofrece Español y Ruso
//   • Si el idioma actual es Ruso    → ofrece Español e Inglés
//   • Cualquier otro idioma          → ofrece los tres
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun LanguageOption(
    currentLang: String,
    onLanguageSelected: (String) -> Unit
) {
    // Construye las opciones según el idioma actual
    val options: List<Pair<String, String>> = when (currentLang) {
        "es" -> listOf(
            "en" to stringResource(R.string.lang_english),
            "ru" to stringResource(R.string.lang_russian)
        )
        "en" -> listOf(
            "es" to stringResource(R.string.lang_spanish),
            "ru" to stringResource(R.string.lang_russian)
        )
        "ru" -> listOf(
            "es" to stringResource(R.string.lang_spanish),
            "en" to stringResource(R.string.lang_english)
        )
        else -> listOf(
            "es" to stringResource(R.string.lang_spanish),
            "en" to stringResource(R.string.lang_english),
            "ru" to stringResource(R.string.lang_russian)
        )
    }

    Column {
        // Encabezado de la sección
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Language, contentDescription = null)
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = stringResource(R.string.change_language),
                style = MaterialTheme.typography.titleMedium
            )
        }

        // Opciones de idioma disponibles
        options.forEach { (tag, label) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLanguageSelected(tag) }
                    .padding(start = 56.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Bandera emoji + nombre del idioma
                val flag = when (tag) {
                    "en" -> "🇺🇸"
                    "ru" -> "🇷🇺"
                    "es" -> "🇲🇽"
                    else -> "🌐"
                }
                Text("$flag  $label", style = MaterialTheme.typography.bodyLarge)
                Icon(
                    Icons.Default.ArrowForwardIos,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
