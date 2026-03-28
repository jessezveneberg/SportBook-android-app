package ua.sportbook.ui.schedule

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

@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val classRepo: ClassRepository,
    private val bookRepo:  BookingRepository,
    private val session:   SessionManager
) : ViewModel() {

    data class UiState(
        val classes:         List<SportClass> = emptyList(),
        val selectedDay:     DayOfWeek?       = null,
        val selectedCat:     Category?        = null,
        val bookingResult:   String?          = null,
        val isLoading:       Boolean          = false
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val selectedDay = MutableStateFlow<DayOfWeek?>(null)
    private val selectedCat = MutableStateFlow<Category?>(null)

    init {
        viewModelScope.launch {
            combine(selectedDay, selectedCat) { day, cat -> day to cat }
                .flatMapLatest { (day, cat) ->
                    when {
                        day != null -> classRepo.getByDay(day)
                        cat != null -> classRepo.getByCategory(cat)
                        else        -> classRepo.getAll()
                    }
                }
                .collect { list ->
                    _state.update { it.copy(classes = list) }
                }
        }
    }

    fun filterDay(day: DayOfWeek?) {
        selectedDay.value = day
        selectedCat.value = null
        _state.update { it.copy(selectedDay = day, selectedCat = null) }
    }

    fun filterCategory(cat: Category?) {
        selectedCat.value = cat
        selectedDay.value = null
        _state.update { it.copy(selectedCat = cat, selectedDay = null) }
    }

    fun book(classId: Long) {
        viewModelScope.launch {
            val uid = session.getUserId()
            _state.update { it.copy(isLoading = true, bookingResult = null) }
            bookRepo.book(uid, classId)
                .onSuccess { _state.update { s -> s.copy(isLoading = false, bookingResult = "✓ Успішно записано!") } }
                .onFailure { e -> _state.update { s -> s.copy(isLoading = false, bookingResult = e.message) } }
        }
    }

    fun clearResult() = _state.update { it.copy(bookingResult = null) }
}

// ─── ScheduleScreen ───────────────────────────────────────────────────────────
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import ua.sportbook.data.model.*
import ua.sportbook.ui.navigation.SportBookBottomBar

private val dayLabels = mapOf(
    DayOfWeek.MON to "Пн", DayOfWeek.TUE to "Вт", DayOfWeek.WED to "Ср",
    DayOfWeek.THU to "Чт", DayOfWeek.FRI to "Пт", DayOfWeek.SAT to "Сб", DayOfWeek.SUN to "Нд"
)
private val catLabels = mapOf(
    Category.SWIMMING to "🏊 Плавання", Category.YOGA to "🧘 Йога",
    Category.BOXING to "🥊 Бокс", Category.FITNESS to "🏋 Фітнес",
    Category.PILATES to "🤸 Пілатес", Category.CROSSFIT to "⚡ Кросфіт"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    navController: NavController,
    vm: ScheduleViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    val snackHost = remember { SnackbarHostState() }

    LaunchedEffect(state.bookingResult) {
        state.bookingResult?.let {
            snackHost.showSnackbar(it)
            vm.clearResult()
        }
    }

    Scaffold(
        topBar      = { TopAppBar(title = { Text("Розклад занять") }) },
        bottomBar   = { SportBookBottomBar(navController) },
        snackbarHost = { SnackbarHost(snackHost) }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {

            // Day filter chips
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedDay == null && state.selectedCat == null,
                    onClick  = { vm.filterDay(null) },
                    label    = { Text("Всі") }
                )
                DayOfWeek.values().forEach { day ->
                    FilterChip(
                        selected = state.selectedDay == day,
                        onClick  = { vm.filterDay(if (state.selectedDay == day) null else day) },
                        label    = { Text(dayLabels[day] ?: day.name) }
                    )
                }
            }

            // Category filter chips
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Category.values().forEach { cat ->
                    FilterChip(
                        selected = state.selectedCat == cat,
                        onClick  = { vm.filterCategory(if (state.selectedCat == cat) null else cat) },
                        label    = { Text(catLabels[cat] ?: cat.name) }
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            if (state.classes.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Занять не знайдено", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.classes, key = { it.id }) { cls ->
                        ClassCard(
                            cls      = cls,
                            onBook   = { vm.book(cls.id) },
                            loading  = state.isLoading
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClassCard(
    cls: SportClass,
    onBook: () -> Unit,
    loading: Boolean = false
) {
    val isFull = cls.enrolled >= cls.capacity
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(cls.title, style = MaterialTheme.typography.titleMedium)
                    Text("${catLabels[cls.category]} • ${cls.trainer}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(cls.timeStart, style = MaterialTheme.typography.titleSmall)
                    Text("${dayLabels[cls.dayOfWeek]}", style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                LinearProgressIndicator(
                    progress = { if (cls.capacity > 0) cls.enrolled.toFloat() / cls.capacity else 0f },
                    modifier = Modifier.weight(1f).height(6.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text("${cls.enrolled}/${cls.capacity}",
                    style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("${cls.durationMin} хв",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(
                    onClick  = onBook,
                    enabled  = !isFull && !loading,
                    modifier = Modifier.height(36.dp)
                ) {
                    if (loading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    else Text(if (isFull) "Місць немає" else "Записатись")
                }
            }
        }
    }
}
