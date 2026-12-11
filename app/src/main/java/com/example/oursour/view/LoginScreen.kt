package com.example.oursour.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.oursour.R
import com.example.oursour.model.Usuario
import com.example.oursour.ui.theme.*
import com.example.oursour.viewmodel.AuthViewModel

@Composable
fun LoginScreen(authVm: AuthViewModel, onLogin: (Usuario) -> Unit) {
    var esRegistro by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var repeatPassword by remember { mutableStateOf("") }

    Pantalla {
        Spacer(Modifier.height(50.dp))
        Image(
            painter = painterResource(id = R.drawable.logo_full),
            contentDescription = "Logo de Our Sour",
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (esRegistro) "Crea tu cuenta para armar tu Sour" else "Ingresa para armar tu Sour",
            color = TextoSecundario,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        // Pestañas de Conmutación (Ingresar / Registrarse)
        TabRow(
            selectedTabIndex = if (esRegistro) 1 else 0,
            containerColor = Superficie,
            contentColor = Lima,
            divider = {}
        ) {
            Tab(
                selected = !esRegistro,
                onClick = {
                    esRegistro = false
                    authVm.limpiarError()
                },
                text = {
                    Text(
                        text = "Ingresar",
                        fontWeight = if (!esRegistro) FontWeight.Bold else FontWeight.Normal,
                        color = if (!esRegistro) Lima else TextoSecundario
                    )
                }
            )
            Tab(
                selected = esRegistro,
                onClick = {
                    esRegistro = true
                    authVm.limpiarError()
                },
                text = {
                    Text(
                        text = "Registrarse",
                        fontWeight = if (esRegistro) FontWeight.Bold else FontWeight.Normal,
                        color = if (esRegistro) Lima else TextoSecundario
                    )
                }
            )
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo electrónico") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        // Campo extra para repetir contraseña en caso de Registro
        if (esRegistro) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = repeatPassword,
                onValueChange = { repeatPassword = it },
                label = { Text("Repetir contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
        }

        authVm.error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        BotonPrimario(
            texto = if (esRegistro) "Crear cuenta" else "Ingresar",
            onClick = {
                if (esRegistro) {
                    authVm.registrar(email, password, repeatPassword, onLogin)
                } else {
                    authVm.login(email, password, onLogin)
                }
            },
            habilitado = email.isNotBlank() && password.isNotBlank() && (!esRegistro || repeatPassword.isNotBlank())
        )

        if (!esRegistro) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Demo: admin@oursour.cl / admin123\ncliente@oursour.cl / cliente123",
                color = TextoSecundario,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}