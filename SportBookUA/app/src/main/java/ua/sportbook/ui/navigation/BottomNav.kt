package ua.sportbook.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

data class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
)

val bottomNavItems = listOf(
    BottomNavItem(Route.Home.path,     Icons.Default.Home,          "Головна"),
    BottomNavItem(Route.Schedule.path, Icons.Default.CalendarMonth, "Розклад"),
    BottomNavItem(Route.Bookings.path, Icons.Default.BookOnline,    "Бронювання"),
    BottomNavItem(Route.Profile.path,  Icons.Default.Person,        "Профіль")
)

@Composable
fun SportBookBottomBar(navController: NavController) {
    val backStack by navController.currentBackStackEntryAsState()
    val current   = backStack?.destination?.route

    NavigationBar {
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                selected = current == item.route,
                onClick  = {
                    if (current != item.route)
                        navController.navigate(item.route) {
                            popUpTo(Route.Home.path) { saveState = true }
                            launchSingleTop = true
                            restoreState    = true
                        }
                },
                icon  = { Icon(item.icon, item.label) },
                label = { Text(item.label) }
            )
        }
    }
}
