package org.civicloop.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.civicloop.app.data.local.UserSession
import org.civicloop.app.data.repository.AuthRepository
import org.civicloop.app.data.repository.AuthResult

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val session: StateFlow<UserSession> = authRepository.session
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSession(false, null, null, null, "CITIZEN")
        )

    val isOnboardingCompleted: StateFlow<Boolean> = authRepository.isOnboardingCompleted
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    private val _signInState = MutableStateFlow(SignInState())
    val signInState: StateFlow<SignInState> = _signInState.asStateFlow()

    private val _createAccountState = MutableStateFlow(CreateAccountState())
    val createAccountState: StateFlow<CreateAccountState> = _createAccountState.asStateFlow()

    private val _forgotPasswordState = MutableStateFlow(ForgotPasswordState())
    val forgotPasswordState: StateFlow<ForgotPasswordState> = _forgotPasswordState.asStateFlow()

    // Sign In Actions
    fun onIdentifierChanged(value: String) {
        _signInState.update { it.copy(identifier = value, identifierError = null, authError = null) }
    }

    fun onPasswordChanged(value: String) {
        _signInState.update { it.copy(password = value, passwordError = null, authError = null) }
    }

    fun togglePasswordVisibility() {
        _signInState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun signIn(onSuccess: () -> Unit) {
        val state = _signInState.value
        val cleanIdentifier = state.identifier.trim()
        val password = state.password

        var hasError = false
        var identifierError: String? = null
        var passwordError: String? = null

        if (cleanIdentifier.isEmpty()) {
            identifierError = "Please enter your email or mobile number."
            hasError = true
        } else if (!isValidIdentifier(cleanIdentifier)) {
            identifierError = "Enter a valid email or 10-digit mobile number."
            hasError = true
        }

        if (password.isEmpty()) {
            passwordError = "Password cannot be empty."
            hasError = true
        }

        if (hasError) {
            _signInState.update {
                it.copy(
                    identifierError = identifierError,
                    passwordError = passwordError,
                    authError = null
                )
            }
            return
        }

        _signInState.update { it.copy(isLoading = true, authError = null) }

        viewModelScope.launch {
            when (val result = authRepository.signIn(cleanIdentifier, password)) {
                is AuthResult.Success -> {
                    _signInState.update { it.copy(isLoading = false, authError = null) }
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _signInState.update {
                        it.copy(
                            isLoading = false,
                            authError = result.message
                        )
                    }
                }
                AuthResult.Loading -> Unit
            }
        }
    }

    // Create Account Actions
    fun onFullNameChanged(value: String) {
        _createAccountState.update { it.copy(fullName = value, fullNameError = null, error = null) }
    }

    fun onCreateIdentifierChanged(value: String) {
        _createAccountState.update { it.copy(identifier = value, identifierError = null, error = null) }
    }

    fun onCreatePasswordChanged(value: String) {
        _createAccountState.update { it.copy(password = value, passwordError = null, error = null) }
    }

    fun onConfirmPasswordChanged(value: String) {
        _createAccountState.update { it.copy(confirmPassword = value, confirmPasswordError = null, error = null) }
    }

    fun toggleCreatePasswordVisibility() {
        _createAccountState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _createAccountState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun createAccount(onSuccess: () -> Unit) {
        val state = _createAccountState.value
        val name = state.fullName.trim()
        val identifier = state.identifier.trim()
        val password = state.password
        val confirmPassword = state.confirmPassword

        var hasError = false
        var nameError: String? = null
        var idError: String? = null
        var passError: String? = null
        var confirmError: String? = null

        if (name.isEmpty()) {
            nameError = "Full name is required."
            hasError = true
        }

        if (identifier.isEmpty()) {
            idError = "Please enter your email or mobile number."
            hasError = true
        } else if (!isValidIdentifier(identifier)) {
            idError = "Enter a valid email or 10-digit mobile number."
            hasError = true
        }

        if (password.length < 8) {
            passError = "Password must be at least 8 characters."
            hasError = true
        }

        if (password != confirmPassword) {
            confirmError = "Passwords do not match."
            hasError = true
        }

        if (hasError) {
            _createAccountState.update {
                it.copy(
                    fullNameError = nameError,
                    identifierError = idError,
                    passwordError = passError,
                    confirmPasswordError = confirmError,
                    error = null
                )
            }
            return
        }

        _createAccountState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            when (val result = authRepository.createAccount(name, identifier, password)) {
                is AuthResult.Success -> {
                    _createAccountState.update { it.copy(isLoading = false, error = null) }
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _createAccountState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                AuthResult.Loading -> Unit
            }
        }
    }

    // Forgot Password Actions
    fun onForgotIdentifierChanged(value: String) {
        _forgotPasswordState.update { it.copy(identifier = value, identifierError = null, error = null) }
    }

    fun onForgotNewPasswordChanged(value: String) {
        _forgotPasswordState.update { it.copy(newPassword = value, newPasswordError = null, error = null) }
    }

    fun onForgotConfirmPasswordChanged(value: String) {
        _forgotPasswordState.update { it.copy(confirmPassword = value, confirmPasswordError = null, error = null) }
    }

    fun toggleForgotPassVisibility() {
        _forgotPasswordState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun resetPassword(onSuccess: () -> Unit) {
        val state = _forgotPasswordState.value
        val identifier = state.identifier.trim()
        val newPassword = state.newPassword
        val confirmPassword = state.confirmPassword

        var hasError = false
        var idError: String? = null
        var passError: String? = null
        var confirmError: String? = null

        if (identifier.isEmpty()) {
            idError = "Please enter your registered email or mobile number."
            hasError = true
        }

        if (newPassword.length < 8) {
            passError = "Password must be at least 8 characters."
            hasError = true
        }

        if (newPassword != confirmPassword) {
            confirmError = "Passwords do not match."
            hasError = true
        }

        if (hasError) {
            _forgotPasswordState.update {
                it.copy(
                    identifierError = idError,
                    newPasswordError = passError,
                    confirmPasswordError = confirmError,
                    error = null
                )
            }
            return
        }

        _forgotPasswordState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            when (val result = authRepository.resetPasswordLocal(identifier, newPassword)) {
                is AuthResult.Success -> {
                    _forgotPasswordState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Password reset successfully! Please sign in with your new password.",
                            error = null
                        )
                    }
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _forgotPasswordState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
                AuthResult.Loading -> Unit
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            authRepository.setOnboardingCompleted()
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }

    private fun isValidIdentifier(identifier: String): Boolean {
        val emailPattern = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        val mobilePattern = "^[+]?[0-9]{10,13}$".toRegex()
        return emailPattern.matches(identifier) || mobilePattern.matches(identifier)
    }
}
