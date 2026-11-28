package com.upb.practica_dosapis.data.remote

import com.google.gson.annotations.SerializedName


// GET https://extinct-api.herokuapp.com/api/v1/animal/3
data class AnimalesResponse(
    val data: List<AnimalDto>              // la lista viene dentro de "data"
)

data class AnimalDto(
    val binomialName: String,
    val commonName: String?,
    val location: String,
    val wikiLink: String?,
    val imageSrc: String,
    val shortDesc: String?,
    val lastRecord: String
)

// GET https://geocoding-api.open-meteo.com/v1/search?name=Mauritius&count=1&language=es
data class LugaresResponse(
    val results: List<LugarDto>?
)

data class LugarDto(
    val name: String,
    val latitude: Double?,
    val longitude: Double?,
    val population: Long?,
    val country: String?,
    @SerializedName("country_code") val countryCode: String?
)