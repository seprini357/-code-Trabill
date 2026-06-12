package com.example.trabill.ui.auth

import androidx.lifecycle.*
import com.example.trabill.data.model.User
import com.example.trabill.repository.AuthRepository
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _authState = MutableLiveData<Boolean>()
    val authState: LiveData<Boolean> = _authState

    fun signUp(user: User) {
        viewModelScope.launch {
            val result = repository.signUp(user)
            _authState.value = result
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            val user = repository.login(email, password)
            _authState.value = (user != null)
        }
    }
}