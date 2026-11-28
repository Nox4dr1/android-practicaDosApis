package com.upb.practica_dosapis.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upb.practica_dosapis.data.AnimalesRepository
import com.upb.practica_dosapis.model.AnimalExtinto
import com.upb.practica_dosapis.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnimalesUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val animales: List<AnimalExtinto> = emptyList()
)

class AnimalesViewModel(
    private val repositorio: AnimalesRepository = AnimalesRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnimalesUiState())
    val uiState: StateFlow<AnimalesUiState> = _uiState.asStateFlow()
    init {
        cargar()
    }

    fun cargar() {
        _uiState.update { it.copy(cargando = true, error = null) }

        viewModelScope.launch {
            when (val resultado = repositorio.obtenerAnimales(CANTIDAD)) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(cargando = false, animales = resultado.datos)
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(cargando = false, error = resultado.mensaje)
                }
            }
        }
    }

    private companion object {
        const val CANTIDAD = 5
    }
}