package com.example.oursour.network

import com.example.oursour.model.Ingrediente
import com.example.oursour.model.Pedido
import com.example.oursour.model.Producto
import com.example.oursour.model.Receta
import com.example.oursour.model.Usuario
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class ItemPedidoRequest(val productoId: Int, val cantidad: Int)
data class PedidoRequest(val usuarioId: Int, val items: List<ItemPedidoRequest>)

interface ApiService {

    // ----- Usuarios -----
    @POST("api/usuarios/login")
    suspend fun login(@Body credenciales: Map<String, String>): Usuario

    @POST("api/usuarios/registro")
    suspend fun registrarUsuario(@Body usuario: Usuario): Usuario

    @GET("api/usuarios")
    suspend fun usuarios(): List<Usuario>

    @PUT("api/usuarios/{id}")
    suspend fun actualizarUsuario(@Path("id") id: Int, @Body usuario: Usuario): Usuario

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Int)

    // ----- Productos -----
    @GET("api/productos")
    suspend fun productos(): List<Producto>

    @POST("api/productos")
    suspend fun crearProducto(@Body producto: Producto): Producto

    @PUT("api/productos/{id}")
    suspend fun actualizarProducto(@Path("id") id: Int, @Body producto: Producto): Producto

    @DELETE("api/productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Int)

    // ----- Ingredientes -----
    @GET("api/ingredientes")
    suspend fun ingredientes(): List<Ingrediente>

    @POST("api/ingredientes")
    suspend fun crearIngrediente(@Body ingrediente: Ingrediente): Ingrediente

    @PUT("api/ingredientes/{id}")
    suspend fun actualizarIngrediente(@Path("id") id: Int, @Body ingrediente: Ingrediente): Ingrediente

    @DELETE("api/ingredientes/{id}")
    suspend fun eliminarIngrediente(@Path("id") id: Int)

    // ----- Recetas -----
    @GET("api/recetas")
    suspend fun recetas(): List<Receta>

    @POST("api/recetas")
    suspend fun crearReceta(@Body receta: Receta): Receta

    @PUT("api/recetas/{id}")
    suspend fun actualizarReceta(@Path("id") id: Int, @Body receta: Receta): Receta

    @DELETE("api/recetas/{id}")
    suspend fun eliminarReceta(@Path("id") id: Int)

    @POST("api/recetas/{id}/busqueda")
    suspend fun registrarBusqueda(@Path("id") id: Int): Receta

    // ----- Pedidos -----
    @GET("api/pedidos")
    suspend fun pedidos(): List<Pedido>

    @POST("api/pedidos")
    suspend fun crearPedido(@Body request: PedidoRequest): Pedido

    @PUT("api/pedidos/{id}/estado")
    suspend fun cambiarEstadoPedido(@Path("id") id: Int, @Query("nuevoEstado") estado: String): Pedido

    @DELETE("api/pedidos/{id}")
    suspend fun eliminarPedido(@Path("id") id: Int)
}

object ApiClient {
    // 10.0.2.2 es el "localhost" de tu PC visto desde el emulador de Android
    const val BASE_URL = "http:/localhost:8080/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}