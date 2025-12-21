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

        // --- CARGA DE DATOS BASE (CATÁLOGO) ---
        // Esto es necesario porque tu ViewModel valida que la serie exista aquí
        // antes de dejarte agregar stock a una sucursal de Firebase.
        if (Repositorio.catalogoRepuestos.isEmpty()) {
            Repositorio.catalogoRepuestos.add(Repuesto(null, "100", "Filtro de Aceite", 0))
            Repositorio.catalogoRepuestos.add(Repuesto(null, "200", "Pastillas de Freno", 0))
            Repositorio.catalogoRepuestos.add(Repuesto(null, "300", "Bujía Bosch", 0))
            Repositorio.catalogoRepuestos.add(Repuesto(null, "400", "Amortiguador Trasero", 0))
        }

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
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = stringResource(R.string.titulo_app),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(30.dp))

        // BOTÓN 1: Crear Repuesto Base (Catálogo)
        Button(
            onClick = {
                contexto.startActivity(Intent(contexto, CrearRepuestoActivity::class.java))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_crear_repuesto))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // BOTÓN 2: Crear Sucursal (Guarda en Firebase)
        Button(
            onClick = {
                contexto.startActivity(Intent(contexto, CrearSucursalActivity::class.java))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_crear_sucursal))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // BOTÓN 3: Gestionar Stock (Lee de Firebase)
        Button(
            onClick = {
                contexto.startActivity(Intent(contexto, SeleccionSucursalActivity::class.java))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_ingresar_stock))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // BOTÓN 4: Buscador (Lee de Firebase)
        Button(
            onClick = {
                contexto.startActivity(Intent(contexto, BuscarActivity::class.java))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_buscar_stock))
        }
    }
}