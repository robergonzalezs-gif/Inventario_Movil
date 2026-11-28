package com.example.inventario_movil.data.api

import com.example.inventario_movil.data.model.MindicadorResponse
import retrofit2.Response
import retrofit2.http.GET

/**
 * Cliente Retrofit independiente para consumir la API externa pública mindicador.cl
 * (indicadores económicos chilenos en pesos chilenos CLP: UF, UTM, IPC),
 * desacoplado de los microservicios propios para no interferir con ellos.
 */
interface IndicadoresApiService {

    @GET("api")
    suspend fun obtenerIndicadoresClp(): Response<MindicadorResponse>

    companion object {
        const val BASE_URL = "https://mindicador.cl/"
    }
}
