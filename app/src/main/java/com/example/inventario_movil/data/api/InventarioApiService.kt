package com.example.inventario_movil.data.api

import com.example.inventario_movil.data.model.Categoria
import com.example.inventario_movil.data.model.MovimientoInventario
import com.example.inventario_movil.data.model.Producto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Interfaz Retrofit para el microservicio Spring Boot + MySQL de Inventario (ms-inventario, puerto 8080).
 * Expone CRUD completo sobre Productos, Categorías y Movimientos.
 */
interface InventarioApiService {

    @GET("productos")
    suspend fun obtenerProductos(): Response<List<Producto>>

    @GET("productos/{sku}")
    suspend fun obtenerProductoPorSku(@Path("sku") sku: String): Response<Producto>

    @POST("productos")
    suspend fun agregarProducto(@Body producto: Producto): Response<Producto>

    @PUT("productos/{sku}")
    suspend fun actualizarProducto(
        @Path("sku") sku: String,
        @Body producto: Producto
    ): Response<Producto>

    @DELETE("productos/{sku}")
    suspend fun eliminarProducto(@Path("sku") sku: String): Response<Void>

    @GET("categorias")
    suspend fun obtenerCategorias(): Response<List<Categoria>>

    @POST("categorias")
    suspend fun crearCategoria(@Body categoria: Categoria): Response<Categoria>

    @GET("movimientos")
    suspend fun obtenerMovimientos(): Response<List<MovimientoInventario>>

    @POST("movimientos")
    suspend fun registrarMovimiento(@Body movimiento: MovimientoInventario): Response<MovimientoInventario>

    companion object {
        // Microservicio Spring Boot + MySQL desplegado en Railway Cloud (HTTPS)
        const val BASE_URL = "https://inventariomovil-production.up.railway.app/api/v1/"
    }
}
