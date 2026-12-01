package com.upb.practica_dosapis.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/** Pantalla "Mis favoritos": todo sale de Room, así que funciona sin internet. */
@Composable
fun FavoritosScreen(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritosViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()

    Column(modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onVolver) { Text("← Volver") }
            Text("Mis favoritos (${estado.favoritos.size})", style = MaterialTheme.typography.headlineSmall)
        }

        when {
            estado.cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            estado.favoritos.isEmpty() -> Text(
                "Aún no tienes favoritos. Toca el corazón de un animal para guardarlo.",
                modifier = Modifier.padding(top = 24.dp)
            )
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(estado.favoritos) { animal ->
                    TarjetaAnimal(                               // la MISMA tarjeta de la lista principal
                        animal = animal,
                        esFavorito = true,                       // aquí todos son favoritos
                        onFavoritoClick = { viewModel.quitar(animal) }
                    )
                }
            }
        }
    }
}