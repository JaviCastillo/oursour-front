package com.example.oursour.repository

import androidx.room.withTransaction
import com.example.oursour.database.AppDatabase
import com.example.oursour.model.Ingrediente
import com.example.oursour.model.ItemCarrito
import com.example.oursour.model.Pedido
import com.example.oursour.model.Producto
import com.example.oursour.model.Receta
import com.example.oursour.model.Usuario
import com.example.oursour.network.ApiClient
import com.example.oursour.network.ItemPedidoRequest
import com.example.oursour.network.PedidoRequest
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException

/**
 * El backend (Spring + MySQL) es la fuente de verdad.
 * Room es la copia local: la interfaz siempre lee de Room.
 */
class OurSourRepository(private val db: AppDatabase) {

    private val api = ApiClient.api
    private val sync = db.syncDao()
    private val productoDao = db.productoDao()
    private val recetaDao = db.recetaDao()
    private val pedidoDao = db.pedidoDao()
    private val ingredienteDao = db.ingredienteDao()
    private val usuarioDao = db.usuarioDao()

    val productos: Flow<List<Producto>> = productoDao.observarTodos()
    val recetas: Flow<List<Receta>> = recetaDao.observarTodas()
    val ingredientes: Flow<List<Ingrediente>> = ingredienteDao.observarTodos()
    val usuarios: Flow<List<Usuario>> = usuarioDao.obtenerTodos()
    val pedidos: Flow<List<Pedido>> = pedidoDao.obtenerTodos()
    val recetasMasBuscadas: Flow<List<Receta>> = recetaDao.observarMasBuscadas()
    val totalBusquedas: Flow<Int> = recetaDao.observarTotalBusquedas()
    val totalPedidos: Flow<Int> = pedidoDao.observarCantidad()
    val categoriasIngredientes: Flow<Map<String, List<String>>> = ingredienteDao.observarCategorias()

    // ---------- Sincronización backend -> Room ----------
    suspend fun sincronizarProductos() {
        val lista = api.productos()
        db.withTransaction { sync.borrarProductos(); sync.guardarProductos(lista) }
    }

    suspend fun sincronizarIngredientes() {
        val lista = api.ingredientes()
        db.withTransaction { sync.borrarIngredientes(); sync.guardarIngredientes(lista) }
    }

    suspend fun sincronizarRecetas() {
        val lista = api.recetas()
        db.withTransaction { sync.borrarRecetas(); sync.guardarRecetas(lista) }
    }

    suspend fun sincronizarUsuarios() {
        val lista = api.usuarios()
        db.withTransaction { sync.borrarUsuarios(); sync.guardarUsuarios(lista) }
    }

    suspend fun sincronizarPedidos() {
        val lista = api.pedidos()
        db.withTransaction { sync.borrarPedidos(); sync.guardarPedidos(lista) }
    }

    suspend fun sincronizarTodo(esAdmin: Boolean) {
        sincronizarProductos()
        sincronizarIngredientes()
        sincronizarRecetas()
        if (esAdmin) {
            sincronizarUsuarios()
            sincronizarPedidos()
        }
    }

    // ---------- Sesión ----------
    /** Devuelve null si las credenciales son incorrectas. Si no hay conexión, lanza excepción. */
    suspend fun login(email: String, password: String): Usuario? =
        try {
            api.login(mapOf("email" to email, "password" to password))
        } catch (e: HttpException) {
            null
        }

    suspend fun registrarUsuario(usuario: Usuario): Usuario = api.registrarUsuario(usuario)

    // ---------- Cliente ----------
    suspend fun obtenerProductos(lista: List<Int>): List<Producto> =
        productoDao.obtenerProductosPorId(lista)

    suspend fun registrarBusqueda(recetaId: Int) {
        recetaDao.sumarBusqueda(recetaId)
        try {
            api.registrarBusqueda(recetaId)
        } catch (e: Exception) {
            // sin conexión: la búsqueda queda solo en la copia local
        }
    }

    suspend fun confirmarPedido(usuarioId: Int, items: List<ItemCarrito>) {
        api.crearPedido(
            PedidoRequest(usuarioId, items.map { ItemPedidoRequest(it.producto.id, it.cantidad) })
        )
        try {
            sincronizarProductos() // el stock cambió
        } catch (e: Exception) {
        }
    }

    // ---------- Admin: productos ----------
    suspend fun guardarProducto(producto: Producto) {
        if (producto.id == 0) api.crearProducto(producto)
        else api.actualizarProducto(producto.id, producto)
        sincronizarProductos()
    }

    suspend fun eliminarProducto(producto: Producto) {
        api.eliminarProducto(producto.id)
        sincronizarProductos()
    }

    // ---------- Admin: ingredientes ----------
    suspend fun guardarIngrediente(ingrediente: Ingrediente) {
        if (ingrediente.id == 0) api.crearIngrediente(ingrediente)
        else api.actualizarIngrediente(ingrediente.id, ingrediente)
        sincronizarIngredientes()
    }

    suspend fun eliminarIngrediente(ingrediente: Ingrediente) {
        api.eliminarIngrediente(ingrediente.id)
        sincronizarIngredientes()
    }

    // ---------- Admin: recetas ----------
    suspend fun guardarReceta(receta: Receta) {
        if (receta.id == 0) api.crearReceta(receta)
        else api.actualizarReceta(receta.id, receta)
        sincronizarRecetas()
    }

    suspend fun eliminarReceta(receta: Receta) {
        api.eliminarReceta(receta.id)
        sincronizarRecetas()
    }

    // ---------- Admin: usuarios ----------
    suspend fun guardarUsuario(usuario: Usuario) {
        if (usuario.id == 0) api.registrarUsuario(usuario)
        else api.actualizarUsuario(usuario.id, usuario)
        sincronizarUsuarios()
    }

    suspend fun eliminarUsuario(usuario: Usuario) {
        api.eliminarUsuario(usuario.id)
        sincronizarUsuarios()
    }

    // ---------- Admin: pedidos ----------
    suspend fun cambiarEstadoPedido(pedido: Pedido, estado: String) {
        api.cambiarEstadoPedido(pedido.id, estado)
        sincronizarPedidos()
    }

    suspend fun eliminarPedido(pedido: Pedido) {
        api.eliminarPedido(pedido.id)
        sincronizarPedidos()
    }
}