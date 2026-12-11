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
import com.example.oursour.model.Pedido
import com.example.oursour.ui.theme.*
import com.example.oursour.viewmodel.AdminViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val estadosPedido = listOf("SOLICITADO", "EN_PREPARACION", "ENTREGADO", "CANCELADO")

private fun formatearFecha(ms: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CL")).format(Date(ms))

@Composable
fun AdminPedidosScreen(
    vm: AdminViewModel,
    onVolver: () -> Unit
) {
    val pedidos by vm.pedidos.collectAsState()
    var seleccionado by remember { mutableStateOf<Pedido?>(null) }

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
        Text("Editar pedidos", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(12.dp))

        if (pedidos.isEmpty()) {
            Text("No hay pedidos todavía", color = TextoSecundario, fontSize = 14.sp)
        }

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(pedidos.sortedByDescending { it.id }, key = { it.id }) { p ->
                TarjetaOscura {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Pedido #${p.id} · ${p.estado.replace("_", " ")}",
                                fontWeight = FontWeight.Bold, fontSize = 14.sp
                            )
                            Text(p.usuarioEmail, color = TextoSecundario, fontSize = 12.sp)
                            Text(
                                "${p.total.clp()} · ${formatearFecha(p.fecha)}",
                                color = TextoSecundario, fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = { seleccionado = p }) {
                            Icon(Icons.Filled.Edit, "Cambiar estado")
                        }
                        IconButton(onClick = { vm.eliminarPedido(p) }) {
                            Icon(Icons.Filled.Delete, "Eliminar")
                        }
                    }
                }
            }
        }
    }

    seleccionado?.let { pedido ->
        AlertDialog(
            onDismissRequest = { seleccionado = null },
            title = { Text("Pedido #${pedido.id}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Cambiar estado a:")
                    estadosPedido.forEach { estado ->
                        ChipIngrediente(estado.replace("_", " "), estado == pedido.estado) {
                            vm.cambiarEstadoPedido(pedido, estado)
                            seleccionado = null
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { seleccionado = null }) { Text("Cerrar") } }
        )
    }
}