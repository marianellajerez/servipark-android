package com.example.servipark.data.network

import com.example.servipark.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Autenticación
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    // Tipos de vehículo
    @GET("tipos-vehiculo")
    suspend fun getTiposVehiculo(@Header("Authorization") token: String): Response<List<TipoVehiculo>>

    // Tickets
    @POST("tickets/ingreso")
    suspend fun registrarIngreso(
        @Header("Authorization") token: String,
        @Body request: IngresoRequest
    ): Response<TicketResponse>

    @PUT("tickets/salida")
    suspend fun registrarSalida(
        @Header("Authorization") token: String,
        @Body request: SalidaRequest
    ): Response<TicketResponse>
}

