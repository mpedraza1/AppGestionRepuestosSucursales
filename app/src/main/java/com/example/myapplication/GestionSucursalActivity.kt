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
// IMPORTANTE: Esta es la librería que da problemas si no se hace el Sync del Gradle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.res.stringResource

class GestionSucursalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Recuperamos el objeto serializable (tu requerimiento del profesor)
        val sucursalSerializada = intent.getSerializableExtra("SUCURSAL_EXTRA") as? Sucursal

        // Buscamos la referencia real en el repositorio
        val sucursalReal = Repositorio.sucursales.find { it.codigo == sucursalSerializada?.codigo }

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                if (sucursalReal != null) {
                    // Llamamos a la pantalla. La magia del viewModel ocurre dentro.
                    PantallaGestion(sucursalReal)
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text("Error: No se pudo cargar la sucursal.")
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaGestion(
    sucursal: Sucursal,
    // Aquí se inyecta el ViewModel automáticamente
    viewModel: GestionSucursalViewModel = viewModel()
) {
    val contexto = LocalContext.current

    // Observamos los mensajes del ViewModel
    if (viewModel.mensajeToast != null) {
        Toast.makeText(contexto, viewModel.mensajeToast, Toast.LENGTH_SHORT).show()
        viewModel.toastMostrado()
    }

    Column(modifier = Modifier.padding(50.dp)) {
        Text(
            text = "${stringResource(R.string.lbl_sucursal)} ${sucursal.nombre}",
            style = MaterialTheme.typography.headlineSmall
        )

        TextField(
            value = viewModel.serie,
            onValueChange = { viewModel.serie = it },
            label = { Text(stringResource(R.string.lbl_serie)) }
        )

        TextField(
            value = viewModel.cantidad,
            onValueChange = { viewModel.cantidad = it },
            label = { Text(stringResource(R.string.lbl_cantidad)) }
        )

        Row(modifier = Modifier.padding(top = 16.dp)) {
            Button(onClick = { viewModel.agregarStock(sucursal) }) { Text(stringResource(R.string.btn_agregar)) }
            Spacer(modifier = Modifier.width(8.dp))
            // Botón CORREGIR / ACTUALIZAR
            Button(onClick = {
                viewModel.actualizarStockManual(sucursal) }) { Text("Modificar") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { viewModel.eliminarStock(sucursal) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Text(stringResource(R.string.btn_eliminar))
            }
        }
    }
}