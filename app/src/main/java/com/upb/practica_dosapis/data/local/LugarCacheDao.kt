package com.upb.practica_dosapis.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/** Operaciones sobre la caché de lugares. */
@Dao
interface LugarCacheDao {

    /** ¿Ya se preguntó por este lugar? Devuelve null si no está guardado. */
    @Query("SELECT * FROM lugares_cache WHERE consulta = :consulta")
    suspend fun buscar(consulta: String): LugarCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(lugar: LugarCacheEntity)
}