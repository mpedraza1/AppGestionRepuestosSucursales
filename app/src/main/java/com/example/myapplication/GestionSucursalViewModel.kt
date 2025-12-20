package com.example.myapplication

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.database.database

class GestionSucursalViewModel : ViewModel() {

    var serie by mutableStateOf("")
    var cantidad by mutableStateOf("")
    var mensajeToast by mutableStateOf<String?>(null)

    // --- FUNCIÓN DE APOYO PARA FIREBASE (Privada para el ViewModel) ---
    private fun persistirEnFirebase(sucursal: Sucursal) {
        val database = Firebase.database.reference

        // Creamos el DTO usando el getter para respetar el encapsulamiento
        val datosParaNube = SucursalFirebase(
            codigo = sucursal.codigo,
            nombre = sucursal.nombre,
            direccion = sucursal.direccion,
            repuestos = sucursal.getListaRepuestos() // Usamos el getter de la clase Sucursal
        )

        database.child("sucursales")
            .child(sucursal.codigo ?: "ID_GENERICO")
            .setValue(datosParaNube)
            .addOnFailureListener {
                mensajeToast = "Error al sincronizar con la nube"
            }
    }

    // --- TUS FUNCIONES ACTUALIZADAS CON GUARDADO ---

    fun agregarStock(sucursal: Sucursal) {
        if (serie.isNotEmpty() && cantidad.isNotEmpty()) {
            val repuestoOriginal = Repositorio.catalogoRepuestos.find { it.serie == serie }

            if (repuestoOriginal != null) {
                val cant = cantidad.toIntOrNull() ?: 0
                val nuevoRepuesto = Repuesto(
                    id = repuestoOriginal.id,
                    serie = repuestoOriginal.serie,
                    descripcion = repuestoOriginal.descripcion,
                    stock = cant
                )

                sucursal.agregarRepuesto(nuevoRepuesto)

                // --- NUEVO: Guardar en Firebase ---
                persistirEnFirebase(sucursal)

                mensajeToast = "Stock agregado: ${repuestoOriginal.descripcion}"
                serie = ""
                cantidad = ""
            } else {
                mensajeToast = "Error: La serie no existe en el catálogo"
            }
        } else {
            mensajeToast = "Complete todos los campos"
        }
    }

    fun actualizarStockManual(sucursal: Sucursal) {
        if (serie.isNotEmpty() && cantidad.isNotEmpty()) {
            val cant = cantidad.toIntOrNull() ?: 0
            sucursal.modificarStock(serie, cant)

            // --- NUEVO: Guardar en Firebase ---
            persistirEnFirebase(sucursal)

            mensajeToast = "Stock corregido a $cant unidades"
            serie = ""
            cantidad = ""
        } else {
            mensajeToast = "Ingrese serie y cantidad nueva"
        }
    }

    fun eliminarStock(sucursal: Sucursal) {
        sucursal.eliminarRepuesto(serie)

        // --- NUEVO: Guardar en Firebase ---
        persistirEnFirebase(sucursal)

        mensajeToast = "Repuesto eliminado"
    }

    fun toastMostrado() {
        mensajeToast = null
    }
}