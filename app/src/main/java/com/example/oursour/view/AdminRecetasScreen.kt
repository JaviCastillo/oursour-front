package com.example.oursour.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.oursour.model.Producto
import com.example.oursour.model.Receta
import com.example.oursour.ui.theme.*
import com.example.oursour.viewmodel.AdminViewModel

@Composable
fun AdminRecetasScreen(
    vm: AdminViewModel,
    onVolver: () -> Unit
) {
    val recetas by vm.recetas.collectAsState()
    val productos by vm.productos.collectAsState()
    var dialogo by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<Receta?>(null) }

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
        Text("Editar recetas", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(12.dp))

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(recetas, key = { it.id }) { r ->
                TarjetaOscura {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        CuadroColor(r.colorHex, 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(r.nombre, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "${r.productoId.size} producto(s) · búsquedas: ${r.busquedas}",
                                color = TextoSecundario, fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = { editando = r; dialogo = true }) {
                            Icon(Icons.Filled.Edit, "Modificar")
                        }
                        IconButton(onClick = { vm.eliminarReceta(r) }) {
                            Icon(Icons.Filled.Delete, "Eliminar")
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        BotonPrimario("Nueva receta", onClick = { editando = null; dialogo = true })
    }

    if (dialogo) {
        RecetaDialog(
            receta = editando,
            productos = productos,
            onGuardar = { vm.guardarReceta(it); dialogo = false },
            onCerrar = { dialogo = false }
        )
    }
}

@Composable
private fun RecetaDialog(
    receta: Receta?,
    productos: List<Producto>,
    onGuardar: (Receta) -> Unit,
    onCerrar: () -> Unit
) {
    var nombre by remember { mutableStateOf(receta?.nombre ?: "") }
    var etiqueta by remember { mutableStateOf(receta?.etiqueta ?: "") }
    var ingredientes by remember { mutableStateOf(receta?.ingredientes ?: "") }
    // En pantalla los pasos van uno por línea; en la base se guardan separados por "|"
    var pasos by remember { mutableStateOf((receta?.pasos ?: "").replace("|", "\n")) }
    val seleccion = remember {
        mutableStateListOf<Int>().apply { addAll(receta?.productoId ?: emptyList()) }
    }

    val valido = nombre.isNotBlank() && ingredientes.isNotBlank() &&
            pasos.isNotBlank() && seleccion.isNotEmpty()

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(if (receta == null) "Nueva receta" else "Modificar receta") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre, onValueChange = { nombre = it },
                    label = { Text("Nombre") }, singleLine = true
                )
                OutlinedTextField(
                    value = etiqueta, onValueChange = { etiqueta = it },
                    label = { Text("Palabras clave (separadas por coma)") }, minLines = 2
                )
                OutlinedTextField(
                    value = ingredientes, onValueChange = { ingredientes = it },
                    label = { Text("Ingredientes") }, minLines = 3
                )
                OutlinedTextField(
                    value = pasos, onValueChange = { pasos = it },
                    label = { Text("Pasos (uno por línea)") }, minLines = 4
                )
                Text("Productos asociados", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                productos.forEach { p ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = p.id in seleccion,
                            onCheckedChange = { marcado ->
                                if (marcado) seleccion.add(p.id) else seleccion.remove(p.id)
                            }
                        )
                        Text(p.nombre, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valido,
                onClick = {
                    val base = receta ?: Receta(
                        nombre = "", etiqueta = "", ingredientes = "", pasos = "",
                        colorHex = 0xFFF0E250, productoId = emptyList()
                    )
                    onGuardar(
                        base.copy(
                            nombre = nombre.trim(),
                            etiqueta = etiqueta.trim().ifBlank { nombre.trim().lowercase() },
                            ingredientes = ingredientes.trim(),
                            pasos = pasos.lines().map { it.trim() }.filter { it.isNotEmpty() }
                                .joinToString("|"),
                            productoId = seleccion.toList()
                        )
                    )
                }
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}