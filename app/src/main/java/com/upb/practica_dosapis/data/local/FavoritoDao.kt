package com.upb.practica_dosapis.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// Operaciones permitidas sobre la tabla "favoritos"
@Dao
interface FavoritoDao {

    // LEER todos, el más reciente primero. Para la pantalla "Mis favoritos".
    @Query("SELECT * FROM favoritos ORDER BY agregadoEn DESC")
    fun observarFavoritos(): Flow<List<FavoritoEntity>>

    // LEER solo las claves.
    @Query("SELECT nombreCientifico FROM favoritos")
    fun observarClavesFavoritos(): Flow<List<String>>

    //INSERT.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(favorito: FavoritoEntity)

    //  DELETE
    @Query("DELETE FROM favoritos WHERE nombreCientifico = :nombreCientifico")
    suspend fun eliminar(nombreCientifico: String)
}