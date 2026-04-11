package com.wiom.csp.feature.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.data.repository.AuthRepository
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

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Persists across state transitions so OtpScreen always has it
    private val _pendingPhone = MutableStateFlow("")
    val pendingPhone: StateFlow<String> = _pendingPhone.asStateFlow()

    fun sendOtp(phoneNumber: String) {
        _pendingPhone.value = phoneNumber
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            authRepository.sendOtp(phoneNumber)
                .onSuccess { _uiState.value = AuthUiState.OtpSent(phoneNumber) }
                .onFailure { _uiState.value = AuthUiState.Error(it.message ?: "OTP send failed") }
        }
    }

    fun verifyOtp(phoneNumber: String, otp: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            authRepository.verifyOtp(phoneNumber, otp)
                .onSuccess { _uiState.value = AuthUiState.Verified }
                .onFailure { _uiState.value = AuthUiState.Error(it.message ?: "OTP verification failed") }
        }
    }

    fun loginWithId(userId: String, password: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            authRepository.loginWithId(userId, password)
                .onSuccess { _uiState.value = AuthUiState.Verified }
                .onFailure { _uiState.value = AuthUiState.Error(it.message ?: "Login failed") }
        }
    }

    fun resetError() {
        _uiState.value = AuthUiState.Idle
    }

    fun backToPhone() {
        _uiState.value = AuthUiState.Idle
    }
}
