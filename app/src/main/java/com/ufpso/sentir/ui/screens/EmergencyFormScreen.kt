package com.ufpso.sentir.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ufpso.sentir.ui.components.BottomDestination
import com.ufpso.sentir.ui.components.SentirBottomBar
import com.ufpso.sentir.ui.components.SentirDateTimeField
import com.ufpso.sentir.ui.components.SentirTextField
import com.ufpso.sentir.ui.components.SentirTopBar
import com.ufpso.sentir.ui.components.sentirFieldColors
import com.ufpso.sentir.ui.theme.SENTIRTheme

// ---------- ESTADO DEL FORMULARIO ----------

enum class EmergencyType(val label: String) {
    FLOOD("Inundación"),
    FIRE("Incendio"),
    LANDSLIDE("Deslizamiento"),
    ACCIDENT("Accidente"),
    EARTHQUAKE("Sismo"),
    STORM("Tormenta"),
    GAS_LEAK("Fuga de gas"),
    OTHER("Otra")
}

enum class RiskType(val label: String) {
    FIRE("Fuego"),
    COLLAPSE("Derrumbe"),
    ELECTRIC("Cables eléctricos"),
    GAS("Fuga de gas"),
    CHEMICAL("Químicos"),
    RISING_WATER("Crecida")
}

data class EmergencyFormState(
    val dateMillis: Long? = null,
    val hour: Int = 12,
    val minute: Int = 0,
    val type: EmergencyType = EmergencyType.FLOOD,
    val location: String = "",
    val totalVictims: String = "",
    val injured: Int = 0,
    val trapped: Int = 0,
    val risks: Set<RiskType> = emptySet(),
    val otherRisks: String = ""
) {
    val victimsCount get() = totalVictims.toIntOrNull() ?: 0
    val isValid get() = dateMillis != null && location.isNotBlank()
}

// ---------- PANTALLA ----------

@SuppressLint("NewApi")
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EmergencyFormScreen(
    state: EmergencyFormState,
    onStateChange: (EmergencyFormState) -> Unit,
    isSubmitting: Boolean,
    onSubmit: () -> Unit,
    onExit: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onBottomDestinationClick: (BottomDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val accent = colors.primary
    var showErrors by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = colors.background,
        topBar = {
            SentirTopBar(
                onNotificationsClick = onNotificationsClick,
                onProfileClick = onProfileClick
            )
        },
        bottomBar = {
            // Se oculta con el teclado abierto para ganar espacio
            if (!WindowInsets.isImeVisible) {
                SentirBottomBar(
                    selected = BottomDestination.EMERGENCY,
                    onDestinationClick = onBottomDestinationClick
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
        ) {
            // Encabezado: flecha + título
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = accent
                    )
                }
                Text(
                    text = "Reportar emergencia",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp),
                color = colors.outlineVariant
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CallFirstBanner()

                // --- Fecha y hora ---
                SentirDateTimeField(
                    label = "Fecha y hora",
                    dateMillis = state.dateMillis,
                    hour = state.hour,
                    minute = state.minute,
                    onConfirm = { date, h, m ->
                        onStateChange(state.copy(dateMillis = date, hour = h, minute = m))
                    },
                    accent = accent,
                    isError = showErrors && state.dateMillis == null
                )

                // --- Tipo de emergencia ---
                EmergencyTypeDropdown(
                    selected = state.type,
                    onSelected = { onStateChange(state.copy(type = it)) },
                    accent = accent
                )

                // --- Ubicación ---
                SentirTextField(
                    value = state.location,
                    onValueChange = { onStateChange(state.copy(location = it)) },
                    label = "Ubicación",
                    accent = accent,
                    isError = showErrors && state.location.isBlank(),
                    errorText = "Indica dónde ocurre la emergencia",
                    helper = "Barrio, calle o punto de referencia",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )

                // --- Víctimas ---
                SectionTitle("Víctimas")

                SentirTextField(
                    value = state.totalVictims,
                    onValueChange = { raw ->
                        if (raw.length <= 3 && raw.all(Char::isDigit)) {
                            val total = raw.toIntOrNull() ?: 0
                            // Heridos y atrapados nunca pueden superar el total
                            onStateChange(
                                state.copy(
                                    totalVictims = raw,
                                    injured = state.injured.coerceAtMost(total),
                                    trapped = state.trapped.coerceAtMost(total)
                                )
                            )
                        }
                    },
                    label = "Total de víctimas",
                    accent = accent,
                    helper = "Déjalo vacío si no hay víctimas",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                CounterRow(
                    label = "Heridos",
                    icon = Icons.Default.Healing,
                    value = state.injured,
                    max = state.victimsCount,
                    onValueChange = { onStateChange(state.copy(injured = it)) }
                )
                CounterRow(
                    label = "Atrapados",
                    icon = Icons.Default.Lock,
                    value = state.trapped,
                    max = state.victimsCount,
                    onValueChange = { onStateChange(state.copy(trapped = it)) }
                )

                // --- Riesgos inminentes ---
                Spacer(Modifier.height(4.dp))
                SectionTitle("Riesgos inminentes")

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RiskType.entries.forEach { risk ->
                        val selected = risk in state.risks
                        FilterChip(
                            selected = selected,
                            onClick = {
                                val updated = if (selected) state.risks - risk else state.risks + risk
                                onStateChange(state.copy(risks = updated))
                            },
                            label = { Text(risk.label) },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primaryContainer,
                                selectedLabelColor = colors.onPrimaryContainer,
                                selectedLeadingIconColor = colors.onPrimaryContainer
                            )
                        )
                    }
                }

                SentirTextField(
                    value = state.otherRisks,
                    onValueChange = { onStateChange(state.copy(otherRisks = it)) },
                    label = "Otros riesgos (opcional)",
                    accent = accent,
                    minLines = 2,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
            }

            // Botón fijo abajo
            Button(
                onClick = {
                    if (state.isValid) onSubmit() else showErrors = true
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .height(52.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = colors.onPrimary
                    )
                } else {
                    Text("Enviar reporte", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ---------- PIEZAS ----------

/** Recordatorio: el reporte en la app no reemplaza a los servicios de emergencia. */
@Composable
private fun CallFirstBanner() {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.primaryContainer
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = colors.onPrimaryContainer,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = "Si hay peligro inmediato para la vida, llama primero al 123.",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = colors.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmergencyTypeDropdown(
    selected: EmergencyType,
    onSelected: (EmergencyType) -> Unit,
    accent: androidx.compose.ui.graphics.Color
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected.label,
            onValueChange = {},
            readOnly = true,
            label = { Text("Tipo de emergencia") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            shape = RoundedCornerShape(14.dp),
            colors = sentirFieldColors(accent),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            EmergencyType.entries.forEach { type ->
                DropdownMenuItem(
                    text = { Text(type.label) },
                    onClick = {
                        onSelected(type)
                        expanded = false
                    }
                )
            }
        }
    }
}

/** Contador con botones − y +. No deja pasar de `max`. */
@Composable
private fun CounterRow(
    label: String,
    icon: ImageVector,
    value: Int,
    max: Int,
    onValueChange: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    OutlinedCard(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurface,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { onValueChange(value - 1) },
                enabled = value > 0
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Quitar uno a $label")
            }
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                modifier = Modifier.widthIn(min = 28.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            IconButton(
                onClick = { onValueChange(value + 1) },
                enabled = value < max
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar uno a $label")
            }
        }
    }
}

// ---------- PREVIEWS ----------

@Preview(showBackground = true)
@Composable
private fun EmergencyFormLightPreview() {
    SENTIRTheme(darkTheme = false) {
        EmergencyFormScreen(
            state = EmergencyFormState(
                location = "Barrio La Playa",
                totalVictims = "5",
                injured = 2,
                risks = setOf(RiskType.RISING_WATER, RiskType.ELECTRIC)
            ),
            onStateChange = {}, isSubmitting = false, onSubmit = {}, onExit = {},
            onNotificationsClick = {}, onProfileClick = {}, onBottomDestinationClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmergencyFormDarkPreview() {
    SENTIRTheme(darkTheme = true) {
        EmergencyFormScreen(
            state = EmergencyFormState(),
            onStateChange = {}, isSubmitting = false, onSubmit = {}, onExit = {},
            onNotificationsClick = {}, onProfileClick = {}, onBottomDestinationClick = {}
        )
    }
}