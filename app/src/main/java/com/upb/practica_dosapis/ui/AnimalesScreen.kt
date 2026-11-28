package com.upb.practica_dosapis.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.upb.practica_dosapis.model.AnimalExtinto

/** Pantalla principal. */
@Composable
fun AnimalesScreen(modifier: Modifier = Modifier, viewModel: AnimalesViewModel = viewModel()) {
    val estado by viewModel.uiState.collectAsState()      // se suscribe: si el estado cambia, se redibuja
    val error = estado.error

    when {
        estado.cargando -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()                    // 1. esperando
        }
        error != null -> Column(                           // 2. salió mal
            modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(error, color = MaterialTheme.colorScheme.error)
            Button(onClick = { viewModel.cargar() }, modifier = Modifier.padding(top = 12.dp)) {
                Text("Reintentar")                         // solo AVISA al ViewModel
            }
        }
        else -> LazyColumn(                                // 3. salió bien
            modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Animales extintos y dónde vivían", style = MaterialTheme.typography.headlineSmall) }
            items(estado.animales) { animal -> TarjetaAnimal(animal) }
        }
    }
}
/** Una tarjeta: arriba los datos del animal y abajo los del lugar. */
@Composable
private fun TarjetaAnimal(animal: AnimalExtinto) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {

            // para api 1
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (animal.imagenUrl != null) {
                    AsyncImage(
                        model = animal.imagenUrl,
                        contentDescription = animal.nombreComun,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(80.dp)
                    )
                } else {
                    Box(                                   // tu idea de la pregunta 8: un cuadro "Sin imagen"
                        Modifier.size(80.dp).background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) { Text("Sin imagen", style = MaterialTheme.typography.labelSmall) }
                }
                Column(Modifier.padding(start = 12.dp)) {
                    Text(animal.nombreComun, style = MaterialTheme.typography.titleMedium)
                    Text(animal.nombreCientifico, fontStyle = FontStyle.Italic)
                    Text("Último registro: ${animal.ultimoRegistro}", style = MaterialTheme.typography.bodySmall)
                }
            }
            Text(animal.descripcion, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))

            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            // Api2, para pasar cruce de info
            val lugar = animal.lugar
            if (lugar != null) {
                Text("📍 ${lugar.nombre} · ${lugar.pais}", style = MaterialTheme.typography.titleSmall)
                Text(lugar.poblacion, style = MaterialTheme.typography.bodySmall)
                Text("Coordenadas: ${lugar.coordenadas}", style = MaterialTheme.typography.bodySmall)
            } else {
                Text("📍 ${animal.lugarOriginal}", style = MaterialTheme.typography.titleSmall)  // tu idea de la pregunta 9
                Text("Sin datos del lugar", style = MaterialTheme.typography.bodySmall)
            }
            Spacer8()
        }
    }
}

@Composable
private fun Spacer8() = Box(Modifier.height(0.dp))