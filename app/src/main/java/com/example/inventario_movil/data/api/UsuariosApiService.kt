package com.example.inventario_movil.data.api

import com.example.inventario_movil.data.model.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

data class LoginRequest(
    val usuarioOCorreo: String,
    val clave: String
)

/**
 * Interfaz Retrofit para el microservicio Spring Boot + MySQL de Usuarios y Autenticación (ms-usuarios, puerto 8081).
 */
interface UsuariosApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<Usuario>

    @GET("usuarios")
    suspend fun obtenerUsuarios(): Response<List<Usuario>>

    @POST("usuarios")
    suspend fun crearUsuario(@Body usuario: Usuario): Response<Usuario>

    @DELETE("usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: String): Response<Void>

    companion object {
        // Microservicio Spring Boot + MySQL de Usuarios desplegado en Railway Cloud (HTTPS)
        const val BASE_URL = "https://ms-usuarios-production-0397ba84.up.railway.app/api/v1/"
    }
}
