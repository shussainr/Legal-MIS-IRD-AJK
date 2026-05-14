package com.ajklaw.casemanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ajklaw.casemanager.data.User
import com.ajklaw.casemanager.data.UserDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import com.ajklaw.casemanager.model.UserRole
import com.ajklaw.casemanager.util.SecurityUtils

class AuthViewModel(private val userDao: UserDao) : ViewModel() {
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser = _currentUser.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val user = userDao.getUserByEmail(email)
            val hashedPassword = SecurityUtils.hashPassword(password)
            if (user != null && user.passwordHash == hashedPassword) {
                _currentUser.value = user
                onSuccess()
            } else {
                _error.value = "Invalid email or password"
            }
            _isLoading.value = false
        }
    }

    fun register(email: String, password: String, fullName: String, role: UserRole, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val existing = userDao.getUserByEmail(email)
            if (existing == null) {
                val hashedPassword = SecurityUtils.hashPassword(password)
                val newUser = User(email, hashedPassword, fullName, role)
                userDao.insertUser(newUser)
                _currentUser.value = newUser
                onSuccess()
            } else {
                _error.value = "User already exists"
            }
            _isLoading.value = false
        }
    }

    fun resetPassword(email: String, newPassword: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val user = userDao.getUserByEmail(email)
            if (user != null) {
                val hashedPassword = SecurityUtils.hashPassword(newPassword)
                userDao.updateUser(user.copy(passwordHash = hashedPassword))
                onSuccess()
            } else {
                _error.value = "Account with this email not found"
            }
            _isLoading.value = false
        }
    }

    fun logout() {
        _currentUser.value = null
    }
}
