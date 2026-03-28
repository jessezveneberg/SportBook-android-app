package ua.sportbook.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ua.sportbook.data.model.User
import ua.sportbook.data.repository.AuthRepository
import ua.sportbook.data.repository.BookingRepository
import ua.sportbook.util.SessionManager
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val session:   SessionManager,
    private val auth:      AuthRepository,
    private val bookRepo:  BookingRepository
) : ViewModel() {

    data class UiState(
        val user:            User?  = null,
        val totalBookings:   Int    = 0,
        val activeBookings:  Int    = 0,
        val cancelledBookings: Int  = 0
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init { load() }

    private fun load() {
        viewModelScope.launch {
            val uid = session.getUserId()
            // Load bookings stats
            bookRepo.getBookingsForUser(uid).collect { bookings ->
                _state.update { s ->
                    s.copy(
                        totalBookings    = bookings.size,
                        activeBookings   = bookings.count { it.status.name == "ACTIVE" },
                        cancelledBookings = bookings.count { it.status.name == "CANCELLED" }
                    )
                }
            }
        }
    }

    fun logout() { session.clearSession() }
}

// ─── ProfileScreen ────────────────────────────────────────────────────────────
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    vm: ProfileViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title  = { Text("Вийти з акаунту?") },
            text   = { Text("Ви впевнені, що хочете вийти?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.logout()
                    onLogout()
                }) { Text("Вийти") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Скасувати") }
            }
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Профіль") }) }
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            // Avatar
            Surface(
                shape  = MaterialTheme.shapes.extraLarge,
                color  = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(96.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(state.user?.name ?: "Користувач",
                style = MaterialTheme.typography.headlineSmall)
            Text(state.user?.email ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(Modifier.height(24.dp))

            // Stats
            Card(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem("Всього", state.totalBookings)
                    VerticalDivider(Modifier.height(40.dp))
                    StatItem("Активних", state.activeBookings)
                    VerticalDivider(Modifier.height(40.dp))
                    StatItem("Скасовано", state.cancelledBookings)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Security info card
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Безпека", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    SecurityRow(Icons.Default.Lock,          "Шифрування паролю",   "PBKDF2-SHA256 (310k ітерацій)")
                    SecurityRow(Icons.Default.VerifiedUser,  "Двофакторна перевірка","OTP-код (30 секунд)")
                    SecurityRow(Icons.Default.Shield,        "Захист від атак",      "Блокування після 3 спроб")
                    SecurityRow(Icons.Default.HttpsOutlined, "Мережа",               "HTTPS only")
                }
            }

            Spacer(Modifier.height(16.dp))

            if (state.user?.phone?.isNotBlank() == true) {
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, null,
                            tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text(state.user!!.phone)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.weight(1f))

            OutlinedButton(
                onClick  = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors   = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(Icons.Default.Logout, null)
                Spacer(Modifier.width(8.dp))
                Text("Вийти з акаунту")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatItem(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$value", style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SecurityRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, style = MaterialTheme.typography.bodySmall)
            Text(value,  style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
