package com.example.finanziass

import androidx.lifecycle.ViewModel

data class Meta(
    val nombre: String,
    val monto: Int,
    var progreso: Int = 0
)

class MetasViewModel : ViewModel() {
    val listaMetas = mutableListOf<Meta>()
}
