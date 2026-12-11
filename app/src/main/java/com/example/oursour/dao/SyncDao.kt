package com.example.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.oursour.model.Ingrediente
import com.example.oursour.model.Pedido
import com.example.oursour.model.Producto
import com.example.oursour.model.Receta
import com.example.oursour.model.Usuario

@Dao
interface SyncDao {
    @Query("DELETE FROM productos")
    suspend fun borrarProductos()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarProductos(lista: List<Producto>)

    @Query("DELETE FROM ingredientes")
    suspend fun borrarIngredientes()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarIngredientes(lista: List<Ingrediente>)

    @Query("DELETE FROM recetas")
    suspend fun borrarRecetas()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarRecetas(lista: List<Receta>)

    @Query("DELETE FROM usuarios")
    suspend fun borrarUsuarios()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarUsuarios(lista: List<Usuario>)

    @Query("DELETE FROM pedidos")
    suspend fun borrarPedidos()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarPedidos(lista: List<Pedido>)
}