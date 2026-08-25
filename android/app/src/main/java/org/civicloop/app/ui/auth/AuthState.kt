package org.civicloop.app.ui.auth

data class SignInState(
    val identifier: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val identifierError: String? = null,
    val passwordError: String? = null,
    val authError: String? = null
)

data class CreateAccountState(
    val fullName: String = "",
    val identifier: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val fullNameError: String? = null,
    val identifierError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val error: String? = null
)

data class ForgotPasswordState(
    val identifier: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val identifierError: String? = null,
    val newPasswordError: String? = null,
    val confirmPasswordError: String? = null,
    val successMessage: String? = null,
    val error: String? = null
)
