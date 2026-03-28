package ua.sportbook.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ua.sportbook.data.repository.AuthRepository
import ua.sportbook.util.SessionManager
import java.util.UUID
import javax.inject.Inject

// ─── LoginViewModel ───────────────────────────────────────────────────────────
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val auth: AuthRepository,
    private val session: SessionManager
) : ViewModel() {

    sealed class UiState {
        object Idle    : UiState()
        object Loading : UiState()
        data class NeedOtp(val email: String) : UiState()
        data class Error(val msg: String)     : UiState()
    }

    private val _state = MutableStateFlow<UiState>(UiState.Idle)
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = UiState.Error("Заповніть усі поля"); return
        }
        viewModelScope.launch {
            _state.value = UiState.Loading
            _state.value = when (val r = auth.login(email.trim(), password)) {
                is AuthRepository.AuthResult.OtpRequired -> {
                    auth.generateAndStoreOtp(email.trim())
                    UiState.NeedOtp(email.trim())
                }
                is AuthRepository.AuthResult.WrongPassword -> UiState.Error("Невірний пароль")
                is AuthRepository.AuthResult.UserNotFound  -> UiState.Error("Користувача не знайдено")
                is AuthRepository.AuthResult.Locked        -> {
                    val min = ((r.until - System.currentTimeMillis()) / 60_000) + 1
                    UiState.Error("Заблоковано на $min хв")
                }
                else -> UiState.Error("Невідома помилка")
            }
        }
    }
}

// ─── RegisterViewModel ────────────────────────────────────────────────────────
@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val auth: AuthRepository
) : ViewModel() {

    sealed class UiState {
        object Idle    : UiState()
        object Loading : UiState()
        data class NeedOtp(val email: String) : UiState()
        data class Error(val msg: String)     : UiState()
    }

    private val _state = MutableStateFlow<UiState>(UiState.Idle)
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun register(email: String, password: String, name: String, phone: String) {
        if (email.isBlank() || password.isBlank() || name.isBlank()) {
            _state.value = UiState.Error("Заповніть усі обов'язкові поля"); return
        }
        if (password.length < 8) {
            _state.value = UiState.Error("Пароль має бути не менше 8 символів"); return
        }
        viewModelScope.launch {
            _state.value = UiState.Loading
            auth.register(email.trim(), password, name.trim(), phone.trim())
                .onSuccess {
                    auth.generateAndStoreOtp(email.trim())
                    _state.value = UiState.NeedOtp(email.trim())
                }
                .onFailure { _state.value = UiState.Error(it.message ?: "Помилка реєстрації") }
        }
    }
}

// ─── OtpViewModel ─────────────────────────────────────────────────────────────
@HiltViewModel
class OtpViewModel @Inject constructor(
    private val auth: AuthRepository,
    private val session: SessionManager
) : ViewModel() {

    sealed class UiState {
        object Idle     : UiState()
        object Loading  : UiState()
        object Verified : UiState()
        data class Error(val msg: String) : UiState()
    }

    private val _state = MutableStateFlow<UiState>(UiState.Idle)
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun verify(email: String, code: String) {
        if (code.length != 6) { _state.value = UiState.Error("Введіть 6-значний код"); return }
        viewModelScope.launch {
            _state.value = UiState.Loading
            val ok = auth.verifyOtp(email, code)
            if (ok) {
                val user = auth.findByEmail(email)
                if (user != null) session.saveSession(user.id, UUID.randomUUID().toString())
                _state.value = UiState.Verified
            } else {
                _state.value = UiState.Error("Невірний або прострочений код")
            }
        }
    }

    fun resend(email: String) {
        viewModelScope.launch { auth.generateAndStoreOtp(email) }
    }
}
