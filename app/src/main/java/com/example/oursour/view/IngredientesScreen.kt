package com.example.oursour.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.oursour.ui.theme.*
import com.example.oursour.viewmodel.ConsumidorViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IngredientesScreen(
    vm: ConsumidorViewModel,
    onVerRecetas: () -> Unit,
    onCarrito: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Pantalla {
        EncabezadoLogo {
            IconButton(onClick = onCarrito) {
                Icon(
                    imageVector = Icons.Filled.ShoppingCart,
                    contentDescription = "Carrito",
                    tint = Color.White
                )
            }
            IconButton(onClick = onCerrarSesion) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Cerrar sesión",
                    tint = Color.White
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("¿Qué tienes en casa?", color = TextoSecundario, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Selecciona tus ingredientes disponibles", color = TextoSecundario, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = vm.busqueda,
            onValueChange = { vm.busqueda = it },
            placeholder = { Text("Buscar ingrediente") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        val categorias by vm.categorias.collectAsState()
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            categorias.forEach { (nombre, lista) ->
                val visibles = lista.filter { it.contains(vm.busqueda, ignoreCase = true) }
                if (visibles.isNotEmpty()) {
                    item(key = nombre) {
                        Text(
                            text = nombre,
                            color = TextoSecundario,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            visibles.forEach { ing ->
                                ChipIngrediente(
                                    texto = ing,
                                    seleccionado = ing in vm.seleccionados,
                                    onClick = { vm.alternar(ing) }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        BotonPrimario(
            texto = "Ver recetas compatibles",
            onClick = onVerRecetas,
            habilitado = vm.seleccionados.isNotEmpty()
        )
    }
}