package com.upb.practica_dosapis.data

import com.upb.practica_dosapis.data.remote.AnimalDto
import com.upb.practica_dosapis.data.remote.LugarDto
import com.upb.practica_dosapis.model.AnimalExtinto
import com.upb.practica_dosapis.data.local.FavoritoEntity
import com.upb.practica_dosapis.model.Lugar
import com.upb.practica_dosapis.data.local.AnimalCacheEntity
import com.upb.practica_dosapis.data.local.LugarCacheEntity

fun AnimalDto.lugarParaBuscar(): String =
    location.substringAfterLast(',').trim()

private fun LugarDto.aLugar(): Lugar = Lugar(
    nombre = name,
    pais = country ?: countryCode ?: "País desconocido",
    poblacion = population?.let { "%,d habitantes".format(it) } ?: "Población desconocida",
    coordenadas = if (latitude != null && longitude != null)
        "%.2f°, %.2f°".format(latitude, longitude)
    else "Sin coordenadas"
)


fun AnimalDto.aAnimalExtinto(lugarDto: LugarDto?): AnimalExtinto = AnimalExtinto(
    nombreComun = commonName?.takeIf { it.isNotBlank() } ?: "Sin nombre común", //si no funca el link de foto, no lo wa buscar
    nombreCientifico = binomialName,
    ultimoRegistro = lastRecord,
    descripcion = shortDesc?.trim()?.takeIf { it.isNotBlank() } ?: "Sin descripción",
    imagenUrl = imageSrc.takeIf { it.startsWith("http") }
        ?.replace("/220px-", "/250px-"),
    lugarOriginal = location,
    lugar = lugarDto?.aLugar()
)

//Mapeadores de Room: modelo ↔ entidad.


/** GUARDAR: modelo → fila de la tabla. Se usa al tocar el corazón. */
fun AnimalExtinto.aEntidad(): FavoritoEntity = FavoritoEntity(
    nombreCientifico = nombreCientifico,
    nombreComun = nombreComun,
    ultimoRegistro = ultimoRegistro,
    descripcion = descripcion,
    imagenUrl = imagenUrl,
    lugarOriginal = lugarOriginal,
    lugarNombre = lugar?.nombre,              // si no hay lugar, las 4 columnas quedan null
    lugarPais = lugar?.pais,
    lugarPoblacion = lugar?.poblacion,
    lugarCoordenadas = lugar?.coordenadas
)

/** LEER: fila de la tabla → modelo. Se usa en la pantalla de favoritos. */
fun FavoritoEntity.aAnimalExtinto(): AnimalExtinto = AnimalExtinto(
    nombreComun = nombreComun,
    nombreCientifico = nombreCientifico,
    ultimoRegistro = ultimoRegistro,
    descripcion = descripcion,
    imagenUrl = imagenUrl,
    lugarOriginal = lugarOriginal,
    // Si no se guardó un lugar, lugarNombre es null y el modelo queda con lugar = null.
    lugar = lugarNombre?.let { nombre ->
        Lugar(
            nombre = nombre,
            pais = lugarPais.orEmpty(),
            poblacion = lugarPoblacion.orEmpty(),
            coordenadas = lugarCoordenadas.orEmpty()
        )
    }
)

// Mapeadores de la caché: DTO ↔ entidad.


// Animal de la API → fila de "animales_cache".
fun AnimalDto.aEntidadCache(): AnimalCacheEntity = AnimalCacheEntity(
    nombreCientifico = binomialName,
    nombreComun = commonName,
    lugar = location,
    wikiLink = wikiLink,
    imagenSrc = imageSrc,
    descripcion = shortDesc,
    ultimoRegistro = lastRecord
)

// Fila de "animales_cache" a animal con la forma de la API.
fun AnimalCacheEntity.aDto(): AnimalDto = AnimalDto(
    binomialName = nombreCientifico,
    commonName = nombreComun,
    location = lugar,
    wikiLink = wikiLink,
    imageSrc = imagenSrc,
    shortDesc = descripcion,
    lastRecord = ultimoRegistro
)

// Lugar de la API a fila de "lugares_cache".
fun LugarDto.aEntidadCache(consulta: String): LugarCacheEntity = LugarCacheEntity(
    consulta = consulta,
    nombre = name,
    latitud = latitude,
    longitud = longitude,
    poblacion = population,
    pais = country,
    codigoPais = countryCode
)

// Fila de "lugares_cache"a lugar con la forma de la API. */
fun LugarCacheEntity.aDto(): LugarDto = LugarDto(
    name = nombre,
    latitude = latitud,
    longitude = longitud,
    population = poblacion,
    country = pais,
    countryCode = codigoPais
)