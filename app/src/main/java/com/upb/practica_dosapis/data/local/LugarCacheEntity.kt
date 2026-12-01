package com.upb.practica_dosapis.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

//lugares_cache": cada lugar ya consultado en Open-Meteo.

@Entity(tableName = "lugares_cache")
data class LugarCacheEntity(
    @PrimaryKey val consulta: String,
    val nombre: String,
    val latitud: Double?,
    val longitud: Double?,
    val poblacion: Long?,
    val pais: String?,
    val codigoPais: String?
)