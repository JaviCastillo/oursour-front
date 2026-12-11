package com.example.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.MapColumn
import androidx.room.Query
import com.example.oursour.model.Ingrediente
import kotlinx.coroutines.flow.Flow

@Dao
interface IngredienteDao {
    @Query("SELECT * FROM ingredientes")
    fun observarTodos(): Flow<List<Ingrediente>>

    @Query("SELECT * FROM ingredientes ORDER BY busquedas DESC")
    fun observarMasBuscados(): Flow<List<Ingrediente>>

    @Query("SELECT COALESCE(SUM(busquedas), 0) FROM recetas")
    fun observarTotalBusquedas(): Flow<Int>

    @Query("SELECT COUNT(*) FROM ingredientes")
    suspend fun contar(): Int

    @Insert
    suspend fun insertarTodos(ingredientes: List<Ingrediente>)

    @Query("UPDATE ingredientes SET busquedas = busquedas + 1 WHERE id = :id")
    suspend fun sumarBusqueda(id: Int)

    @Query("SELECT * FROM ingredientes WHERE categoria = :categoria")
    suspend fun buscarPorCategoria(categoria: String): List<Ingrediente>

    @Query("SELECT * FROM ingredientes WHERE nombre = :nombre")
    suspend fun buscarPorNombre(nombre: String): Ingrediente?

    @Query("SELECT * FROM ingredientes ORDER BY id")
    fun observarCategorias(): Flow<Map<
            @MapColumn(columnName = "categoria") String,
            List<@MapColumn(columnName = "nombre") String>
            >>
}