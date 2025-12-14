package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource

class SeleccionSucursalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val contexto = LocalContext.current
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Seleccione una Sucursal", style = MaterialTheme.typography.titleLarge)

                // Lista de sucursales existentes
                LazyColumn {
                    items(Repositorio.sucursales) { sucursal ->
                        Button(
                            onClick = {
                                val intent = Intent(contexto, GestionSucursalActivity::class.java)
                                // CUMPLIMOS CON EL REQUISITO DEL PROFESOR:
                                // Enviamos el objeto completo implementando Serializable
                                intent.putExtra("SUCURSAL_EXTRA", sucursal)
                                contexto.startActivity(intent)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(sucursal.nombre)
                        }
                    }
                }
            }
        }
    }
}