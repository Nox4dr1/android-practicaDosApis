package com.upb.practica_dosapis.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val URL_EXTINCT = "https://extinct-api.herokuapp.com/api/v1/"
    private const val URL_GEOCODING = "https://geocoding-api.open-meteo.com/v1/"

    private val clienteHttp: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    private fun crearRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val extinctApi: ExtinctApiService by lazy {
        crearRetrofit(URL_EXTINCT).create(ExtinctApiService::class.java)
    }

    val geocodingApi: GeocodingApiService by lazy {
        crearRetrofit(URL_GEOCODING).create(GeocodingApiService::class.java)
    }
}