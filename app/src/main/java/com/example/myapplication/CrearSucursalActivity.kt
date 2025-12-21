package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel // Importante

class CrearSucursalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PantallaCrearSucursal()
        }
    }
}

@Composable
fun PantallaCrearSucursal() {
    val contexto = LocalContext.current
    // 1. Instanciamos el ViewModel
    val viewModel: GestionSucursalViewModel = viewModel()

    // Variables del formulario
    var codigo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }

    // Observamos los mensajes del ViewModel (Toast)
    if (viewModel.mensajeToast != null) {
        Toast.makeText(contexto, viewModel.mensajeToast, Toast.LENGTH_SHORT).show()
        // Opcional: Cerrar la actividad si fue exitoso
        if (viewModel.mensajeToast!!.contains("creada")) {
            // (contexto as? Activity)?.finish() // Descomenta si quieres cerrar al guardar
        }
        viewModel.toastMostrado()
    }

    Column(modifier = Modifier.padding(40.dp)) {
        Text("Nueva Sucursal", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = codigo,
            onValueChange = { codigo = it },
            label = { Text("Código (ej: S01)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre Sucursal") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = direccion,
            onValueChange = { direccion = it },
            label = { Text("Dirección") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                // 2. AQUÍ ESTÁ EL CAMBIO CLAVE:
                // En vez de guardar en Repositorio, llamamos al ViewModel
                viewModel.crearNuevaSucursal(codigo, nombre, direccion)

                // Limpiamos los campos
                codigo = ""
                nombre = ""
                direccion = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar en Firebase")
        }
    }
}