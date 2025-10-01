package com.example.finanziass

data class Movimiento(
    val id: Long = System.currentTimeMillis(),
    val monto: Double,
    val desc: String,
    val fecha: String // ej: "2025-10-01 13:25"
)
