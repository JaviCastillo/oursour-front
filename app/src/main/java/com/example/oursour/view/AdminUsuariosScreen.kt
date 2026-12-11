package com.example.oursour.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.oursour.model.Usuario
import com.example.oursour.ui.theme.*
import com.example.oursour.viewmodel.AdminViewModel

@Composable
fun AdminUsuariosScreen(
    vm: AdminViewModel,
    onVolver: () -> Unit
) {
    val usuarios by vm.usuarios.collectAsState()
    var dialogo by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<Usuario?>(null) }

    Pantalla {
        EncabezadoLogo("ADMIN") {
            IconButton(onClick = onVolver) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = Color.White
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Editar usuarios", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(12.dp))

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(usuarios, key = { it.id }) { u ->
                TarjetaOscura {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(u.email, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(u.rol, color = TextoSecundario, fontSize = 12.sp)
                        }
                        IconButton(onClick = { editando = u; dialogo = true }) {
                            Icon(Icons.Filled.Edit, "Modificar")
                        }
                        IconButton(onClick = { vm.eliminarUsuario(u) }) {
                            Icon(Icons.Filled.Delete, "Eliminar")
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        BotonPrimario("Nuevo usuario", onClick = { editando = null; dialogo = true })
    }

    if (dialogo) {
        UsuarioDialog(
            usuario = editando,
            onGuardar = { vm.guardarUsuario(it); dialogo = false },
            onCerrar = { dialogo = false }
        )
    }
}

@Composable
private fun UsuarioDialog(
    usuario: Usuario?,
    onGuardar: (Usuario) -> Unit,
    onCerrar: () -> Unit
) {
    var email by remember { mutableStateOf(usuario?.email ?: "") }
    var password by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf(usuario?.rol ?: "CLIENTE") }

    val passwordOk =
        if (usuario == null) password.length >= 4
        else password.isEmpty() || password.length >= 4
    val valido = email.isNotBlank() && passwordOk

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(if (usuario == null) "Nuevo usuario" else "Modificar usuario") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Correo") }, singleLine = true
                )
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    label = {
                        Text(if (usuario == null) "Contraseña (mín. 4)" else "Nueva contraseña (vacío = no cambiar)")
                    },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipIngrediente("CLIENTE", rol == "CLIENTE") { rol = "CLIENTE" }
                    ChipIngrediente("ADMIN", rol == "ADMIN") { rol = "ADMIN" }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valido,
                onClick = {
                    val base = usuario ?: Usuario(email = "", password = "", rol = "CLIENTE")
                    onGuardar(base.copy(email = email.trim(), password = password, rol = rol))
                }
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}