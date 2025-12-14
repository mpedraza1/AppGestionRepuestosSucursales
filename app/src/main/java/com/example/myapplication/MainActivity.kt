package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PantallaInicio()
        }
    }
}

@Composable
fun PantallaInicio() {
    val contexto = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Usamos stringResource para el título
        Text(
            text = stringResource(R.string.titulo_app),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        // BOTÓN 1
        Button(onClick = {
            contexto.startActivity(Intent(contexto, CrearRepuestoActivity::class.java))
        }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.btn_crear_repuesto))
        }

        // BOTÓN 2
        Button(onClick = {
            contexto.startActivity(Intent(contexto, CrearSucursalActivity::class.java))
        }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.btn_crear_sucursal))
        }

        // BOTÓN 3
        Button(onClick = {
            contexto.startActivity(Intent(contexto, SeleccionSucursalActivity::class.java))
        }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.btn_ingresar_stock))
        }

        // BOTÓN 4
        Button(onClick = {
            contexto.startActivity(Intent(contexto, BuscarActivity::class.java))
        }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.btn_buscar_stock))
        }
    }
}