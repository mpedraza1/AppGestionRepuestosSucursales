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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp

class BuscarActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PantallaBuscar() }
    }
}

@Composable
fun PantallaBuscar() {
    var query by remember { mutableStateOf("") }
    var resultadoTexto by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(50.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Buscador de Stock", style = MaterialTheme.typography.titleLarge)

        TextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Ingrese serie o nombre") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                // LÓGICA DE BÚSQUEDA
                val sb = StringBuilder()
                // Recorremos TODAS las sucursales
                for (suc in Repositorio.sucursales) {
                    // Filtramos los repuestos de esa sucursal
                    val encontrados = suc.obtenerRepuestos().filter { repuesto ->
                        // Truco: (variable ?: "") convierte null en texto vacío para poder buscar

                        val serieSegura = repuesto.serie ?: ""
                        val descripcionSegura = repuesto.descripcion ?: ""
                        val busqueda = query.trim()

                        serieSegura.contains(busqueda, ignoreCase = true) ||
                                descripcionSegura.contains(busqueda, ignoreCase = true)
                    }

                    if (encontrados.isNotEmpty()) {
                        sb.append("📍 ${suc.nombre}:\n")
                        encontrados.forEach { r ->
                            sb.append("   - ${r.descripcion} (Serie: ${r.serie}) --> Stock: ${r.stock}\n")
                        }
                        sb.append("\n")
                    }
                }
                resultadoTexto = if (sb.isEmpty()) "No encontrado" else sb.toString()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) { Text("Buscar") }

        Text(resultadoTexto,
            style = MaterialTheme.typography.bodyLarge, // Usa la configuración estándar del tema
            modifier = Modifier.padding(top = 16.dp))
    }
}