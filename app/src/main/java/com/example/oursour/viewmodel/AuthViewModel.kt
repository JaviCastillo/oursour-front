package com.example.oursour.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.oursour.database.AppDatabase
import com.example.oursour.model.Usuario
import com.example.oursour.repository.OurSourRepository
import kotlinx.coroutines.launch
import retrofit2.HttpException

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = OurSourRepository(AppDatabase.getDatabase(app))

    var usuario by mutableStateOf<Usuario?>(null)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    fun limpiarError() {
        error = null
    }

    fun login(email: String, password: String, onExito: (Usuario) -> Unit) {
        viewModelScope.launch {
            try {
                val u = repo.login(email.trim(), password)
                if (u == null) {
                    error = "Correo o contraseña incorrectos"
                } else {
                    repo.sincronizarTodo(u.rol == "ADMIN")
                    error = null
                    usuario = u
                    onExito(u)
                }
            } catch (e: Exception) {
                android.util.Log.e("OurSour", "Fallo en login", e)
                error = "No se pudo conectar con el servidor"
            }
        }
    }

    fun registrar(
        email: String,
        password: String,
        repeatPassword: String,
        onExito: (Usuario) -> Unit
    ) {
        val cleanEmail = email.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            error = "Ingresa un correo electrónico válido"
            return
        }
        if (password.length < 4) {
            error = "La contraseña debe tener al menos 4 caracteres"
            return
        }
        if (password != repeatPassword) {
            error = "Las contraseñas no coinciden"
            return
        }

        viewModelScope.launch {
            try {
                val nuevo = Usuario(email = cleanEmail, password = password, rol = "CLIENTE")
                val creado = repo.registrarUsuario(nuevo)
                repo.sincronizarTodo(false)
                error = null
                usuario = creado
                onExito(creado)
            } catch (e: HttpException) {
                error = "El correo ya está registrado"
            } catch (e: Exception) {
                error = "No se pudo conectar con el servidor"
            }
        }
    }

    fun cerrarSesion() {
        usuario = null
        error = null
    }
}