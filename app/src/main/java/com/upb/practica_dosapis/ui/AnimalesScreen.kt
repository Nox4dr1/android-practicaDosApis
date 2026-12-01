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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.text.input.ImeAction
import com.upb.practica_dosapis.model.AnimalExtinto
import androidx.compose.ui.platform.LocalContext
import android.util.Log
import coil.request.ImageRequest
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.graphics.Color


/** Pantalla principal. */
@Composable
fun AnimalesScreen(
    onVerFavoritos: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AnimalesViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    val error = estado.error

    Column(modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Animales extintos y dónde vivían",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onVerFavoritos) {
                Icon(Icons.Filled.Favorite, contentDescription = "Ver mis favoritos", tint = Color(0xFFE53935))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = estado.textoBusqueda,
                onValueChange = { viewModel.cambiarTexto(it) },
                placeholder = { Text("Ej. dodo, pigeon, Mauritius") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.buscar() }),
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { viewModel.buscar() }, modifier = Modifier.padding(start = 8.dp)) {
                Text("Buscar")
            }
        }

        when {
            estado.cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            error != null -> Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(error, color = MaterialTheme.colorScheme.error)
                Button(onClick = { viewModel.buscar() }, modifier = Modifier.padding(top = 12.dp)) {
                    Text("Reintentar")
                }
            }
            estado.animales.isEmpty() -> Text(
                "No se encontraron animales para «${estado.busquedaHecha}».",
                modifier = Modifier.padding(top = 24.dp)
            )
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(estado.animales) { animal ->
                    TarjetaAnimal(
                        animal = animal,
                        esFavorito = animal.nombreCientifico in estado.favoritosClaves,   // dato de Room
                        onFavoritoClick = { viewModel.alternarFavorito(animal) }          // aviso al ViewModel
                    )
                }
            }
        }
    }
}
/** Una tarjeta. No sabe de Room: recibe si es favorito y avisa cuando se toca el corazón. */
@Composable
fun TarjetaAnimal(
    animal: AnimalExtinto,
    esFavorito: Boolean,
    onFavoritoClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            // para api 1
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (animal.imagenUrl != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(animal.imagenUrl)
                            .addHeader("User-Agent", AGENTE_USUARIO)
                            .crossfade(true)
                            .build(),
                        contentDescription = animal.nombreComun,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(80.dp),
                        onError = { falla ->
                            Log.e("ImagenAnimal", "No cargó ${animal.imagenUrl} → ${falla.result.throwable}")
                        }
                    )
                } else {
                    Box(
                        Modifier.size(80.dp).background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) { Text("Sin imagen", style = MaterialTheme.typography.labelSmall) }
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(animal.nombreComun, style = MaterialTheme.typography.titleMedium)
                    Text(animal.nombreCientifico, fontStyle = FontStyle.Italic)
                    Text("Último registro: ${animal.ultimoRegistro}", style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = onFavoritoClick) {
                    Icon(
                        imageVector = if (esFavorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (esFavorito) "Quitar de favoritos" else "Agregar a favoritos",
                        tint = if (esFavorito) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                Text("📍 ${animal.lugarOriginal}", style = MaterialTheme.typography.titleSmall)
                Text("Sin datos del lugar", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}


private const val AGENTE_USUARIO = "PracticaDosApis/1.0 (app de estudiante, UPB Bolivia)"