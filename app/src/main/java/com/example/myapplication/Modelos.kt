package com.example.myapplication

import com.google.firebase.Firebase
import com.google.firebase.database.database
import java.io.Serializable

// CLASE REPUESTO
// Cumple con tener: id, serie, descripción y stock.
data class Repuesto(
    val id: Int? = null,
    val serie: String? = null,
    val descripcion: String? = null,
    var stock: Int? = null
) : Serializable


fun crearNuevoRepuesto( id: Int? = null,
                        serie: String? = null,
                        descripcion: String? = null,
                        stock: Int? = null) {

    val database = Firebase.database.reference

    // Si el valor es null, le asignamos 0 o un texto vacío por defecto
    val repuesto = Repuesto(
        id ?: 0,
        serie ?: "",
        descripcion ?: "",
        stock ?: 0
    )

    // Esto creará una estructura:
    database.child("repuestos").push().setValue(repuesto)
        .addOnSuccessListener {
            // Se guardó correctamente
            println("Datos enviados con éxito")
        }
        .addOnFailureListener {
            // Error al guardar
            println("Error: ${it.message}")
        }
}
//-----------------------------------------

// CLASE SUCURSAL
// Cumple con tener: codigo, nombre, dirección y una lista de repuestos.
class Sucursal(
    val codigo: String? = null,
    val nombre: String? = null,
    val direccion: String? = null
) : Serializable {

    // ENCAPSULAMIENTO
    // La lista es privada para que nadie la modifique desde fuera sin permiso.
    private var listaRepuestos: MutableList<Repuesto> = mutableListOf()

    // 2. GETTER: Retorna una copia de lectura para que nadie la modifique desde fuera
    fun getListaRepuestos(): List<Repuesto> {
        return listaRepuestos.toList()
    }

    // 3. SETTER: Útil si quieres cargar una lista completa (ej: desde Firebase)
    fun setListaRepuestos(nuevaLista: List<Repuesto>) {
        this.listaRepuestos = nuevaLista.toMutableList()
    }

    // Metodo para agregar o sumar stock si ya existe
    fun agregarRepuesto(repuesto: Repuesto) {
        val existente = listaRepuestos.find { it.serie == repuesto.serie }
        if (existente != null) {
            // Usamos !! porque ya verificamos que 'existente' no es null,
            // y ?: 0 para el stock del nuevo repuesto.
            val stockActual = existente.stock ?: 0
            val stockNuevo = repuesto.stock ?: 0
            existente.stock = stockActual + stockNuevo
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


    fun descontarStock(serie: String, cantidad: Int): Boolean {
        val existente = listaRepuestos.find { it.serie == serie }
        if (existente != null) {
            val stockActual = existente.stock ?: 0 // Si es null, es 0
            if (stockActual >= cantidad) {
                existente.stock = stockActual - cantidad
                return true
            }
        }
        return false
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