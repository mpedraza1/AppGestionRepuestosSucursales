package com.example.myapplication

import java.io.Serializable

// --- CLASE REPUESTO ---
data class Repuesto(
    val id: Int? = null,
    val serie: String? = null,
    val descripcion: String? = null,
    var stock: Int? = null
) : Serializable

// --- CLASE SUCURSAL ---
class Sucursal(
    val codigo: String? = null,
    val nombre: String? = null,
    val direccion: String? = null
) : Serializable {

    // ENCAPSULAMIENTO: Lista privada
    private var listaRepuestos: MutableList<Repuesto> = mutableListOf()

    // GETTER: Para leer la lista (usado por el DTO de Firebase y el Buscador)
    fun getListaRepuestos(): List<Repuesto> {
        return listaRepuestos.toList()
    }

    // SETTER: Para cargar la lista completa si fuera necesario
    fun setListaRepuestos(nuevaLista: List<Repuesto>) {
        this.listaRepuestos = nuevaLista.toMutableList()
    }

    // LÓGICA DE NEGOCIO

    // Agregar o sumar stock
    fun agregarRepuesto(repuesto: Repuesto) {
        val existente = listaRepuestos.find { it.serie == repuesto.serie }
        if (existente != null) {
            val stockActual = existente.stock ?: 0
            val stockNuevo = repuesto.stock ?: 0
            existente.stock = stockActual + stockNuevo
        } else {
            listaRepuestos.add(repuesto)
        }
    }

    // Corregir stock manualmente
    fun modificarStock(serie: String, nuevoStock: Int) {
        val existente = listaRepuestos.find { it.serie == serie }
        if (existente != null) {
            existente.stock = nuevoStock
        }
    }

    // Eliminar repuesto de la lista
    fun eliminarRepuesto(serie: String) {
        listaRepuestos.removeAll { it.serie == serie }
    }
}

// --- REPOSITORIO (Catálogo Base) ---
object Repositorio {
    val catalogoRepuestos = mutableListOf<Repuesto>()
}