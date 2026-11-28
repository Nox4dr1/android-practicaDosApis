package com.upb.practica_dosapis.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query


interface ExtinctApiService {
    @GET("animal/{cantidad}")                          // la ruta, con el hueco entre llaves {}
    suspend fun obtenerAnimales(
        @Path("cantidad") cantidad: Int       // ¿Path o Query? ¿cómo se llama el hueco?
    ): AnimalesResponse                   // ¿qué clase envuelve la respuesta?
}

interface GeocodingApiService {
    @GET("search")
    suspend fun buscarLugar(
        @Query("name") nombre: String,
        @Query("count") cantidad: Int,
        @Query("language") idioma: String
    ): LugaresResponse
}