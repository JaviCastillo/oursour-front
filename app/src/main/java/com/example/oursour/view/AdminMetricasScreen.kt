package com.example.oursour.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.graphics.Color
import com.example.oursour.ui.theme.*
import com.example.oursour.viewmodel.AdminViewModel

@Composable
fun AdminMetricasScreen(
    vm: AdminViewModel,
    onVolver: () -> Unit
) {
    val busquedas by vm.totalBusquedas.collectAsState()
    val pedidos by vm.totalPedidos.collectAsState()
    val top by vm.recetasTop.collectAsState()
    val maximo = (top.maxOfOrNull { it.busquedas } ?: 1).coerceAtLeast(1)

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
        Spacer(Modifier.height(16.dp))
        Text("Métricas", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Metrica("Búsquedas", busquedas, Modifier.weight(1f))
            Metrica("Pedidos", pedidos, Modifier.weight(1f))
        }

        Spacer(Modifier.height(20.dp))
        Text("RECETAS MÁS BUSCADAS", color = TextoSecundario, fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            top.forEach { r ->
                Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(r.nombre, fontSize = 12.sp, color = Color.White,modifier = Modifier.width(110.dp))
                    LinearProgressIndicator(
                        progress = { r.busquedas / maximo.toFloat() },
                        modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
                        color = Lima,
                        trackColor = Borde
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) { Text("Volver al catálogo") }
    }
}

@Composable
private fun Metrica(etiqueta: String, valor: Int, modifier: Modifier = Modifier) {
    TarjetaOscura(modifier = modifier) {
        Column(Modifier.padding(14.dp)) {
            Text(valor.toString(), color = Lima, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(etiqueta, color = TextoSecundario, fontSize = 11.sp)
        }
    }
}