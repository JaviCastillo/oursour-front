package com.example.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.oursour.model.Receta
import kotlinx.coroutines.flow.Flow

@Dao
interface RecetaDao {
    @Query("SELECT * FROM recetas")
    fun observarTodas(): Flow<List<Receta>>

    @Query("SELECT * FROM recetas ORDER BY busquedas DESC")
    fun observarMasBuscadas(): Flow<List<Receta>>

    @Query("SELECT COALESCE(SUM(busquedas), 0) FROM recetas")
    fun observarTotalBusquedas(): Flow<Int>

    @Query("SELECT COUNT(*) FROM recetas")
    suspend fun contar(): Int

    @Insert
    suspend fun insertarTodas(recetas: List<Receta>)

    @Query("UPDATE recetas SET busquedas = busquedas + 1 WHERE id = :id")
    suspend fun sumarBusqueda(id: Int)
}