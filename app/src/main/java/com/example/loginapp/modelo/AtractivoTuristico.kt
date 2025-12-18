package com.example.loginapp.modelo

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// Añadimos @Parcelize y la interfaz Parcelable
@Parcelize
data class AtractivoTuristico(
    val id: Int,
    val nombre: String,
    val tipo: String,
    val descripcion: String,
    val direccion: String,
    val latitud: Double,
    val longitud: Double,
    val imagenResourceId: Int = 0, // Cambio aquí
    val horarioApertura: String? = null,
    val precioEntrada: Double? = null
) : Parcelable