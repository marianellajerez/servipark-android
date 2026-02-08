package com.example.servipark.data.model

data class TipoVehiculo(
    val idTipoVehiculo: Int,
    val nombre: String,
    val activo: Boolean,
    val valorPorMinutoVigente: Double?
)

