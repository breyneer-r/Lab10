package com.example.lab10.view

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.lab10.data.SerieApiService
import com.example.lab10.data.SerieModel
import kotlinx.coroutines.delay

// ----------------------------------------------------
// 1. FUNCIÓN DE LISTADO (CORREGIDA)
// ----------------------------------------------------
@Composable
fun ContenidoSeriesListado(navController: NavHostController, servicio: SerieApiService) {
    // 💡 CORRECCIÓN: Usar mutableStateOf con List<T> para manejo de estado limpio.
    var listaSeries by remember { mutableStateOf<List<SerieModel>>(emptyList()) }

    LaunchedEffect(Unit) {
        try {
            val listado = servicio.selectSeries()

            // 💡 CORRECCIÓN: Asignar la lista completa de una vez.
            listaSeries = listado
            Log.d("API_DEBUG", "Series cargadas correctamente: ${listaSeries.size}")

        } catch (e: Exception) {
            // Si hay un error (como HTTP 400), lo capturamos aquí
            Log.e("CRUD_ERROR", "Error al cargar series: ${e.message}", e)
        }
    }

    LazyColumn (

    ){
        item {
            Row (
                modifier = Modifier.fillParentMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ID",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.1f)
                )
                Text(
                    text = "SERIE",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.7f)
                )
                Text(
                    text = "Accion",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.2f)
                )
            }
        }

        items(listaSeries) { item ->
            Row(
                modifier = Modifier.padding(start=8.dp).fillParentMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "${item.id}", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier=Modifier.weight(0.1f))
                Text(text = item.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier=Modifier.weight(0.6f))
                IconButton(
                    onClick = {
                        navController.navigate("serieVer/${item.id}")
                        Log.e("SERIE-VER","ID = ${item.id}")
                    },
                    Modifier.weight(0.1f)
                ) {
                    Icon(imageVector = Icons.Outlined.Edit, contentDescription = "Ver", modifier=Modifier.align(Alignment.CenterVertically))
                }
                IconButton(
                    onClick = {
                        navController.navigate("serieDel/${item.id}")
                        Log.e("SERIE-DEL","ID = ${item.id}")
                    },
                    Modifier.weight(0.1f)
                ) {
                    Icon(imageVector = Icons.Outlined.Delete, contentDescription = "Ver", modifier=Modifier.align(Alignment.CenterVertically))
                }
            }
        }
    }
}

// ----------------------------------------------------
// 2. FUNCIÓN DE EDICIÓN (CORREGIDA PARA EVITAR CRASH)
// ----------------------------------------------------
@Composable
fun ContenidoSerieEditar(navController: NavHostController, servicio: SerieApiService, pid: Int = 0 ) {
    var id by remember { mutableStateOf<Int>(pid) }
    var name by remember { mutableStateOf<String?>("") }
    var release_date by remember { mutableStateOf<String?>("") }
    var rating by remember { mutableStateOf<String?>("") }
    var category by remember { mutableStateOf<String?>("") }
    var grabar by remember { mutableStateOf(false) }

    if (id != 0) {
        LaunchedEffect(Unit) {
            val objSerie = servicio.selectSerie(id.toString())
            delay(100)
            name = objSerie.body()?.name
            release_date = objSerie.body()?.release_date

            // 💡 Corrección de rating: si es nulo, usar 0.toString()
            rating = objSerie.body()?.rating?.toString() ?: "0"
            category = objSerie.body()?.category
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ){
        TextField(
            value = id.toString(),
            onValueChange = { },
            label = { Text("ID (solo lectura)") },
            readOnly = true,
            singleLine = true
        )
        TextField(
            // 💡 CORRECCIÓN: Usar '?: ""' para evitar el crash (NPE) si el valor es nulo.
            value = name ?: "",
            onValueChange = { name = it },
            label = { Text("Name: ") },
            singleLine = true
        )
        TextField(
            value = release_date ?: "", // 💡 CORRECCIÓN
            onValueChange = { release_date = it },
            label = { Text("Release Date:") },
            singleLine = true
        )
        TextField(
            value = rating ?: "", // 💡 CORRECCIÓN
            onValueChange = { rating = it },
            label = { Text("Rating:") },
            singleLine = true
        )
        TextField(
            value = category ?: "", // 💡 CORRECCIÓN
            onValueChange = { category = it },
            label = { Text("Category:") },
            singleLine = true
        )
        Button(
            onClick = {
                grabar = true
            }
        ) {
            Text("Grabar", fontSize=16.sp)
        }
    }

    if (grabar) {
        // 💡 CORRECCIÓN: Usar el operador Elvis para garantizar que no sean nulos al crear el objeto.
        val objSerie = SerieModel(
            id = id,
            name = name!!, // Asumimos que el usuario ya ingresó algo
            release_date = release_date ?: "", // Si es nulo, envía ""
            rating = rating?.toIntOrNull() ?: 0, // Si es nulo o no es número, envía 0
            category = category ?: "" // Si es nulo, envía ""
        )
        LaunchedEffect(Unit) {
            if (id == 0)
                servicio.insertSerie(objSerie)
            else
                servicio.updateSerie(id.toString(), objSerie)
        }
        grabar = false
        navController.navigate("series")
    }
}

// ----------------------------------------------------
// 3. FUNCIÓN DE ELIMINACIÓN (Mantiene la estructura)
// ----------------------------------------------------
@Composable
fun ContenidoSerieEliminar(navController: NavHostController, servicio: SerieApiService, id: Int) {
    var showDialog by remember { mutableStateOf(true) }
    var borrar by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(text = "Confirmar Eliminación") },
            text = {  Text("¿Está seguro de eliminar la Serie?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDialog = false
                        borrar = true
                    } ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                Button( onClick = {
                    showDialog = false
                    navController.navigate("series") // Navega solo si el usuario cancela
                } ) {
                    Text("Cancelar")
                }
            }
        )
    }
    if (borrar) {
        LaunchedEffect(Unit) {
            try {
                servicio.deleteSerie(id.toString())
            } catch (e: Exception) {
                Log.e("CRUD_ERROR", "Error al eliminar: ${e.message}", e)
            }
            borrar = false
            navController.navigate("series")
        }
    }
}