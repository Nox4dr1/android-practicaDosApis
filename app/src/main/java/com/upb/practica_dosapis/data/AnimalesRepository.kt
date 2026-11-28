package com.upb.practica_dosapis.data

import com.upb.practica_dosapis.data.remote.AnimalDto
import com.upb.practica_dosapis.data.remote.ExtinctApiService
import com.upb.practica_dosapis.data.remote.GeocodingApiService
import com.upb.practica_dosapis.data.remote.LugarDto
import com.upb.practica_dosapis.data.remote.RetrofitClient
import com.upb.practica_dosapis.model.AnimalExtinto
import com.upb.practica_dosapis.util.Resultado
import java.io.IOException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException


class AnimalesRepository(
    private val extinctApi: ExtinctApiService = RetrofitClient.extinctApi,
    private val geocodingApi: GeocodingApiService = RetrofitClient.geocodingApi
) {
    private var todosLosAnimales: List<AnimalDto>? = null
    suspend fun obtenerAnimales(cantidad: Int): Resultado<List<AnimalExtinto>> = llamarApi {
        val animales = extinctApi.obtenerAnimales(cantidad).data
        animales.map { animal ->
            val lugar = buscarLugar(animal.lugarParaBuscar())
            animal.aAnimalExtinto(lugar)
        }
    }

    suspend fun buscarAnimales(texto: String): Resultado<List<AnimalExtinto>> = llamarApi {
        val todos = todosLosAnimales
            ?: extinctApi.obtenerAnimales(TOTAL_ANIMALES).data.also { todosLosAnimales = it }

        // Filtrar .
        val coincidencias = todos.filter { it.coincideCon(texto.trim()) }.take(MAX_RESULTADOS)

        coincidencias.map { animal ->
            animal.aAnimalExtinto(buscarLugar(animal.lugarParaBuscar()))
        }
    }

    /** ¿El texto aparece en alguno de los nombres o en el lugar? Sin importar mayúsculas. */
    private fun AnimalDto.coincideCon(texto: String): Boolean =
        commonName?.contains(texto, ignoreCase = true) == true ||
                binomialName.contains(texto, ignoreCase = true) ||
                location.contains(texto, ignoreCase = true)

    private suspend fun buscarLugar(nombre: String): LugarDto? =
        try {
            geocodingApi.buscarLugar(nombre = nombre, cantidad = 1, idioma = "es")
                .results?.firstOrNull()                                // la lista puede venir null o vacía
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

    private suspend fun <T> llamarApi(llamada: suspend () -> T): Resultado<T> =
        try {
            Resultado.Exito(llamada())
        } catch (e: CancellationException) {
            throw e                                                    // salir de la pantalla no es error
        } catch (e: HttpException) {
            Resultado.Error("El servidor respondió con un error (código ${e.code()}).")
        } catch (e: IOException) {
            Resultado.Error("No hay conexión a internet, o la API tardó demasiado. Inténtalo de nuevo.")
        } catch (e: Exception) {
            Resultado.Error("Ocurrió un error inesperado.")
        }
    private companion object {
        const val TOTAL_ANIMALES = 804      // la API acepta de 1 a 804
        const val MAX_RESULTADOS = 10       // para no hacer cientos de llamadas a la API 2
    }

}