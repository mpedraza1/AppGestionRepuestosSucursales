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
// --- IMPORTACIONES NECESARIAS PARA FIREBASE ---
import com.google.firebase.Firebase
import com.google.firebase.database.database

class CrearRepuestoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Pasamos 'finish' para cerrar la actividad solo cuando se guarde exitosamente
            FormularioRepuesto { finish() }
        }
    }
}

@Composable
fun FormularioRepuesto(alGuardar: () -> Unit) {
    var serie by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    // Estado para deshabilitar el botón mientras guarda (evita doble click)
    var guardando by remember { mutableStateOf(false) }

    val contexto = LocalContext.current

    Column(modifier = Modifier.padding(40.dp)) {
        Text("Nuevo Repuesto (Catálogo Base)", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = serie,
            onValueChange = { serie = it },
            label = { Text("Serie (Ej: 100)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = desc,
            onValueChange = { desc = it },
            label = { Text("Descripción (Ej: Bujía)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            enabled = !guardando, // Se deshabilita si está guardando
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (serie.isNotEmpty() && desc.isNotEmpty()) {
                    guardando = true

                    // 1. Referencia a la base de datos
                    val database = Firebase.database.reference.child("repuestos")

                    // 2. Creamos el objeto (stock inicial 0 porque es el catálogo base)
                    val nuevoRepuesto = Repuesto(
                        id = null, // Opcional
                        serie = serie,
                        descripcion = desc,
                        stock = 0
                    )

                    // 3. Guardamos en Firebase usando push() para generar ID único
                    database.push().setValue(nuevoRepuesto)
                        .addOnSuccessListener {
                            Toast.makeText(contexto, "¡Repuesto creado en la Nube!", Toast.LENGTH_SHORT).show()

                            // (Opcional) También actualizamos local por si acaso,
                            // aunque el Listener del ViewModel debería hacerlo solo.
                            Repositorio.catalogoRepuestos.add(nuevoRepuesto)

                            alGuardar() // Cerramos la pantalla
                        }
                        .addOnFailureListener {
                            guardando = false
                            Toast.makeText(contexto, "Error: ${it.message}", Toast.LENGTH_LONG).show()
                        }
                } else {
                    Toast.makeText(contexto, "Complete todos los campos", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            if (guardando) {
                Text("Guardando...")
            } else {
                Text("Guardar en Firebase")
            }
        }
    }
}