package com.upb.practica_dosapis.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.practica_dosapis.data.FavoritosRepository
import com.upb.practica_dosapis.data.local.AnimalesDatabase
import com.upb.practica_dosapis.model.AnimalExtinto
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Estado de la pantalla de favoritos. */
data class FavoritosUiState(
    val favoritos: List<AnimalExtinto> = emptyList(),
    val cargando: Boolean = true
)

/** Lee los favoritos de Room. No hay red: por eso esta pantalla funciona sin internet. */
class FavoritosViewModel(application: Application) : AndroidViewModel(application) {

    private val favoritosRepositorio =
        FavoritosRepository(AnimalesDatabase.obtener(application).favoritoDao())

    // UNA sola fuente (Room): no hace falta combine, solo transformarla con map.
    val uiState: StateFlow<FavoritosUiState> = favoritosRepositorio.observarFavoritos()
        .map { lista -> FavoritosUiState(favoritos = lista, cargando = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritosUiState()
        )

    fun quitar(animal: AnimalExtinto) {
        viewModelScope.launch { favoritosRepositorio.quitar(animal.nombreCientifico) }
    }
}