package com.upb.practica_dosapis.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query


interface ExtinctApiService {
    @GET("animal/{cantidad}")
    suspend fun obtenerAnimales(
        @Path("cantidad") cantidad: Int
    ): AnimalesResponse
}

interface GeocodingApiService {
    @GET("search")
    suspend fun buscarLugar(
        @Query("name") nombre: String,
        @Query("count") cantidad: Int,
        @Query("language") idioma: String
    ): LugaresResponse
}