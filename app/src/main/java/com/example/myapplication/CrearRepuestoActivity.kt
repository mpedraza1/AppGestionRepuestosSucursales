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


class CrearRepuestoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FormularioRepuesto { finish() }
        }
    }
}

@Composable
fun FormularioRepuesto(alGuardar: () -> Unit) {
    var serie by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    val contexto = LocalContext.current

    Column(modifier = Modifier.padding(50.dp)) {
        Text("Nuevo Repuesto", style = MaterialTheme.typography.titleLarge)

        TextField(value = serie, onValueChange = { serie = it }, label = { Text("Serie") })
        Spacer(modifier = Modifier.height(8.dp))
        TextField(value = desc, onValueChange = { desc = it }, label = { Text("Descripción") })
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            // Guardamos en una lista catálogo general (opcional pero recomendada)
            val nuevo = Repuesto(0, serie, desc, 0)
            Repositorio.catalogoRepuestos.add(nuevo)

            Toast.makeText(contexto, "Repuesto creado", Toast.LENGTH_SHORT).show()
            alGuardar()
        }) {
            Text("Guardar")
        }
    }
}