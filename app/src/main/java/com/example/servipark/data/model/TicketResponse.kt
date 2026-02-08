package com.example.servipark.data.model

data class TicketResponse(
    val idTicket: Int,
    val fechaIngreso: String,
    val fechaSalida: String?,
    val valorTotal: Double?,
    val idUsuario: Int,
    val emailUsuario: String,
    val idVehiculo: Int,
    val placaVehiculo: String,
    val tipoVehiculo: String,
    val idTarifa: Int,
    val valorPorMinutoTarifa: Double
)
