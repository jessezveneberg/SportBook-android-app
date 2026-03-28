package ua.sportbook.ui.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ua.sportbook.data.model.*
import ua.sportbook.data.repository.BookingRepository
import ua.sportbook.data.repository.ClassRepository
import ua.sportbook.util.SessionManager
import javax.inject.Inject

data class BookingWithClass(
    val booking: Booking,
    val sportClass: SportClass?
)

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val bookRepo:  BookingRepository,
    private val classRepo: ClassRepository,
    private val session:   SessionManager
) : ViewModel() {

    data class UiState(
        val active:    List<BookingWithClass> = emptyList(),
        val cancelled: List<BookingWithClass> = emptyList(),
        val isLoading: Boolean                = false,
        val message:   String?                = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    // Cache classes list for lookups
    private var allClasses: List<SportClass> = emptyList()

    init {
        viewModelScope.launch {
            classRepo.getAll().collect { allClasses = it }
        }
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val uid = session.getUserId()
            bookRepo.getBookingsForUser(uid).collect { bookings ->
                val enriched = bookings.map { b ->
                    BookingWithClass(b, allClasses.find { it.id == b.classId })
                }
                _state.update {
                    it.copy(
                        active    = enriched.filter { bwc -> bwc.booking.status == BookingStatus.ACTIVE },
                        cancelled = enriched.filter { bwc -> bwc.booking.status == BookingStatus.CANCELLED }
                    )
                }
            }
        }
    }

    fun cancel(booking: Booking) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            runCatching { bookRepo.cancel(booking) }
                .onSuccess { _state.update { s -> s.copy(isLoading = false, message = "Бронювання скасовано") } }
                .onFailure { e -> _state.update { s -> s.copy(isLoading = false, message = e.message) } }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }
}

// ─── BookingScreen ────────────────────────────────────────────────────────────
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import ua.sportbook.data.model.BookingStatus
import ua.sportbook.ui.navigation.SportBookBottomBar
import ua.sportbook.ui.schedule.catLabels
import ua.sportbook.ui.schedule.dayLabels

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    navController: NavController,
    vm: BookingViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    val snackHost = remember { SnackbarHostState() }
    var showCancelDialog by remember { mutableStateOf<BookingWithClass?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(state.message) {
        state.message?.let { snackHost.showSnackbar(it); vm.clearMessage() }
    }

    showCancelDialog?.let { bwc ->
        AlertDialog(
            onDismissRequest = { showCancelDialog = null },
            title   = { Text("Скасувати бронювання?") },
            text    = { Text("Ви впевнені, що хочете скасувати запис на «${bwc.sportClass?.title ?: "заняття"}»?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.cancel(bwc.booking)
                    showCancelDialog = null
                }) { Text("Скасувати запис", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = null }) { Text("Залишити") }
            }
        )
    }

    Scaffold(
        topBar       = { TopAppBar(title = { Text("Мої бронювання") }) },
        bottomBar    = { SportBookBottomBar(navController) },
        snackbarHost = { SnackbarHost(snackHost) }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 },
                    text = { Text("Активні (${state.active.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 },
                    text = { Text("Скасовані (${state.cancelled.size})") })
            }

            val list = if (selectedTab == 0) state.active else state.cancelled

            if (list.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.EventBusy, null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Text(if (selectedTab == 0) "Немає активних бронювань"
                        else "Немає скасованих бронювань",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(list, key = { it.booking.id }) { bwc ->
                        BookingCard(
                            bwc     = bwc,
                            onCancel = { if (selectedTab == 0) showCancelDialog = bwc }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingCard(bwc: BookingWithClass, onCancel: () -> Unit) {
    val cls     = bwc.sportClass
    val isActive = bwc.booking.status == BookingStatus.ACTIVE

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(
            containerColor = if (isActive)
                MaterialTheme.colorScheme.surface
            else
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(cls?.title ?: "Заняття #${bwc.booking.classId}",
                    style = MaterialTheme.typography.titleMedium)
                if (cls != null) {
                    Text("${catLabels[cls.category]} • ${dayLabels[cls.dayOfWeek]} ${cls.timeStart}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Тренер: ${cls.trainer}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(4.dp))
                AssistChip(
                    onClick = {},
                    label   = { Text(if (isActive) "Активне" else "Скасоване") },
                    leadingIcon = {
                        Icon(
                            if (isActive) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            null, Modifier.size(16.dp)
                        )
                    }
                )
            }
            if (isActive) {
                IconButton(onClick = onCancel) {
                    Icon(Icons.Default.Close, "Скасувати",
                        tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
