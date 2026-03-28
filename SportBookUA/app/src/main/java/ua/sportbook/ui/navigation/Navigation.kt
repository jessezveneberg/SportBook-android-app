package ua.sportbook.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import ua.sportbook.ui.auth.LoginScreen
import ua.sportbook.ui.auth.OtpScreen
import ua.sportbook.ui.auth.RegisterScreen
import ua.sportbook.ui.booking.BookingScreen
import ua.sportbook.ui.home.HomeScreen
import ua.sportbook.ui.profile.ProfileScreen
import ua.sportbook.ui.schedule.ScheduleScreen

sealed class Route(val path: String) {
    object Login    : Route("login")
    object Register : Route("register")
    object Otp      : Route("otp/{email}") {
        fun create(email: String) = "otp/${email}"
    }
    object Home     : Route("home")
    object Schedule : Route("schedule")
    object Bookings : Route("bookings")
    object Profile  : Route("profile")
}

@Composable
fun SportBookNavGraph(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(navController = navController, startDestination = startDestination) {

        composable(Route.Login.path) {
            LoginScreen(
                onLoginSuccess = { email ->
                    navController.navigate(Route.Otp.create(email)) {
                        popUpTo(Route.Login.path) { inclusive = true }
                    }
                },
                onRegister = { navController.navigate(Route.Register.path) }
            )
        }

        composable(Route.Register.path) {
            RegisterScreen(
                onRegistered = { email ->
                    navController.navigate(Route.Otp.create(email)) {
                        popUpTo(Route.Register.path) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.Otp.path) { back ->
            val email = back.arguments?.getString("email") ?: ""
            OtpScreen(
                email = email,
                onVerified = {
                    navController.navigate(Route.Home.path) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.Home.path)     { HomeScreen(navController)     }
        composable(Route.Schedule.path) { ScheduleScreen(navController) }
        composable(Route.Bookings.path) { BookingScreen(navController)  }
        composable(Route.Profile.path)  {
            ProfileScreen(
                onLogout = {
                    navController.navigate(Route.Login.path) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
