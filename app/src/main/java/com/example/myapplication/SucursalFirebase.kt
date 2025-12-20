package com.example.myapplication

import java.io.Serializable

// Esta debe ser la ÚNICA definición en el archivo
data class SucursalFirebase(
    val codigo: String? = null,
    val nombre: String? = null,
    val direccion: String? = null,
    val repuestos: List<Repuesto> = listOf()
) : Serializable