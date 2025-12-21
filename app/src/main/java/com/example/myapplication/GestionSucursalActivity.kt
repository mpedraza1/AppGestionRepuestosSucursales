package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

class GestionSucursalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Recuperamos la sucursal que nos mandó la pantalla anterior
        val sucursalIntent = intent.getSerializableExtra("SUCURSAL_EXTRA") as? Sucursal

        setContent {
            // 2. Iniciamos el ViewModel para tener acceso a las funciones de guardar
            val viewModel: GestionSucursalViewModel = viewModel()

            // 3. Buscamos la versión "viva" de la sucursal en la lista de Firebase
            // Esto asegura que si editamos algo, se actualice en la lista general
            val sucursalViva = viewModel.listaSucursales.find { it.codigo == sucursalIntent?.codigo }

            // Si todavía no carga la lista de Firebase, usamos la del Intent temporalmente
            val sucursalParaMostrar = sucursalViva ?: sucursalIntent

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                if (sucursalParaMostrar != null) {
                    PantallaGestion(sucursalParaMostrar, viewModel)
                } else {
                    Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text("Error: No se seleccionó ninguna sucursal.")
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaGestion(
    sucursal: Sucursal,
    viewModel: GestionSucursalViewModel
) {
    val contexto = LocalContext.current

    // Listener para los mensajes (ej: "Stock Agregado")
    if (viewModel.mensajeToast != null) {
        Toast.makeText(contexto, viewModel.mensajeToast, Toast.LENGTH_SHORT).show()
        viewModel.toastMostrado()
    }

    Column(
        modifier = Modifier
            .padding(40.dp)
            .verticalScroll(rememberScrollState()) // Scroll por si el teclado tapa botones
    ) {
        Text(
            text = "Gestionando: ${sucursal.nombre}",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Campos de Texto vinculados al ViewModel
        OutlinedTextField(
            value = viewModel.serie,
            onValueChange = { viewModel.serie = it },
            label = { Text("Serie del Repuesto") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = viewModel.cantidad,
            onValueChange = { viewModel.cantidad = it },
            label = { Text("Cantidad") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Botones de Acción
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = { viewModel.agregarStock(sucursal) }) {
                Text("Agregar")
            }

            OutlinedButton(onClick = { viewModel.actualizarStockManual(sucursal) }) {
                Text("Modificar")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { viewModel.eliminarStock(sucursal) },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Eliminar Repuesto")
        }
    }
}