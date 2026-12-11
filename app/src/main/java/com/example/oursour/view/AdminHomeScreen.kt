package com.example.oursour.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.oursour.ui.theme.TextoSecundario
import com.example.oursour.viewmodel.AdminViewModel

@Composable
fun AdminHomeScreen(
    vm: AdminViewModel,
    onNavigate: (String) -> Unit,
    onCerrarSesion: () -> Unit
) {

    Pantalla {
        EncabezadoLogo("ADMIN") {
            IconButton(onClick = onCerrarSesion) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Cerrar sesión",
                    tint = Color.White
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = "Panel Admin",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = "Editar",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextoSecundario
        )
        MenuCard("Productos") { onNavigate("admin_productos") }
        MenuCard("Recetas") { onNavigate("admin_recetas") }
        MenuCard("Ingredientes") { onNavigate("admin_ingredientes") }
        MenuCard("Usuarios") { onNavigate("admin_usuarios") }
        MenuCard("Pedidos") { onNavigate("admin_pedidos") }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Ver",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextoSecundario
        )
        MenuCard("Métricas") { onNavigate("admin_metricas") }

    }
}