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
import androidx.compose.ui.res.stringResource

class CrearSucursalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FormularioSucursal { finish() } // finish() cierra la pantalla al guardar
        }
    }
}

@Composable
fun FormularioSucursal(alGuardar: () -> Unit) {
    // Variables de estado para guardar lo que escribe el usuario
    var codigo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    val contexto = LocalContext.current

    Column(modifier = Modifier.padding(50.dp)) {
        Text("Nueva Sucursal", style = MaterialTheme.typography.titleLarge)

        TextField(value = codigo, onValueChange = { codigo = it }, label = { Text("Código") })
        Spacer(modifier = Modifier.height(8.dp))
        TextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") })
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = direccion,
            onValueChange = { direccion = it },
            label = { Text("Dirección") })
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            // CREAMOS EL OBJETO Y LO GUARDAMOS EN EL REPOSITORIO
            val nueva = Sucursal(codigo, nombre, direccion)
            Repositorio.sucursales.add(nueva)

            Toast.makeText(contexto, "Sucursal Guardada", Toast.LENGTH_SHORT).show()
            alGuardar()
        }) {
            Text("Guardar")
        }
    }
}