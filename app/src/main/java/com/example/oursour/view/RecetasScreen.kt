package com.example.oursour.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.oursour.model.Receta
import com.example.oursour.ui.theme.*
import com.example.oursour.viewmodel.ConsumidorViewModel

@Composable
fun RecetasScreen(
    vm: ConsumidorViewModel,
    onAbrir: () -> Unit,
    onVolver: () -> Unit,
    onCarrito: () -> Unit
) {
    val recetas by vm.recetas.collectAsState()
    val compatibles = vm.compatibles(recetas)

    Pantalla {
        EncabezadoLogo {
            IconButton(onClick = onCarrito) {
                Icon(
                    imageVector = Icons.Filled.ShoppingCart,
                    contentDescription = "Carrito",
                    tint = Color.White
                )
            }
            IconButton(onClick = onVolver) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = Color.White
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Recetas para ti", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        if (vm.seleccionados.isNotEmpty()) {
            Text(
                "Según: ${vm.seleccionados.joinToString(", ")}",
                color = TextoSecundario,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Text(
                "Mostrando todas las recetas",
                color = TextoSecundario,
                fontSize = 13.sp
            )
        }
        Spacer(Modifier.height(16.dp))

        if (compatibles.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No se encontraron recetas con los ingredientes seleccionados.",
                    color = TextoSecundario,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(compatibles, key = { it.id }) { receta ->
                    TarjetaReceta(
                        receta = receta,
                        onClick = {
                            vm.abrirReceta(receta)
                            onAbrir()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaReceta(
    receta: Receta,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = receta.nombre,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}