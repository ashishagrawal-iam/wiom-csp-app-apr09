package com.wiom.csp.feature.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.data.repository.AuthRepository
import com.wiom.csp.core.logging.WiomLog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class OtpSent(val phoneNumber: String) : AuthUiState
    data object Verified : AuthUiState
    data class Error(val message: String) : AuthUiState
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val log = WiomLog.forClass<AuthViewModel>()

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Persists across state transitions so OtpScreen always has it
    private val _pendingPhone = MutableStateFlow("")
    val pendingPhone: StateFlow<String> = _pendingPhone.asStateFlow()

    fun sendOtp(phoneNumber: String) {
        log.i("otp", "requesting OTP for phone=${phoneNumber.take(4)}****")
        _pendingPhone.value = phoneNumber
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            authRepository.sendOtp(phoneNumber)
                .onSuccess {
                    log.i("otp", "OTP sent successfully")
                    _uiState.value = AuthUiState.OtpSent(phoneNumber)
                }
                .onFailure {
                    log.e("otp", "OTP send failed: ${it.message}")
                    _uiState.value = AuthUiState.Error(it.message ?: "OTP send failed")
                }
        }
    }

    fun verifyOtp(phoneNumber: String, otp: String) {
        log.i("otp", "verifying OTP for phone=${phoneNumber.take(4)}****")
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            authRepository.verifyOtp(phoneNumber, otp)
                .onSuccess {
                    log.i("otp", "OTP verified — user authenticated")
                    _uiState.value = AuthUiState.Verified
                }
                .onFailure {
                    log.e("otp", "OTP verification failed: ${it.message}")
                    _uiState.value = AuthUiState.Error(it.message ?: "OTP verification failed")
                }
        }
    }

    fun loginWithId(userId: String, password: String) {
        log.i("login", "ID login attempt for userId=$userId")
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            authRepository.loginWithId(userId, password)
                .onSuccess {
                    log.i("login", "ID login success")
                    _uiState.value = AuthUiState.Verified
                }
                .onFailure {
                    log.e("login", "ID login failed: ${it.message}")
                    _uiState.value = AuthUiState.Error(it.message ?: "Login failed")
                }
        }
    }

    fun resetError() {
        log.d("state", "error cleared")
        _uiState.value = AuthUiState.Idle
    }

    fun backToPhone() {
        log.d("state", "back to phone entry")
        _uiState.value = AuthUiState.Idle
    }
}
