package com.example.oursour.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.oursour.R
import com.example.oursour.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

fun Int.clp(): String = "$" + NumberFormat.getInstance(Locale("es", "CL")).format(this)

@Composable
fun Pantalla(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(16.dp),
        content = content
    )
}

@Composable
fun EncabezadoLogo(
    titulo: String? = null,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_lime),
            contentDescription = "Logo Our Sour",
            modifier = Modifier.height(34.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.width(8.dp))
        Image(
            painter = painterResource(id = R.drawable.logo_title),
            contentDescription = "Our Sour",
            modifier = Modifier.height(34.dp),
            contentScale = ContentScale.Fit
        )
        if (!titulo.isNullOrBlank() && titulo != "OUR SOUR") {
            Spacer(Modifier.width(8.dp))
            Text(
                text = titulo,
                color = TextoSecundario,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.weight(1f))
        acciones()
    }
}

@Composable
fun BotonPrimario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        modifier = modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Lima,
            contentColor = Color.Black,
            disabledContainerColor = Borde,
            disabledContentColor = TextoSecundario
        )
    ) {
        Text(texto, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ChipIngrediente(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    Text(
        text = texto,
        fontSize = 13.sp,
        color = if (seleccionado) Color.Black else Color.White,
        fontWeight = if (seleccionado) FontWeight.SemiBold else FontWeight.Normal,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (seleccionado) Lima else Color.Transparent)
            .border(1.dp, if (seleccionado) Lima else Borde, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

@Composable
fun CuadroColor(color: Long, tamano: Dp = 48.dp) {
    Box(Modifier.size(tamano).background(Color(color), RoundedCornerShape(10.dp)))
}

@Composable
fun TarjetaOscura(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val mod = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Card(
        modifier = mod.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        content = content
    )
}

@Composable
fun BotonCantidad(texto: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .border(1.dp, Borde, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, fontSize = 14.sp)
    }
}

@Composable
fun MenuCard(text: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Superficie)
            .border(1.dp, Borde, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 26.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Icon(Icons.Default.ChevronRight, null, tint = Color.White)
    }
}