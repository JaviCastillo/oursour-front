package com.example.oursour.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.example.oursour.ui.theme.*
import com.example.oursour.viewmodel.ConsumidorViewModel

@Composable
fun CarritoScreen(vm: ConsumidorViewModel, onVolver: () -> Unit, onConfirmado: () -> Unit) {
    var confirmado by remember { mutableStateOf(false) }

    Pantalla {
        EncabezadoLogo {
            IconButton(onClick = onVolver) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = Color.White
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Tu carrito", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        if (vm.carrito.isEmpty()) {
            Text("Tu carrito está vacío.", color = TextoSecundario)
        }

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(vm.carrito.toList(), key = { it.producto.id }) { item ->
                TarjetaOscura {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        CuadroColor(item.producto.colorHex, 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.producto.nombre, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(item.producto.precio.clp(), color = TextoSecundario, fontSize = 12.sp)
                        }
                        BotonCantidad("-") { vm.cambiarCantidad(item, -1) }
                        Text("${item.cantidad}", modifier = Modifier.padding(horizontal = 10.dp))
                        BotonCantidad("+") { vm.cambiarCantidad(item, 1) }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text("Envío GRATIS por compras sobre $50.000", color = TextoSecundario, fontSize = 12.sp)
        Spacer(Modifier.height(2.dp))
        HorizontalDivider(color = Borde)
        Spacer(Modifier.height(12.dp))
        FilaMonto("Subtotal", vm.subtotal, destacado = false, tamano = 15, color = Color.White)
        Spacer(Modifier.height(4.dp))
        val colorEnvio = if (vm.subtotal > 0) Color.White else Color.Transparent
        FilaMonto("Envío", vm.envio, destacado = false, tamano = 13, color = colorEnvio)
        Spacer(Modifier.height(4.dp))
        FilaMonto("Total", vm.total, destacado = true, tamano = 16, color = Color.White)
        Spacer(Modifier.height(12.dp))
        BotonPrimario(
            texto = "Confirmar pedido",
            onClick = { vm.confirmarPedido { confirmado = true } },
            habilitado = vm.carrito.isNotEmpty()
        )
    }

    if (confirmado) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("¡Pedido confirmado!") },
            text = { Text("Gracias por tu compra.") },
            confirmButton = {
                TextButton(onClick = { confirmado = false; onConfirmado() }) { Text("Listo") }
            }
        )
    }
}

@Composable
private fun FilaMonto(etiqueta: String, monto: Int, destacado: Boolean, tamano: Int, color: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, fontSize = tamano.sp, color = color,fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal)
        Text(monto.clp(), fontSize = tamano.sp, color = color, fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal)
    }
}