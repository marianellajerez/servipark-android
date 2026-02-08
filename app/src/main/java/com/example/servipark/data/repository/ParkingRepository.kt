package com.example.servipark.data.repository

import com.example.servipark.data.model.*
import com.example.servipark.data.network.RetrofitClient

class ParkingRepository {

    private val apiService = RetrofitClient.apiService

    suspend fun login(correo: String, contrasena: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(correo, contrasena))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error de autenticación: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTiposVehiculo(token: String): Result<List<TipoVehiculo>> {
        return try {
            val response = apiService.getTiposVehiculo(token)
            if (response.isSuccessful && response.body() != null) {
                // Filtrar solo los tipos activos
                val tiposActivos = response.body()!!.filter { it.activo }
                Result.success(tiposActivos)
            } else {
                Result.failure(Exception("Error al obtener tipos de vehículo: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registrarIngreso(token: String, placa: String, idTipoVehiculo: Int): Result<TicketResponse> {
        return try {
            val response = apiService.registrarIngreso(token, IngresoRequest(placa, idTipoVehiculo))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al registrar ingreso: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registrarSalida(token: String, placa: String): Result<TicketResponse> {
        return try {
            val response = apiService.registrarSalida(token, SalidaRequest(placa))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al registrar salida: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

