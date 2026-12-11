package com.example.oursour.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.oursour.model.Producto
import com.example.oursour.ui.theme.*
import com.example.oursour.viewmodel.ConsumidorViewModel

@Composable
fun RecetaDetalleScreen(
    vm: ConsumidorViewModel,
    onVolver: () -> Unit,
    onCarrito: () -> Unit
) {
    val receta = vm.recetaActual ?: return
    val productos = vm.productosActuales
    val ingSeleccionados = vm.seleccionados
    val ingredientes = receta.ingredientes
    val productosSeleccionados = remember { mutableStateListOf<Producto>() }

    // Estado para controlar la selección del producto Our Sour
    //var productosActivados by remember { mutableStateOf(false) }

    //val cosa = productosSeleccionados.isEmpty()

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

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(12.dp))

            // Cuadro de imagen / color de la receta
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(Color(receta.colorHex), RoundedCornerShape(16.dp))
            )

            Spacer(Modifier.height(16.dp))

            // Nombre de la receta
            Text(
                text = receta.nombre,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(6.dp))



            // Lista de Ingredientes con los disponibles DESTACADOS

            val palabrasSeleccionadas = ingSeleccionados.flatMap { sel ->
                sel.lowercase()
                    .replace(Regex("[^a-zA-Z0-9áéíóúñÁÉÍÓÚÑ\\s]"), "")
                    .split("\\s+".toRegex())
            }.toSet()

            val ingLista = ingredientes.split("·").map { it.trim() }.filter { it.isNotBlank() }

            val annotatedString = buildAnnotatedString {
                ingLista.forEachIndexed { index, ingrediente ->
                    val palabrasIngrediente = ingrediente.lowercase()
                        .replace(Regex("[^a-zA-Z0-9áéíóúñÁÉÍÓÚÑ\\s]"), "")
                        .split("\\s+".toRegex())
                        .toSet()

                    val coincide = palabrasIngrediente.intersect(palabrasSeleccionadas).isNotEmpty()

                    // Apply Lime to matching ingredient phrase, otherwise secondary text color
                    withStyle(style = SpanStyle(color = if (coincide) Lima else TextoSecundario)) {
                        append(ingrediente)
                    }

                    // Append separator ' · ' with default color
                    if (index < ingLista.size - 1) {
                        withStyle(style = SpanStyle(color = TextoSecundario)) {
                            append(" · ")
                        }
                    }
                }
            }

            Text(
                text = annotatedString,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(16.dp))

            // Pasos de preparación (máximo 4 pasos)
            val pasosLista = receta.pasos.split("|").filter { it.isNotBlank() }
            pasosLista.forEachIndexed { i, paso ->
                Row(
                    modifier = Modifier.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "${i + 1}.",
                        color = Lima,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.width(22.dp)
                    )
                    Text(
                        text = paso,
                        fontSize = 14.sp,
                        color = Color.White,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = Borde)
            Spacer(Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                if (productos != listOf(null)) {
                    productos.forEach { producto ->
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 2.dp,
                                        color = if (producto!! in productosSeleccionados) Lima else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        if (producto !in productosSeleccionados) {
                                            productosSeleccionados.add(producto)
                                        } else {
                                            productosSeleccionados.remove(producto)
                                        }
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Superficie
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                )   {
                                    CuadroColor(producto.colorHex, 44.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = producto.nombre,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = Color.White
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = producto.precio.clp(),
                                            color = TextoSecundario,
                                            fontSize = 13.sp
                                        )
                                    }
                                    if (producto in productosSeleccionados) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Seleccionado",
                                            tint = Lima,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            BotonPrimario(
                texto = if (productosSeleccionados.isNotEmpty()) "Agregar al carrito" else "Selecciona el producto para agregar",
                onClick = {
                    if (productos != listOf(null) && productosSeleccionados.isNotEmpty()) {
                        vm.agregar(productosSeleccionados)
                        onCarrito()
                    }
                },
                habilitado = productosSeleccionados.isNotEmpty() && productos != listOf(null) && productos[0]!!.stock > 0
            )
        }
    }
}
