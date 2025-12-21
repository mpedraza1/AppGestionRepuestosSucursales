package com.example.myapplication // Tu paquete

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
// Importación clave para conectar con Firebase
import androidx.lifecycle.viewmodel.compose.viewModel

class SeleccionSucursalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PantallaSeleccion()
        }
    }
}

@Composable
fun PantallaSeleccion() {
    val contexto = LocalContext.current
    // 1. Instanciamos el ViewModel (esto dispara la carga desde Firebase)
    val viewModel: GestionSucursalViewModel = viewModel()

    Column(modifier = Modifier.padding(40.dp)) {
        Text(text = "Seleccione una Sucursal", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Si la lista está vacía, mostramos carga o aviso
        if (viewModel.listaSucursales.isEmpty()) {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            Text("Cargando sucursales de la nube...")
        } else {
            // 3. Usamos la lista del ViewModel (Firebase) en lugar del Repositorio
            LazyColumn {
                items(viewModel.listaSucursales) { sucursal ->
                    Button(
                        onClick = {
                            val intent = Intent(contexto, GestionSucursalActivity::class.java)
                            // Pasamos el objeto seleccionado a la siguiente pantalla
                            intent.putExtra("SUCURSAL_EXTRA", sucursal)
                            contexto.startActivity(intent)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(text = sucursal.nombre ?: "Sin nombre")
                    }
                }
            }
        }
    }
}