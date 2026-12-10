package com.ufpso.sentir.ui.screens

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ufpso.sentir.data.remote.RegisterRequest
import com.ufpso.sentir.ui.components.AuthErrorBanner
import com.ufpso.sentir.ui.components.AuthHeader
import com.ufpso.sentir.ui.components.PasswordField
import com.ufpso.sentir.ui.components.sentirFieldColors
import com.ufpso.sentir.ui.theme.SENTIRTheme

private const val MIN_PASSWORD = 8

@Composable
fun RegisterScreen(
    onRegister: (request: RegisterRequest) -> Unit,
    registerError: String?,
    isLoading: Boolean,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val accent = colors.primary

    var firstNames by rememberSaveable { mutableStateOf("") }
    var lastNames by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var acceptedTerms by rememberSaveable { mutableStateOf(false) }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val firstNamesValid = firstNames.trim().length >= 2
    val lastNamesValid = lastNames.trim().length >= 2
    val phoneValid = phone.length in 7..12
    val emailValid = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val passwordValid = password.length >= MIN_PASSWORD
    val confirmValid = confirmPassword == password && confirmPassword.isNotEmpty()
    val allValid = firstNamesValid && lastNamesValid && phoneValid && emailValid && passwordValid && confirmValid && acceptedTerms

    fun submit() {
        if (isLoading) return
        if (allValid) {
            val request = RegisterRequest(
                firstNames = firstNames.trim(),
                lastNames = lastNames.trim(),
                phone = phone,
                email = email.trim(),
                password = password,
                acceptsDataProcessing = acceptedTerms
            )
            onRegister(request)
        } else {
            showErrors = true
        }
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
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBackToLogin) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver al inicio de sesión",
                        tint = accent
                    )
                }

                AuthHeader(subtitle = "Crea tu cuenta para reportar emergencias y personas desaparecidas")

                Spacer(Modifier.height(8.dp))

                if (registerError != null) AuthErrorBanner(message = registerError)

                OutlinedTextField(
                    value = firstNames,
                    onValueChange = { firstNames = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nombres") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    isError = showErrors && !firstNamesValid,
                    supportingText = { if (showErrors && !firstNamesValid) Text("Escribe tus nombres") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = sentirFieldColors(accent)
                )

                OutlinedTextField(
                    value = lastNames,
                    onValueChange = { lastNames = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Apellidos") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    isError = showErrors && !lastNamesValid,
                    supportingText = { if (showErrors && !lastNamesValid) Text("Escribe tus apellidos") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = sentirFieldColors(accent)
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 12 && it.all(Char::isDigit)) phone = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Teléfono") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    isError = showErrors && !phoneValid,
                    supportingText = {
                        Text(
                            if (showErrors && !phoneValid) "Escribe un teléfono válido"
                            else "Se mostrará a quien necesite contactarte por un reporte"
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = sentirFieldColors(accent)
                )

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
                    errorText = "Mínimo $MIN_PASSWORD caracteres",
                    helper = "Mínimo $MIN_PASSWORD caracteres"
                )

                PasswordField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = "Confirmar contraseña",
                    accent = accent,
                    isError = showErrors && !confirmValid,
                    errorText = "Las contraseñas no coinciden",
                    imeAction = ImeAction.Done,
                    onDone = ::submit
                )

                // Consentimiento de datos
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = acceptedTerms,
                        onCheckedChange = { acceptedTerms = it },
                        colors = CheckboxDefaults.colors(checkedColor = colors.secondary)
                    )
                    Text(
                        text = "Acepto el tratamiento de mis datos personales para el uso de la app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface
                    )
                }
                if (showErrors && !acceptedTerms) {
                    Text(
                        text = "Debes aceptar para crear la cuenta",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }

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
                        Text("Crear cuenta", fontWeight = FontWeight.SemiBold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "¿Ya tienes cuenta?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                    TextButton(onClick = onBackToLogin) {
                        Text("Inicia sesión", fontWeight = FontWeight.Bold, color = colors.secondary)
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterLightPreview() {
    SENTIRTheme(darkTheme = false) {
        RegisterScreen(
            onRegister = {}, registerError = null,
            isLoading = false, onBackToLogin = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterDarkPreview() {
    SENTIRTheme(darkTheme = true) {
        RegisterScreen(
            onRegister = {}, registerError = "Este correo ya está registrado",
            isLoading = false, onBackToLogin = {}
        )
    }
}
