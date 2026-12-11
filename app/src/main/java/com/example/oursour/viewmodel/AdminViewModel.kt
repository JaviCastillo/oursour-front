package com.example.oursour.viewmodel

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.oursour.database.AppDatabase
import com.example.oursour.model.Ingrediente
import com.example.oursour.model.Pedido
import com.example.oursour.model.Producto
import com.example.oursour.model.Receta
import com.example.oursour.model.Usuario
import com.example.oursour.repository.OurSourRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException

class AdminViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = OurSourRepository(AppDatabase.getDatabase(app))

    private fun <T> Flow<T>.estado(inicial: T) =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), inicial)

    val productos = repo.productos.estado(emptyList())
    val recetas = repo.recetas.estado(emptyList())
    val ingredientes = repo.ingredientes.estado(emptyList())
    val usuarios = repo.usuarios.estado(emptyList())
    val pedidos = repo.pedidos.estado(emptyList())
    val recetasTop = repo.recetasMasBuscadas.estado(emptyList())
    val totalBusquedas = repo.totalBusquedas.estado(0)
    val totalPedidos = repo.totalPedidos.estado(0)

    /** Ejecuta una acción contra el backend y avisa con un mensaje si falla. */
    private fun ejecutar(accion: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                accion()
            } catch (e: Exception) {
                val msg = if (e is HttpException)
                    "El servidor rechazó la operación (¿está en uso o ya existe?)"
                else
                    "No hay conexión con el servidor"
                Toast.makeText(getApplication<Application>(), msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    // Productos
    fun guardar(producto: Producto) = ejecutar { repo.guardarProducto(producto) }
    fun eliminar(producto: Producto) = ejecutar { repo.eliminarProducto(producto) }

    // Ingredientes
    fun guardarIngrediente(ingrediente: Ingrediente) = ejecutar { repo.guardarIngrediente(ingrediente) }
    fun eliminarIngrediente(ingrediente: Ingrediente) = ejecutar { repo.eliminarIngrediente(ingrediente) }

    // Recetas
    fun guardarReceta(receta: Receta) = ejecutar { repo.guardarReceta(receta) }
    fun eliminarReceta(receta: Receta) = ejecutar { repo.eliminarReceta(receta) }

    // Usuarios
    fun guardarUsuario(usuario: Usuario) = ejecutar { repo.guardarUsuario(usuario) }
    fun eliminarUsuario(usuario: Usuario) = ejecutar { repo.eliminarUsuario(usuario) }

    // Pedidos
    fun cambiarEstadoPedido(pedido: Pedido, estado: String) =
        ejecutar { repo.cambiarEstadoPedido(pedido, estado) }
    fun eliminarPedido(pedido: Pedido) = ejecutar { repo.eliminarPedido(pedido) }
}