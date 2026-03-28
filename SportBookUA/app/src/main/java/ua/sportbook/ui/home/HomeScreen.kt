package ua.sportbook.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ua.sportbook.data.model.SportClass
import ua.sportbook.data.repository.BookingRepository
import ua.sportbook.data.repository.ClassRepository
import ua.sportbook.util.SessionManager
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val classRepo: ClassRepository,
    private val bookRepo:  BookingRepository,
    private val session:   SessionManager
) : ViewModel() {

    data class UiState(
        val popular: List<SportClass> = emptyList(),
        val activeBookingsCount: Int  = 0,
        val userName: String          = ""
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init { load() }

    private fun load() {
        viewModelScope.launch {
            val uid = session.getUserId()
            combine(
                classRepo.getPopular(),
                bookRepo.getBookingsForUser(uid)
            ) { popular, bookings ->
                UiState(
                    popular = popular,
                    activeBookingsCount = bookings.count { it.status.name == "ACTIVE" }
                )
            }.collect { _state.value = it }
        }
    }
}

// ─── HomeScreen ───────────────────────────────────────────────────────────────
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import ua.sportbook.data.model.SportClass
import ua.sportbook.ui.navigation.Route
import ua.sportbook.ui.navigation.SportBookBottomBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    vm: HomeViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SportBook UA") },
                actions = {
                    IconButton(onClick = { navController.navigate(Route.Profile.path) }) {
                        Icon(Icons.Default.AccountCircle, "Профіль")
                    }
                }
            )
        },
        bottomBar = { SportBookBottomBar(navController) }
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
        ) {
            // Stats banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Мої бронювання",
                            style = MaterialTheme.typography.labelLarge)
                        Text("${state.activeBookingsCount} активних",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Icon(Icons.Default.SportsSoccer, null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }

            // Quick actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAction(
                    icon  = Icons.Default.CalendarMonth,
                    label = "Розклад",
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Route.Schedule.path) }
                )
                QuickAction(
                    icon  = Icons.Default.BookOnline,
                    label = "Бронювання",
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Route.Bookings.path) }
                )
            }

            Spacer(Modifier.height(16.dp))

            // Popular classes
            Text("Популярні заняття",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))

            if (state.popular.isEmpty()) {
                Box(
                    Modifier.fillMaxWidth().height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.popular) { cls ->
                        PopularClassCard(cls,
                            onClick = { navController.navigate(Route.Schedule.path) })
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuickAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun PopularClassCard(cls: SportClass, onClick: () -> Unit) {
    val categoryIcon = when (cls.category.name) {
        "SWIMMING" -> Icons.Default.Pool
        "YOGA"     -> Icons.Default.SelfImprovement
        "BOXING"   -> Icons.Default.SportsMartialArts
        else       -> Icons.Default.FitnessCenter
    }
    Card(
        modifier = Modifier.width(180.dp),
        onClick  = onClick
    ) {
        Column(Modifier.padding(12.dp)) {
            Icon(categoryIcon, null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(cls.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            Text(cls.trainer, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text("${cls.enrolled}/${cls.capacity} учасників",
                style = MaterialTheme.typography.labelSmall)
        }
    }
}
