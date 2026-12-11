package com.example.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.oursour.model.Pedido
import com.example.oursour.model.Usuario
import kotlinx.coroutines.flow.Flow

@Dao
interface PedidoDao {
    @Insert
    suspend fun insertar(pedido: Pedido)

    @Query("SELECT COUNT(*) FROM pedidos")
    fun observarCantidad(): Flow<Int>

    @Query("SELECT * FROM pedidos")
    fun obtenerTodos(): Flow<List<Pedido>>
}