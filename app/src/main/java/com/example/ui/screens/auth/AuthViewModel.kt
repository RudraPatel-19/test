package com.example.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Role
import com.example.data.model.User
import com.example.data.repository.CivicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val civicRepository: CivicRepository
) : ViewModel() {

    val currentUser: StateFlow<User?> = civicRepository.currentUser

    fun login(email: String, role: Role, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            civicRepository.login(role, email)
            onComplete()
        }
    }

    fun switchRole(role: Role) {
        viewModelScope.launch {
            civicRepository.switchRole(role)
        }
    }

    fun logout() {
        viewModelScope.launch {
            civicRepository.logout()
        }
    }
}
