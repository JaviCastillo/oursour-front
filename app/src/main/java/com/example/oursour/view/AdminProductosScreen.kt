package com.example.oursour.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.oursour.model.Producto
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.oursour.ui.theme.*
import com.example.oursour.viewmodel.AdminViewModel

private val coloresProducto = listOf(0xFFF0E250, 0xFFBF93D9, 0xFFDA6450, 0xFF8FBF6A)

@Composable
fun AdminProductosScreen(
    vm: AdminViewModel,
    onVolver: () -> Unit
) {
    val productos by vm.productos.collectAsState()
    var dialogo by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<Producto?>(null) }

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
        Text("Editar productos", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(12.dp))

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(productos, key = { it.id }) { p ->
                TarjetaOscura {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        CuadroColor(p.colorHex, 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.nombre, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "${p.precio.clp()} · Stock: ${p.stock}",
                                color = TextoSecundario,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = { editando = p; dialogo = true }) {
                            Icon(Icons.Filled.Edit, "Modificar")
                        }
                        IconButton(onClick = { vm.eliminar(p) }) {
                            Icon(Icons.Filled.Delete, "Eliminar")
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        BotonPrimario("Nuevo producto", onClick = { editando = null; dialogo = true })


    }

    if (dialogo) {
        ProductoDialog(
            producto = editando,
            onGuardar = { vm.guardar(it); dialogo = false },
            onCerrar = { dialogo = false }
        )

    }

}

@Composable
private fun ProductoDialog(
    producto: Producto?,
    onGuardar: (Producto) -> Unit,
    onCerrar: () -> Unit
) {
    var nombre by remember { mutableStateOf(producto?.nombre ?: "") }
    var precio by remember { mutableStateOf(producto?.precio?.toString() ?: "") }
    var stock by remember { mutableStateOf(producto?.stock?.toString() ?: "") }
    val precioInt = precio.toIntOrNull()
    val stockInt = stock.toIntOrNull()
    val valido = nombre.isNotBlank() && precioInt != null && stockInt != null

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(if (producto == null) "Nuevo producto" else "Modificar producto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre, onValueChange = { nombre = it },
                    label = { Text("Nombre") }, singleLine = true
                )
                OutlinedTextField(
                    value = precio, onValueChange = { precio = it.filter(Char::isDigit) },
                    label = { Text("Precio") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = stock, onValueChange = { stock = it.filter(Char::isDigit) },
                    label = { Text("Stock") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = valido,
                onClick = {
                    if (precioInt != null && stockInt != null) {
                        val base = producto ?: Producto(
                            nombre = "", precio = 0, stock = 0,
                            colorHex = coloresProducto.random()
                        )
                        onGuardar(base.copy(nombre = nombre.trim(), precio = precioInt, stock = stockInt))
                    }
                }
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}