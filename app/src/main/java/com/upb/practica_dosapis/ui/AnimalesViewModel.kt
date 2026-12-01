package com.upb.practica_dosapis.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.practica_dosapis.data.AnimalesRepository
import com.upb.practica_dosapis.data.FavoritosRepository
import com.upb.practica_dosapis.data.local.AnimalesDatabase
import com.upb.practica_dosapis.model.AnimalExtinto
import com.upb.practica_dosapis.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnimalesUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val animales: List<AnimalExtinto> = emptyList(),
    val textoBusqueda: String = "",
    val busquedaHecha: String? = null,
    val favoritosClaves: Set<String> = emptySet()               // NUEVO: viene de Room
)

// Junta dos fuentes: el estado de la API (animales, carga, error) y los favoritos de Room.
//AndroidViewModel: necesita el contexto de la app para abrir la base de datos.

class AnimalesViewModel(application: Application) : AndroidViewModel(application) {

    private val baseDeDatos = AnimalesDatabase.obtener(application)
    private val repositorio = AnimalesRepository(baseDeDatos.animalCacheDao(), baseDeDatos.lugarCacheDao())
    private val favoritosRepositorio = FavoritosRepository(baseDeDatos.favoritoDao())

    // Fuente 1: viene de la API (privado: solo este ViewModel lo modifica).
    private val _estadoApi = MutableStateFlow(AnimalesUiState())

    //  estado de la API + claves de favoritos que emite Room.
    val uiState: StateFlow<AnimalesUiState> = combine(
        _estadoApi,                  // API
        favoritosRepositorio.observarClaves()  //Room
    ) { estadoApi, claves ->
        estadoApi.copy(favoritosClaves = claves)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnimalesUiState()
    )

    init {
        cargar()
    }

    fun cambiarTexto(texto: String) {
        _estadoApi.update { it.copy(textoBusqueda = texto) }
    }

    fun cargar() {
        _estadoApi.update { it.copy(busquedaHecha = null) }
        ejecutar { repositorio.obtenerAnimales(CANTIDAD) }
    }

    fun buscar() {
        val texto = _estadoApi.value.textoBusqueda.trim()
        if (texto.isBlank()) {
            cargar()
            return
        }
        _estadoApi.update { it.copy(busquedaHecha = texto) }
        ejecutar { repositorio.buscarAnimales(texto) }
    }

    //si ya era favorito lo quita; si no, lo guarda.
    fun alternarFavorito(animal: AnimalExtinto) {
        val esFavorito = animal.nombreCientifico in uiState.value.favoritosClaves
        viewModelScope.launch {
            if (esFavorito) favoritosRepositorio.quitar(animal.nombreCientifico)
            else favoritosRepositorio.agregar(animal)
        }
    }

    private fun ejecutar(llamada: suspend () -> Resultado<List<AnimalExtinto>>) {
        _estadoApi.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val resultado = llamada()) {
                is Resultado.Exito -> _estadoApi.update { it.copy(cargando = false, animales = resultado.datos) }
                is Resultado.Error -> _estadoApi.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
    }

    private companion object {
        const val CANTIDAD = 5
    }
}