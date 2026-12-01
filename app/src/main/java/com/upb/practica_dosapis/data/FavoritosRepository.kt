package com.upb.practica_dosapis.data


import com.upb.practica_dosapis.data.local.FavoritoDao
import com.upb.practica_dosapis.model.AnimalExtinto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

//Acceso a los favoritos guardados en Room. habla  con la base de datos.
class FavoritosRepository(private val dao: FavoritoDao) {

    //** La lista de favoritos, ya convertida a modelos. Se actualiza sola cuando la tabla cambia.
    fun observarFavoritos(): Flow<List<AnimalExtinto>> =
        dao.observarFavoritos().map { entidades -> entidades.map { it.aAnimalExtinto() } }

    // para saber si cada corazón va lleno o vacío.
    fun observarClaves(): Flow<Set<String>> =
        dao.observarClavesFavoritos().map { claves -> claves.toSet() }

    //Guardar: convierte el modelo en fila y lo inserta.
    suspend fun agregar(animal: AnimalExtinto) = dao.insertar(animal.aEntidad())

    // Quitar
    suspend fun quitar(nombreCientifico: String) = dao.eliminar(nombreCientifico)
}