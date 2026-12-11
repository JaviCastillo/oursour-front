package com.example.oursour.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaOscuro = darkColorScheme(
    primary = Lima,
    onPrimary = Color.Black,
    background = Fondo,
    onBackground = Color.White,
    surface = Superficie,
    onSurface = Color.White,
    surfaceVariant = Superficie,
    onSurfaceVariant = TextoSecundario,
    outline = Borde,
    error = Color(0xFFFF6B6B)
)

@Composable
fun OurSourTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaOscuro,
        typography = Typography,
        content = content
    )
}