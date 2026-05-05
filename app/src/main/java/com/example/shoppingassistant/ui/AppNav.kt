package com.example.shoppingassistant.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Recommend
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.shoppingassistant.ui.screens.DailyNeedsScreen
import com.example.shoppingassistant.ui.screens.HomeScreen
import com.example.shoppingassistant.ui.screens.OffersScreen
import com.example.shoppingassistant.ui.screens.RecommendationScreen
import com.example.shoppingassistant.ui.screens.SettingsScreen
import com.example.shoppingassistant.ui.screens.ShoppingListScreen

private sealed class Tab(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Tab("home", "Domov", Icons.Filled.Home)
    data object ShoppingList : Tab("list", "Seznam", Icons.Filled.ShoppingCart)
    data object Offers : Tab("offers", "Akcije", Icons.Filled.LocalOffer)
    data object Recommend : Tab("recommend", "Predlog", Icons.Filled.Recommend)
    data object Settings : Tab("settings", "Nastavitve", Icons.Filled.Settings)
}

private val tabs = listOf(Tab.Home, Tab.ShoppingList, Tab.Offers, Tab.Recommend, Tab.Settings)

@Composable
fun AppNav() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    val selected = backStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (currentRoute != tab.route) {
                                navController.navigate(tab.route) {
                                    launchSingleTop = true
                                    popUpTo(Tab.Home.route) { saveState = true }
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title) },
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Tab.Home.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(Tab.Home.route) { HomeScreen(onOpenList = { navController.navigate(Tab.ShoppingList.route) },
                                                      onOpenOffers = { navController.navigate(Tab.Offers.route) },
                                                      onOpenRecommend = { navController.navigate(Tab.Recommend.route) }) }
            composable(Tab.ShoppingList.route) { ShoppingListScreen() }
            composable(Tab.Offers.route) { OffersScreen() }
            composable(Tab.Recommend.route) { RecommendationScreen() }
            composable(Tab.Settings.route) { SettingsScreen(onOpenDailyNeeds = { navController.navigate("daily_needs") }) }
            composable("daily_needs") { DailyNeedsScreen() }
        }
    }
}
