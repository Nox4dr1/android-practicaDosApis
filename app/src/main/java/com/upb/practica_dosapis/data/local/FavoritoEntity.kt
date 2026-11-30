package com.upb.practica_dosapis.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

//para guardar fav sin internet
@Entity(tableName = "favoritos")
data class FavoritoEntity(
    // El nombre binomial es clave primaria.
    @PrimaryKey val nombreCientifico: String,
    val nombreComun: String,
    val ultimoRegistro: String,
    val descripcion: String,
    val imagenUrl: String?,
    val lugarOriginal: String,

    // Datos del lugar
    val lugarNombre: String?,
    val lugarPais: String?,
    val lugarPoblacion: String?,
    val lugarCoordenadas: String?,

    // fecha en que agregó para ordenar de reciente a antiguio
    val agregadoEn: Long = System.currentTimeMillis()
)