package ua.sportbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import ua.sportbook.ui.navigation.Route
import ua.sportbook.ui.navigation.SportBookNavGraph
import ua.sportbook.ui.theme.SportBookTheme
import ua.sportbook.util.SessionManager
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val start = if (session.isLoggedIn()) Route.Home.path else Route.Login.path

        setContent {
            SportBookTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    SportBookNavGraph(
                        navController    = navController,
                        startDestination = start
                    )
                }
            }
        }
    }
}
