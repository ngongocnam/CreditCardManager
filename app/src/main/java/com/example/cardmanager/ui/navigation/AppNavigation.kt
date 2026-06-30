package com.example.cardmanager.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cardmanager.ui.screen.cards.CardListScreen
import com.example.cardmanager.ui.screen.recommender.RecommenderScreen

private sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Search : Screen("search", "Gợi Ý",       Icons.Default.Search)
    object Cards  : Screen("cards",  "Thẻ Của Tôi", Icons.Default.CreditCard)
}

private val bottomItems = listOf(Screen.Search, Screen.Cards)

@Composable
fun AppNavigation() {
    val nav = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStack by nav.currentBackStackEntryAsState()
                val current = backStack?.destination
                bottomItems.forEach { screen ->
                    NavigationBarItem(
                        selected = current?.hierarchy?.any { it.route == screen.route } == true,
                        onClick  = {
                            nav.navigate(screen.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        },
                        icon  = { Icon(screen.icon, screen.label) },
                        label = { Text(screen.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = Screen.Search.route, modifier = Modifier.padding(padding)) {
            composable(Screen.Search.route) { RecommenderScreen() }
            composable(Screen.Cards.route)  { CardListScreen() }
        }
    }
}
