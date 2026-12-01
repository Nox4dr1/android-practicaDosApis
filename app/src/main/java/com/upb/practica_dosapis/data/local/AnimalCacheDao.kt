package com.upb.practica_dosapis.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/** Operaciones sobre la caché de animales. */
@Dao
interface AnimalCacheDao {

    /** Todos los animales guardados (para la lista inicial y el buscador). */
    @Query("SELECT * FROM animales_cache")
    suspend fun obtenerTodos(): List<AnimalCacheEntity>

    /** Cuántos hay guardados: si es 0, hay que descargarlos de la API. */
    @Query("SELECT COUNT(*) FROM animales_cache")
    suspend fun contar(): Int

    /** Guarda la descarga completa. Una sola llamada = una sola transacción: se guarda toda o nada. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(animales: List<AnimalCacheEntity>)
}