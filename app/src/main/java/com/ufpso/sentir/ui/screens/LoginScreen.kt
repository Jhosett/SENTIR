package com.ufpso.sentir.ui.screens

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ufpso.sentir.ui.components.AuthErrorBanner
import com.ufpso.sentir.ui.components.AuthHeader
import com.ufpso.sentir.ui.components.PasswordField
import com.ufpso.sentir.ui.components.sentirFieldColors
import com.ufpso.sentir.ui.theme.SENTIRTheme

@Composable
fun LoginScreen(
    onLogin: (email: String, password: String) -> Unit,
    loginError: String?,
    isLoading: Boolean,
    onNavigateToRegister: () -> Unit,
    onGuestClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val accent = colors.primary

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val emailValid = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val passwordValid = password.isNotEmpty()

    fun submit() {
        if (isLoading) return
        if (emailValid && passwordValid) onLogin(email.trim(), password) else showErrors = true
    }

    Scaffold(
        modifier = modifier,
        containerColor = colors.background
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AuthHeader(subtitle = "Inicia sesión para reportar y consultar emergencias")

                Spacer(Modifier.height(16.dp))

                if (loginError != null) AuthErrorBanner(message = loginError)

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Correo electrónico") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    isError = showErrors && !emailValid,
                    supportingText = { if (showErrors && !emailValid) Text("Escribe un correo válido") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = sentirFieldColors(accent)
                )

                PasswordField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Contraseña",
                    accent = accent,
                    isError = showErrors && !passwordValid,
                    errorText = "Escribe tu contraseña",
                    imeAction = ImeAction.Done,
                    onDone = ::submit
                )

                Button(
                    onClick = ::submit,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = colors.onPrimary
                        )
                    } else {
                        Text("Iniciar sesión", fontWeight = FontWeight.SemiBold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "¿No tienes cuenta?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                    TextButton(onClick = onNavigateToRegister) {
                        Text("Regístrate", fontWeight = FontWeight.Bold, color = colors.secondary)
                    }
                }

                HorizontalDivider(color = colors.outlineVariant)



                Spacer(Modifier.height(8.dp))

                // Recordatorio siempre visible
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "En peligro inmediato, llama al 123",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginLightPreview() {
    SENTIRTheme(darkTheme = false) {
        LoginScreen(
            onLogin = { _, _ -> }, loginError = null, isLoading = false,
            onNavigateToRegister = {}, onGuestClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginDarkErrorPreview() {
    SENTIRTheme(darkTheme = true) {
        LoginScreen(
            onLogin = { _, _ -> }, loginError = "Correo o contraseña incorrectos",
            isLoading = false, onNavigateToRegister = {}, onGuestClick = {}
        )
    }
}