package com.example.myapplication

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database

class GestionSucursalViewModel : ViewModel() {

    var serie by mutableStateOf("")
    var cantidad by mutableStateOf("")
    var mensajeToast by mutableStateOf<String?>(null)

    // 1. ESTADO DE LA LISTA: Aquí se guardarán los datos que bajen de la nube
    var listaSucursales by mutableStateOf<List<Sucursal>>(emptyList())

    // 2. BLOQUE INIT: Se ejecuta automáticamente al cargar el ViewModel
    init {
        leerSucursalesEnTiempoReal()
        leerCatalogoBaseEnTiempoReal()
    }

    // 3. FUNCIÓN PARA LEER SUCURSALES
    fun leerSucursalesEnTiempoReal() {
        val database = Firebase.database.reference.child("sucursales")

        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val listaTemporal = mutableListOf<Sucursal>()

                for (hijo in snapshot.children) {
                    val dto = hijo.getValue(SucursalFirebase::class.java)

                    if (dto != null) {
                        val sucursalReal = Sucursal(
                            codigo = dto.codigo,
                            nombre = dto.nombre,
                            direccion = dto.direccion
                        )
                        // Pasamos los repuestos del DTO a la Sucursal
                        dto.repuestos.forEach { repuesto ->
                            sucursalReal.agregarRepuesto(repuesto)
                        }
                        listaTemporal.add(sucursalReal)
                    }
                }
                listaSucursales = listaTemporal
            }

            override fun onCancelled(error: DatabaseError) {
                mensajeToast = "Error al leer: ${error.message}"
            }
        })
    }

    // 4. NUEVA FUNCIÓN: LEER CATÁLOGO BASE (Repuestos maestros)
    fun leerCatalogoBaseEnTiempoReal() {
        // Asegúrate de tener una colección llamada "repuestos" en tu Firebase
        val database = Firebase.database.reference.child("repuestos")

        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // Limpiamos la lista local para no duplicar datos al actualizar
                Repositorio.catalogoRepuestos.clear()

                for (hijo in snapshot.children) {
                    // Aquí usamos la clase Repuesto directamente
                    val repuesto = hijo.getValue(Repuesto::class.java)
                    if (repuesto != null) {
                        Repositorio.catalogoRepuestos.add(repuesto)
                    }
                }
                // Opcional: println("Catálogo cargado: ${Repositorio.catalogoRepuestos.size}")
            }

            override fun onCancelled(error: DatabaseError) {
                mensajeToast = "Error al leer catálogo: ${error.message}"
            }
        })
    }

    // --- FUNCIÓN DE APOYO PARA FIREBASE (Privada) ---
    private fun persistirEnFirebase(sucursal: Sucursal) {
        val database = Firebase.database.reference

        val datosParaNube = SucursalFirebase(
            codigo = sucursal.codigo,
            nombre = sucursal.nombre,
            direccion = sucursal.direccion,
            repuestos = sucursal.getListaRepuestos()
        )

        database.child("sucursales")
            .child(sucursal.codigo ?: "ID_GENERICO")
            .setValue(datosParaNube)
            .addOnFailureListener {
                mensajeToast = "Error al sincronizar con la nube"
            }
    }

    // --- TUS FUNCIONES DE LÓGICA ---

    fun agregarStock(sucursal: Sucursal) {
        if (serie.isNotEmpty() && cantidad.isNotEmpty()) {
            // AHORA SÍ funcionará porque el catálogo ya se habrá descargado en el init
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
        persistirEnFirebase(sucursal)
        mensajeToast = "Repuesto eliminado"
    }

    fun crearNuevaSucursal(codigo: String, nombre: String, direccion: String) {
        if (codigo.isNotEmpty() && nombre.isNotEmpty()) {
            val nuevaSucursal = Sucursal(codigo, nombre, direccion)
            persistirEnFirebase(nuevaSucursal)
            mensajeToast = "¡Sucursal ${nombre} creada!"
        } else {
            mensajeToast = "Error: Faltan datos obligatorios"
        }
    }

    fun toastMostrado() {
        mensajeToast = null
    }
}