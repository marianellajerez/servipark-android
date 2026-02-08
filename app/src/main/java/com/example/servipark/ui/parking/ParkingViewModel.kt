package com.example.servipark.ui.parking

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servipark.data.model.TicketResponse
import com.example.servipark.data.model.TipoVehiculo
import com.example.servipark.data.repository.ParkingRepository
import kotlinx.coroutines.launch

class ParkingViewModel : ViewModel() {

    private val repository = ParkingRepository()

    private val _tiposVehiculo = MutableLiveData<List<TipoVehiculo>>()
    val tiposVehiculo: LiveData<List<TipoVehiculo>> = _tiposVehiculo

    private val _ingresoState = MutableLiveData<ParkingState>()
    val ingresoState: LiveData<ParkingState> = _ingresoState

    private val _salidaState = MutableLiveData<ParkingState>()
    val salidaState: LiveData<ParkingState> = _salidaState

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun cargarTiposVehiculo(token: String) {
        viewModelScope.launch {
            val result = repository.getTiposVehiculo(token)
            result.onSuccess { tipos ->
                _tiposVehiculo.value = tipos
            }.onFailure { exception ->
                _error.value = exception.message
            }
        }
    }

    fun registrarIngreso(token: String, placa: String, idTipoVehiculo: Int) {
        if (placa.isBlank()) {
            _ingresoState.value = ParkingState.Error("Por favor ingrese la placa")
            return
        }

        _ingresoState.value = ParkingState.Loading

        viewModelScope.launch {
            val result = repository.registrarIngreso(token, placa.uppercase(), idTipoVehiculo)
            result.onSuccess { ticket ->
                _ingresoState.value = ParkingState.Success(ticket)
            }.onFailure { exception ->
                _ingresoState.value = ParkingState.Error(exception.message ?: "Error al registrar ingreso")
            }
        }
    }

    fun registrarSalida(token: String, placa: String) {
        if (placa.isBlank()) {
            _salidaState.value = ParkingState.Error("Por favor ingrese la placa")
            return
        }

        _salidaState.value = ParkingState.Loading

        viewModelScope.launch {
            val result = repository.registrarSalida(token, placa.uppercase())
            result.onSuccess { ticket ->
                _salidaState.value = ParkingState.Success(ticket)
            }.onFailure { exception ->
                _salidaState.value = ParkingState.Error(exception.message ?: "Error al registrar salida")
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun clearIngresoState() {
        _ingresoState.value = ParkingState.Idle
    }

    fun clearSalidaState() {
        _salidaState.value = ParkingState.Idle
    }
}

sealed class ParkingState {
    object Idle : ParkingState()
    object Loading : ParkingState()
    data class Success(val ticket: TicketResponse) : ParkingState()
    data class Error(val message: String) : ParkingState()
}

