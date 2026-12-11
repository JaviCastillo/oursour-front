package com.example.oursour.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.oursour.model.Usuario
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios WHERE email = :email AND password = :password LIMIT 1")
    suspend fun login(email: String, password: String): Usuario?

    @Query("SELECT * FROM usuarios WHERE lower(email) = lower(:email) LIMIT 1")
    suspend fun buscarPorEmail(email: String): Usuario?

    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun contar(): Int

    @Query("SELECT * FROM usuarios")
    fun obtenerTodos(): Flow<List<Usuario>>

    @Insert
    suspend fun insertarTodos(usuarios: List<Usuario>)

    @Insert
    suspend fun insertar(usuario: Usuario): Long
}