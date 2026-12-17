package com.rene.costup.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rene.costup.AppContainer
import com.rene.costup.R
import com.rene.costup.ui.designs.DesignScreen
import com.rene.costup.ui.designs.DesignsScreen
import com.rene.costup.ui.profiles.ProfileEditScreen
import com.rene.costup.ui.profiles.ProfilesScreen
import com.rene.costup.ui.theme.CostupTheme
import com.rene.costup.ui.tricks.TricksScreen
import com.rene.costup.ui.tutorials.TutorialDetailScreen
import com.rene.costup.ui.tutorials.TutorialsScreen

private data class Tab(val route: String, val label: String, @DrawableRes val icon: Int)

private val tabs = listOf(
    Tab("disenos", "Diseños", R.drawable.ic_gancho),
    Tab("medidas", "Medidas", R.drawable.ic_cinta),
    Tab("tutoriales", "Tutoriales", R.drawable.ic_aguja),
    Tab("trucos", "Trucos", R.drawable.ic_tijeras),
)

@Composable
fun CostupRoot(app: AppContainer) {
    CostupTheme {
        val nav = rememberNavController()
        val entry by nav.currentBackStackEntryAsState()
        val current = entry?.destination?.route
        fun tutorial(id: String, design: String?) = nav.navigate("tutorial/$id" + if (design != null) "?diseno=$design" else "")
        Scaffold(
            // Cada pantalla acomoda sus orillas: así el color de un diseño llega hasta arriba.
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                // Al ver un diseño, medir o coser se aprovecha toda la pantalla.
                if (current == null || tabs.any { it.route == current }) Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    // Con letra muy grande los nombres se partirían: aquí crecen solo hasta donde caben.
                    val scale = LocalDensity.current.fontScale
                    val label = MaterialTheme.typography.labelMedium.let { if (scale > 1.15f) it.copy(fontSize = it.fontSize * (1.15f / scale)) else it }
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        tabs.forEach { tab ->
                            NavigationBarItem(
                                selected = current == tab.route,
                                onClick = {
                                    nav.navigate(tab.route) {
                                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                                label = { Text(tab.label, style = label, maxLines = 1, softWrap = false) },
                                colors = NavigationBarItemDefaults.colors(selectedTextColor = MaterialTheme.colorScheme.onSurface),
                            )
                        }
                    }
                }
            },
        ) { padding ->
            NavHost(
                nav, startDestination = "disenos", modifier = Modifier.padding(padding).consumeWindowInsets(padding),
                enterTransition = { fadeIn(tween(180)) }, exitTransition = { fadeOut(tween(120)) },
            ) {
                composable("disenos") {
                    DesignsScreen(app, onOpen = { nav.navigate("diseno/$it") }, onNewProfile = { nav.navigate("perfil/0") })
                }
                composable("diseno/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                    DesignScreen(
                        app, it.arguments?.getString("id").orEmpty(),
                        onBack = { nav.popBackStack() },
                        onMeasure = { id, guide -> nav.navigate("perfil/$id?guia=$guide") },
                        onTutorial = ::tutorial,
                    )
                }
                composable("medidas") {
                    ProfilesScreen(app) { id -> nav.navigate("perfil/$id") }
                }
                composable(
                    "perfil/{id}?guia={guia}",
                    arguments = listOf(
                        navArgument("id") { type = NavType.LongType },
                        navArgument("guia") { type = NavType.StringType; nullable = true },
                    ),
                ) {
                    ProfileEditScreen(app, it.arguments?.getLong("id") ?: 0L, it.arguments?.getString("guia")) { nav.popBackStack() }
                }
                composable("tutoriales") { TutorialsScreen(app, ::tutorial) }
                composable(
                    "tutorial/{id}?diseno={diseno}",
                    arguments = listOf(
                        navArgument("id") { type = NavType.StringType },
                        navArgument("diseno") { type = NavType.StringType; nullable = true },
                    ),
                ) {
                    TutorialDetailScreen(app, it.arguments?.getString("id").orEmpty(), it.arguments?.getString("diseno")) { nav.popBackStack() }
                }
                composable("trucos") { TricksScreen(app) }
            }
        }
    }
}
