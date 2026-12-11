package com.example.oursour.viewmodel

import android.app.Application
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.oursour.database.AppDatabase
import com.example.oursour.model.Ingrediente
import com.example.oursour.model.ItemCarrito
import com.example.oursour.model.Producto
import com.example.oursour.model.Receta
import com.example.oursour.repository.OurSourRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ConsumidorViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = OurSourRepository(AppDatabase.getDatabase(app))

    // ---------- Carga de Ingredientes ----------
    val categorias: StateFlow<Map<String, List<String>>> = repo.categoriasIngredientes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    var busqueda by mutableStateOf("")
    val seleccionados = mutableStateListOf<String>()

    fun alternar(ingrediente: String) {
        if (!seleccionados.remove(ingrediente)) seleccionados.add(ingrediente)
    }

    // ---------- Recetas ----------
    val recetas: StateFlow<List<Receta>> = repo.recetas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Recetas filtradas por los ingredientes seleccionados, ordenadas por número de coincidencias. */
    fun compatibles(todas: List<Receta>): List<Receta> {
        if (seleccionados.isEmpty()) return todas
        return todas.map { receta ->
            val etiquetaLower = receta.etiqueta.lowercase()
            val ingredientesLower = receta.ingredientes.lowercase()
            val coincidencias = seleccionados.count { sel ->
                val selLower = sel.trim().lowercase()
                etiquetaLower.contains(selLower) || ingredientesLower.contains(selLower)
            }
            receta to coincidencias
        }
        .filter { it.second > 0 }
        .sortedByDescending { it.second }
        .map { it.first }
    }

    var recetaActual by mutableStateOf<Receta?>(null)
        private set
    var productosActuales by mutableStateOf<List<Producto?>>(emptyList())
        private set

    fun abrirReceta(receta: Receta) {
        recetaActual = receta
        productosActuales = listOf(null)
        viewModelScope.launch {
            repo.registrarBusqueda(receta.id)
            productosActuales = repo.obtenerProductos(receta.productoId)
        }
    }

    // ---------- Carrito ----------
    val carrito = mutableStateListOf<ItemCarrito>()
    val subtotal: Int get() = carrito.sumOf { it.producto.precio * it.cantidad }
    val envio : Int get() = if (subtotal < 50000 && subtotal > 0) 3990 else 0
    val total: Int get() = subtotal + envio

    fun agregar(productos: List<Producto?>) {
        productos.forEach { producto ->
            if (producto!!.stock <= 0) return
            val i = carrito.indexOfFirst { it.producto.id == producto.id }
            if (i == -1) {
                carrito.add(ItemCarrito(producto, 1))
            } else if (carrito[i].cantidad < producto.stock) {
                carrito[i] = carrito[i].copy(cantidad = carrito[i].cantidad + 1)
            }
        }
    }

    fun cambiarCantidad(item: ItemCarrito, delta: Int) {
        val i = carrito.indexOf(item)
        if (i == -1) return
        val nueva = item.cantidad + delta
        when {
            nueva <= 0 -> carrito.removeAt(i)
            nueva <= item.producto.stock -> carrito[i] = item.copy(cantidad = nueva)
        }
    }

    // Id del usuario que inició sesión (se asigna en AppNavigation al hacer login)
    var usuarioId: Int = 0

    fun confirmarPedido(onListo: () -> Unit) {
        val items = carrito.toList()
        viewModelScope.launch {
            try {
                repo.confirmarPedido(usuarioId, items)
                carrito.clear()
                onListo()
            } catch (e: Exception) {
                Toast.makeText(
                    getApplication<Application>(),
                    "No se pudo confirmar el pedido (revisa stock y conexión)",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun reiniciar() {
        busqueda = ""
        seleccionados.clear()
        carrito.clear()
        recetaActual = null
        productosActuales = listOf(null)
    }
}