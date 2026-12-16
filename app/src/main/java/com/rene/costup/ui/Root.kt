package com.rene.costup.ui

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rene.costup.AppContainer
import com.rene.costup.ui.patterns.PatternsScreen
import com.rene.costup.ui.profiles.ProfileEditScreen
import com.rene.costup.ui.profiles.ProfilesScreen
import com.rene.costup.ui.theme.CostupTheme
import com.rene.costup.ui.tricks.TricksScreen
import com.rene.costup.ui.tutorials.TutorialDetailScreen
import com.rene.costup.ui.tutorials.TutorialsScreen

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("tutoriales", "Tutoriales", Icons.AutoMirrored.Filled.List),
    Tab("medidas", "Medidas", Icons.Filled.Person),
    Tab("moldes", "Moldes", Icons.Filled.Edit),
    Tab("trucos", "Trucos", Icons.Filled.Build),
)

@Composable
fun CostupRoot(app: AppContainer) {
    CostupTheme {
        val nav = rememberNavController()
        val entry by nav.currentBackStackEntryAsState()
        val current = entry?.destination?.route
        Scaffold(
            bottomBar = {
                // Al medir o seguir un tutorial se aprovecha toda la pantalla.
                if (tabs.any { it.route == current }) NavigationBar {
                    tabs.forEach { tab ->
                        val selected = current?.startsWith(tab.route) == true ||
                            (tab.route == "tutoriales" && current?.startsWith("tutorial/") == true) ||
                            (tab.route == "medidas" && current?.startsWith("perfil/") == true)
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            },
        ) { padding ->
            NavHost(nav, startDestination = "tutoriales", modifier = Modifier.padding(padding).consumeWindowInsets(padding)) {
                composable("tutoriales") {
                    TutorialsScreen(app) { id -> nav.navigate("tutorial/$id") }
                }
                composable("tutorial/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                    TutorialDetailScreen(app, it.arguments?.getString("id").orEmpty()) { nav.popBackStack() }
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
                composable("moldes") { PatternsScreen(app) { id, guide -> nav.navigate("perfil/$id?guia=$guide") } }
                composable("trucos") { TricksScreen(app) }
            }
        }
    }
}
