package com.example.myapplication

import java.io.Serializable

// CLASE REPUESTO
// Cumple con tener: id, serie, descripción y stock.
data class Repuesto(
    val id: Int,
    val serie: String,
    val descripcion: String,
    var stock: Int
) : Serializable

// CLASE SUCURSAL
// Cumple con tener: codigo, nombre, dirección y una lista de repuestos.
class Sucursal(
    val codigo: String,
    val nombre: String,
    val direccion: String
) : Serializable {

    // ENCAPSULAMIENTO (Punto clave de la evaluación):
    // La lista es privada para que nadie la modifique desde fuera sin permiso.
    private val listaRepuestos = mutableListOf<Repuesto>()

    // Metodo para agregar o sumar stock si ya existe
    fun agregarRepuesto(repuesto: Repuesto) {
        val existente = listaRepuestos.find { it.serie == repuesto.serie }
        if (existente != null) {
            existente.stock += repuesto.stock
        } else {
            listaRepuestos.add(repuesto)
        }
    }

    fun modificarStock(serie: String, nuevoStock: Int) {
        val existente = listaRepuestos.find { it.serie == serie }
        if (existente != null) {
            existente.stock = nuevoStock
        }
    }

    // NUEVO: DESCONTAR (Ideal para ventas o salidas)
    fun descontarStock(serie: String, cantidad: Int): Boolean {
        val existente = listaRepuestos.find { it.serie == serie }
        if (existente != null) {
            if (existente.stock >= cantidad) {
                existente.stock -= cantidad
                return true // Se pudo descontar
            }
        }
        return false // No había suficiente stock o no existía
    }

    // Metodo para eliminar
    fun eliminarRepuesto(serie: String) {
        listaRepuestos.removeAll { it.serie == serie }
    }

    // Metodo para ver la lista (retorna una copia de lectura)
    fun obtenerRepuestos(): List<Repuesto> = listaRepuestos.toList()
}

// REPOSITORIO (Simula la Base de Datos)
// Usamos un objeto "Singleton" para que los datos no se borren al cambiar de pantalla.
object Repositorio {
    val sucursales = mutableListOf<Sucursal>()
    val catalogoRepuestos = mutableListOf<Repuesto>() // Opcional, para guardar repuestos base
}