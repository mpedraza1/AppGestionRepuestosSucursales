package com.example.myapplication

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.compose.ui.res.stringResource

class GestionSucursalViewModel : ViewModel() {

    // ESTADO: Las variables ya no usan 'remember', viven en el ViewModel
    var serie by mutableStateOf("")
    var cantidad by mutableStateOf("")

    // ESTADO PARA MENSAJES (Toasts)
    var mensajeToast by mutableStateOf<String?>(null)

    // LÓGICA: La función ya no recibe contextos, solo datos puros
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

                // Modificamos el modelo
                sucursal.agregarRepuesto(nuevoRepuesto)

                // Actualizamos estado para la UI
                mensajeToast = "Stock agregado: ${repuestoOriginal.descripcion}"
                serie = ""    // Limpiamos campos
                cantidad = ""
            } else {
                mensajeToast = "Error: La serie no existe en el catálogo"
            }
        } else {
            mensajeToast = "Complete todos los campos"
        }
    }

    // Función para corregir manualmente el stock
    fun actualizarStockManual(sucursal: Sucursal) {
        if (serie.isNotEmpty() && cantidad.isNotEmpty()) {
            val cant = cantidad.toIntOrNull() ?: 0

            // Llamamos al nuevo método de la clase Sucursal
            sucursal.modificarStock(serie, cant)

            mensajeToast = "Stock corregido a $cant unidades"
            // Limpiamos campos
            serie = ""
            cantidad = ""
        } else {
            mensajeToast = "Ingrese serie y cantidad nueva"
        }
    }
    fun eliminarStock(sucursal: Sucursal) {
        sucursal.eliminarRepuesto(serie)
        mensajeToast = "Repuesto eliminado"
    }

    // Función para limpiar el mensaje después de mostrarlo
    fun toastMostrado() {
        mensajeToast = null
    }
}