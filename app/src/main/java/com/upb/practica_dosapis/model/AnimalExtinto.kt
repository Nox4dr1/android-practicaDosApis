package com.upb.practica_dosapis.model


data class AnimalExtinto(
    val nombreComun: String,
    val nombreCientifico: String,
    val ultimoRegistro: String,
    val descripcion: String,
    val imagenUrl: String?,
    val lugarOriginal: String,
    val lugar: Lugar?
)

/** Datos del lugar ya listos para mostrar (vienen de la API 2). */
data class Lugar(
    val nombre: String,
    val pais: String,
    val poblacion: String,
    val coordenadas: String
)