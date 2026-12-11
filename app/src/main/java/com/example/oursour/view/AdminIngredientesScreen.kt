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
import com.example.oursour.model.Ingrediente
import com.example.oursour.ui.theme.*
import com.example.oursour.viewmodel.AdminViewModel

@Composable
fun AdminIngredientesScreen(
    vm: AdminViewModel,
    onVolver: () -> Unit
) {
    val ingredientes by vm.ingredientes.collectAsState()
    var dialogo by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<Ingrediente?>(null) }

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
        Text("Editar ingredientes", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(12.dp))

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(ingredientes, key = { it.id }) { ing ->
                TarjetaOscura {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(ing.nombre, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(ing.categoria, color = TextoSecundario, fontSize = 12.sp)
                        }
                        IconButton(onClick = { editando = ing; dialogo = true }) {
                            Icon(Icons.Filled.Edit, "Modificar")
                        }
                        IconButton(onClick = { vm.eliminarIngrediente(ing) }) {
                            Icon(Icons.Filled.Delete, "Eliminar")
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        BotonPrimario("Nuevo ingrediente", onClick = { editando = null; dialogo = true })
    }

    if (dialogo) {
        IngredienteDialog(
            ingrediente = editando,
            onGuardar = { vm.guardarIngrediente(it); dialogo = false },
            onCerrar = { dialogo = false }
        )
    }
}

@Composable
private fun IngredienteDialog(
    ingrediente: Ingrediente?,
    onGuardar: (Ingrediente) -> Unit,
    onCerrar: () -> Unit
) {
    var nombre by remember { mutableStateOf(ingrediente?.nombre ?: "") }
    var categoria by remember { mutableStateOf(ingrediente?.categoria ?: "") }
    val valido = nombre.isNotBlank() && categoria.isNotBlank()

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(if (ingrediente == null) "Nuevo ingrediente" else "Modificar ingrediente") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre, onValueChange = { nombre = it },
                    label = { Text("Nombre") }, singleLine = true
                )
                OutlinedTextField(
                    value = categoria, onValueChange = { categoria = it.uppercase() },
                    label = { Text("Categoría") }, singleLine = true,
                    supportingText = { Text("Ej: DESTILADOS, FRUTAS Y JUGOS") }
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = valido,
                onClick = {
                    val base = ingrediente ?: Ingrediente(nombre = "", categoria = "")
                    onGuardar(base.copy(nombre = nombre.trim(), categoria = categoria.trim()))
                }
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}