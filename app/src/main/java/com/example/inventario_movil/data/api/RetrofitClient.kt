package com.example.inventario_movil.data.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton que instancia los clientes Retrofit para:
 * 1. Microservicio propio ms-inventario (Spring Boot + MySQL, puerto 8080)
 * 2. Microservicio propio ms-usuarios (Spring Boot + MySQL, puerto 8081)
 * 3. API externa pública mindicador.cl (indicadores en CLP)
 */
object RetrofitClient {

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val apiService: InventarioApiService by lazy {
        Retrofit.Builder()
            .baseUrl(InventarioApiService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(InventarioApiService::class.java)
    }

    val usuariosApiService: UsuariosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(UsuariosApiService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UsuariosApiService::class.java)
    }

    val indicadoresApiService: IndicadoresApiService by lazy {
        Retrofit.Builder()
            .baseUrl(IndicadoresApiService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(IndicadoresApiService::class.java)
    }
}
