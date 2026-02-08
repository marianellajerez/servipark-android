package com.example.servipark.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servipark.data.repository.ParkingRepository
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val repository = ParkingRepository()

    private val _loginState = MutableLiveData<LoginState>()
    val loginState: LiveData<LoginState> = _loginState

    fun login(correo: String, contrasena: String) {
        if (correo.isBlank() || contrasena.isBlank()) {
            _loginState.value = LoginState.Error("Por favor complete todos los campos")
            return
        }

        _loginState.value = LoginState.Loading

        viewModelScope.launch {
            val result = repository.login(correo, contrasena)
            result.onSuccess { response ->
                _loginState.value = LoginState.Success(response.token, correo)
            }.onFailure { exception ->
                _loginState.value = LoginState.Error(exception.message ?: "Error desconocido")
            }
        }
    }
}

sealed class LoginState {
    object Loading : LoginState()
    data class Success(val token: String, val email: String) : LoginState()
    data class Error(val message: String) : LoginState()
}

