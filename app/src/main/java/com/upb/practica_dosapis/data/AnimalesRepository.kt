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
import com.upb.practica_dosapis.data.local.AnimalCacheDao
import com.upb.practica_dosapis.data.local.LugarCacheDao


// Coordina las 2 APIs y la caché de Room (offline-first)
class AnimalesRepository(
    private val animalCacheDao: AnimalCacheDao,
    private val lugarCacheDao: LugarCacheDao,
    private val extinctApi: ExtinctApiService = RetrofitClient.extinctApi,
    private val geocodingApi: GeocodingApiService = RetrofitClient.geocodingApi
) {
    /** Lista inicial: N animales al azar, tomados de la caché. */
    suspend fun obtenerAnimales(cantidad: Int): Resultado<List<AnimalExtinto>> = llamarApi {
        obtenerTodos().shuffled().take(cantidad).map { animal ->
            animal.aAnimalExtinto(buscarLugar(animal.lugarParaBuscar()))
        }
    }

    /** Busca por nombre o lugar en los 804 animales de la caché. */
    suspend fun buscarAnimales(texto: String): Resultado<List<AnimalExtinto>> = llamarApi {
        val coincidencias = obtenerTodos().filter { it.coincideCon(texto.trim()) }.take(MAX_RESULTADOS)
        coincidencias.map { animal ->
            animal.aAnimalExtinto(buscarLugar(animal.lugarParaBuscar()))
        }
    }

    private suspend fun obtenerTodos(): List<AnimalDto> {
        if (animalCacheDao.contar() == 0) {
            val descargados = extinctApi.obtenerAnimales(TOTAL_ANIMALES).data   // API: solo para LLENAR
            animalCacheDao.insertarTodos(descargados.map { it.aEntidadCache() })
        }
        return animalCacheDao.obtenerTodos().map { it.aDto() }                  // se LEE siempre de Room
    }


    /** ¿El texto aparece en alguno de los nombres o en el lugar? Sin importar mayúsculas. */
    private fun AnimalDto.coincideCon(texto: String): Boolean =
        commonName?.contains(texto, ignoreCase = true) == true ||
                binomialName.contains(texto, ignoreCase = true) ||
                location.contains(texto, ignoreCase = true)

    private suspend fun buscarLugar(nombre: String): LugarDto? {
        lugarCacheDao.buscar(nombre)?.let { guardado -> return guardado.aDto() }

        return try {
            geocodingApi.buscarLugar(nombre = nombre, cantidad = 1, idioma = "es")
                .results?.firstOrNull()
                ?.also { lugar -> lugarCacheDao.insertar(lugar.aEntidadCache(consulta = nombre)) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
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