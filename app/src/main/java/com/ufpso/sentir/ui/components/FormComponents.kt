package com.ufpso.sentir.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun sentirFieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accent,
    focusedLabelColor = accent,
    cursorColor = accent
)

@Composable
fun SentirTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorText: String? = null,
    helper: String? = null,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        isError = isError,
        supportingText = {
            val text = if (isError) errorText else helper
            if (text != null) Text(text)
        },
        singleLine = minLines == 1,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(14.dp),
        colors = sentirFieldColors(accent)
    )
}

/** Texto como "07/12/2026 · 14:30". El DatePicker entrega la fecha en UTC. */
fun formatDateTime(dateMillis: Long?, hour: Int, minute: Int): String {
    if (dateMillis == null) return ""
    val format = SimpleDateFormat("dd/MM/yyyy", Locale("es", "CO"))
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
    return "${format.format(Date(dateMillis))} · %02d:%02d".format(hour, minute)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SentirDateTimeField(
    label: String,
    dateMillis: Long?,
    hour: Int,
    minute: Int,
    onConfirm: (dateMillis: Long, hour: Int, minute: Int) -> Unit,
    accent: Color,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorText: String = "Selecciona fecha y hora"
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pendingDate by remember { mutableStateOf<Long?>(null) }

    Column(modifier) {
        Box {
            OutlinedTextField(
                value = formatDateTime(dateMillis, hour, minute),
                onValueChange = {},
                readOnly = true,
                label = { Text(label) },
                trailingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
                isError = isError,
                supportingText = { if (isError) Text(errorText) },
                shape = RoundedCornerShape(14.dp),
                colors = sentirFieldColors(accent),
                modifier = Modifier.fillMaxWidth()
            )
            // Capa transparente que captura el toque
            Box(
                Modifier
                    .matchParentSize()
                    .clickable { showDatePicker = true }
            )
        }

        // Atajo útil en una emergencia: poner la fecha y hora actuales
        TextButton(
            onClick = {
                val now = Calendar.getInstance()
                // El DatePicker trabaja con la fecha a medianoche UTC
                val utcDate = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                    clear()
                    set(now[Calendar.YEAR], now[Calendar.MONTH], now[Calendar.DAY_OF_MONTH])
                }
                onConfirm(utcDate.timeInMillis, now[Calendar.HOUR_OF_DAY], now[Calendar.MINUTE])
            }
        ) { Text("Usar fecha y hora actual", color = accent) }
    }

    // 1) Primero la fecha (sin fechas futuras)...
    if (showDatePicker) {
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = dateMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) =
                    utcTimeMillis <= System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    enabled = dateState.selectedDateMillis != null,
                    onClick = {
                        pendingDate = dateState.selectedDateMillis
                        showDatePicker = false
                        showTimePicker = true
                    }
                ) { Text("Siguiente") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) { DatePicker(state = dateState) }
    }

    // 2) ...y luego la hora
    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = hour,
            initialMinute = minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(label) },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDate?.let { onConfirm(it, timeState.hour, timeState.minute) }
                        showTimePicker = false
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") }
            }
        )
    }
}