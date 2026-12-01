package com.upb.practica_dosapis.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "animales_cache": copia de los 804 animales de la Extinct API.

@Entity(tableName = "animales_cache")
data class AnimalCacheEntity(
    @PrimaryKey val nombreCientifico: String,
    val nombreComun: String?,
    val lugar: String,
    val wikiLink: String?,
    val imagenSrc: String,
    val descripcion: String?,
    val ultimoRegistro: String
)