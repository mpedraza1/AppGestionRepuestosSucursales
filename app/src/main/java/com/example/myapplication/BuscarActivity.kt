package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel // Asegúrate de tener esta importación

class BuscarActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PantallaBuscar() }
    }
}

@Composable
fun PantallaBuscar() {
    // 1. Instanciamos el ViewModel que creamos con la lógica de Firebase
    val viewModel: GestionSucursalViewModel = viewModel()

    var query by remember { mutableStateOf("") }
    var resultadoTexto by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(40.dp) // Reducido un poco para mejor visibilidad
            .verticalScroll(rememberScrollState())
    ) {
        Text("Buscador de Stock", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Ingrese serie o nombre") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val sb = StringBuilder()

                // 2. CAMBIO CLAVE: Ahora recorremos la lista del ViewModel (Firebase)
                // Usamos la lista que ya se está llenando en el 'init' del ViewModel
                for (suc in viewModel.listaSucursales) {

                    val encontrados = suc.getListaRepuestos().filter { repuesto ->
                        val serieSegura = repuesto.serie ?: ""
                        val descripcionSegura = repuesto.descripcion ?: ""
                        val busqueda = query.trim()

                        // Evitamos errores si la búsqueda está vacía
                        if (busqueda.isEmpty()) false
                        else serieSegura.contains(busqueda, ignoreCase = true) ||
                                descripcionSegura.contains(busqueda, ignoreCase = true)
                    }

                    if (encontrados.isNotEmpty()) {
                        sb.append("📍 ${suc.nombre ?: "Sucursal sin nombre"}:\n")
                        encontrados.forEach { r ->
                            sb.append("   • ${r.descripcion} (ID: ${r.serie}) → Stock: ${r.stock ?: 0}\n")
                        }
                        sb.append("\n")
                    }
                }
                resultadoTexto = if (sb.isEmpty()) "No se encontraron coincidencias en la nube." else sb.toString()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text("Buscar en todas las sucursales")
        }

        // 3. Mostrar el mensaje de error del ViewModel si existe (por ejemplo, fallo de internet)
        viewModel.mensajeToast?.let { error ->
            Text("Aviso: $error", color = MaterialTheme.colorScheme.error)
            // Podrías llamar a viewModel.toastMostrado() aquí si usas Toasts
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Text(
                resultadoTexto,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}