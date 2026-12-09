package com.ufpso.sentir.ui.screens

import android.annotation.SuppressLint

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ufpso.sentir.ui.components.BottomDestination
import com.ufpso.sentir.ui.components.SentirBottomBar
import com.ufpso.sentir.ui.components.SentirTopBar
import com.ufpso.sentir.ui.theme.SENTIRTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// ---------- ESTADO DEL FORMULARIO ----------

enum class DocumentType(val label: String) {
    CC("CC"), TI("TI"), RC("RC"), CE("CE"), PP("PP");

    val isNumericOnly: Boolean
        get() = this == CC || this == TI || this == RC
}

data class ReportFormState(
    // Paso 1
    val fullName: String = "",
    val age: String = "",
    val documentType: DocumentType = DocumentType.CC,
    val documentNumber: String = "",
    // Paso 2
    val zone: String = "",
    val sightingDateMillis: Long? = null,
    val sightingHour: Int = 12,
    val sightingMinute: Int = 0,
    val description: String = "",
    // Paso 3
    val photoUri: Uri? = null,
    val reporterName: String = "",
    val reporterPhone: String = "",
) {
    val isStep1Valid get() = fullName.isNotBlank() && (age.toIntOrNull() in 0..120)
    val isStep2Valid get() = zone.isNotBlank() && sightingDateMillis != null && description.isNotBlank()
    val isStep3Valid get() = reporterName.isNotBlank() && (reporterPhone.length in 7..12)

    /** Texto para mostrar en el campo de fecha, por ejemplo "07/12/2026 · 14:30" */
    val sightingText: String
        get() {
            val millis = sightingDateMillis ?: return ""
            val format = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-CO"))
                .apply { timeZone = TimeZone.getTimeZone("UTC") } // el DatePicker entrega UTC
            return "${format.format(Date(millis))} · %02d:%02d".format(sightingHour, sightingMinute)
        }
}

// ---------- PANTALLA ----------

private val stepTitles = listOf("Datos de la persona", "Descripción", "Foto y contacto")

@SuppressLint("NewApi")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportFormScreen(
    state: ReportFormState,
    onStateChange: (ReportFormState) -> Unit,
    isSubmitting: Boolean,
    onSubmit: () -> Unit,
    onExit: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onBottomDestinationClick: (BottomDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val lastStep = stepTitles.lastIndex
    val scrollState = rememberScrollState()

    var step by rememberSaveable { mutableIntStateOf(0) }
    var showErrors by rememberSaveable { mutableStateOf(value = false) }

    LaunchedEffect(step) {
        scrollState.scrollTo(0)
    }

    val stepValid = when (step) {
        0 -> state.isStep1Valid
        1 -> state.isStep2Valid
        else -> state.isStep3Valid
    }

    fun goBack() {
        if (step > 0) {
            step--
            showErrors = false
        } else {
            onExit()
        }
    }

    fun goNext() {
        if (!stepValid) {
            showErrors = true
            return
        }
        showErrors = false
        if (step < lastStep) step++ else onSubmit()
    }

    // El botón "atrás" del sistema retrocede un paso en vez de salir del formulario
    BackHandler(enabled = !isSubmitting) { goBack() }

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
            // Se oculta cuando el teclado está abierto para ganar espacio
            if (!WindowInsets.isImeVisible) {
                SentirBottomBar(
                    selected = BottomDestination.SEARCH,
                    onDestinationClick = onBottomDestinationClick
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
            ) {
                StepHeader(step = step, total = stepTitles.size, title = stepTitles[step])

                // Contenido del paso actual (con scroll)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (step) {
                        0 -> StepPersonData(state, onStateChange, showErrors)
                        1 -> StepDescription(state, onStateChange, showErrors)
                        else -> StepPhotoAndContact(
                            state = state,
                            onChange = onStateChange,
                            showErrors = showErrors,
                            onDone = ::goNext
                        )
                    }
                }

                // Botones fijos abajo: atrás / siguiente
                Surface(
                    color = colors.background,
                    tonalElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                    ) {
                        OutlinedButton(
                            onClick = ::goBack,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.secondary),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = if (step == 0) "Salir del formulario" else "Paso anterior",
                                tint = colors.secondary
                            )
                        }

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Button(
                                onClick = ::goNext,
                                enabled = !isSubmitting,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (step == lastStep) colors.primary else colors.secondary,
                                    contentColor = if (step == lastStep) colors.onPrimary else colors.onSecondary
                                ),
                                modifier = Modifier
                                    .widthIn(max = 320.dp)
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.dp,
                                        color = if (step == lastStep) colors.onPrimary else colors.onSecondary
                                    )
                                } else {
                                    Text(
                                        text = if (step == lastStep) "Enviar reporte" else "Siguiente",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepHeader(step: Int, total: Int, title: String) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.secondary.copy(alpha = 0.12f)
            ) {
                Text(
                    text = "Reporte · Paso ${step + 1} de $total",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.secondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = "${((step + 1) * 100) / total}%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onBackground.copy(alpha = 0.72f)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground,
            modifier = Modifier.semantics { heading() }
        )
        LinearProgressIndicator(
            progress = { (step + 1) / total.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = colors.secondary,
            trackColor = colors.secondary.copy(alpha = 0.16f),
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
    }
}

// ---------- PASO 1: DATOS DE LA PERSONA ----------

@Composable
private fun StepPersonData(
    state: ReportFormState,
    onChange: (ReportFormState) -> Unit,
    showErrors: Boolean,
) {
    val focusManager = LocalFocusManager.current

    FormField(
        value = state.fullName,
        onValueChange = { onChange(state.copy(fullName = it)) },
        label = "Nombre completo",
        isError = showErrors && state.fullName.isBlank(),
        errorText = "Escribe el nombre de la persona",
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next
        ),
        keyboardActions = KeyboardActions(
            onNext = { focusManager.moveFocus(FocusDirection.Down) }
        )
    )

    FormField(
        value = state.age,
        onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) onChange(state.copy(age = it)) },
        label = "Edad",
        isError = showErrors && (state.age.toIntOrNull() !in 0..120),
        errorText = "Escribe una edad válida (0 a 120)",
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Next
        ),
        keyboardActions = KeyboardActions(
            onNext = { focusManager.moveFocus(FocusDirection.Down) }
        )
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        DocumentTypeDropdown(
            selected = state.documentType,
            onSelected = { newType ->
                val sanitizedDoc = if (newType.isNumericOnly) {
                    state.documentNumber.filter(Char::isDigit)
                } else {
                    state.documentNumber
                }
                onChange(state.copy(documentType = newType, documentNumber = sanitizedDoc))
            },
            modifier = Modifier.weight(0.85f)
        )
        FormField(
            value = state.documentNumber,
            onValueChange = { input ->
                val validChars = if (state.documentType.isNumericOnly) {
                    input.all(Char::isDigit)
                } else {
                    input.all { it.isLetterOrDigit() || it == '-' }
                }
                if (input.length <= 15 && validChars) {
                    onChange(state.copy(documentNumber = input.uppercase()))
                }
            },
            label = "Documento (opcional)",
            modifier = Modifier.weight(1.4f),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (state.documentType.isNumericOnly) {
                    KeyboardType.Number
                } else {
                    KeyboardType.Ascii
                },
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DocumentTypeDropdown(
    selected: DocumentType,
    onSelected: (DocumentType) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(value = false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected.label,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text("Tipo") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DocumentType.entries.forEach { type ->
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

// ---------- PASO 2: DESCRIPCIÓN ----------

@Composable
private fun StepDescription(
    state: ReportFormState,
    onChange: (ReportFormState) -> Unit,
    showErrors: Boolean,
) {
    val focusManager = LocalFocusManager.current

    FormField(
        value = state.zone,
        onValueChange = { onChange(state.copy(zone = it)) },
        label = "Barrio o zona de avistamiento",
        isError = showErrors && state.zone.isBlank(),
        errorText = "Indica dónde fue visto por última vez",
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next
        ),
        keyboardActions = KeyboardActions(
            onNext = { focusManager.clearFocus() }
        )
    )

    SightingDateTimeField(
        state = state,
        onChange = onChange,
        isError = showErrors && state.sightingDateMillis == null
    )

    FormField(
        value = state.description,
        onValueChange = { onChange(state.copy(description = it)) },
        label = "Descripción y rasgos particulares",
        isError = showErrors && state.description.isBlank(),
        errorText = "Agrega una descripción",
        helper = "Ropa, estatura, cicatrices, tatuajes, condiciones médicas...",
        minLines = 4,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SightingDateTimeField(
    state: ReportFormState,
    onChange: (ReportFormState) -> Unit,
    isError: Boolean,
) {
    var showDatePicker by remember { mutableStateOf(value = false) }
    var showTimePicker by remember { mutableStateOf(value = false) }
    var pendingDate by remember { mutableStateOf<Long?>(null) }

    // Campo de solo lectura; una capa transparente encima captura el toque de forma accesible
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = state.sightingText,
            onValueChange = {},
            readOnly = true,
            label = { Text("Fecha y hora del avistamiento") },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Event,
                    contentDescription = "Seleccionar fecha y hora",
                    tint = MaterialTheme.colorScheme.secondary
                )
            },
            isError = isError,
            supportingText = if (isError) {
                { Text("Selecciona fecha y hora") }
            } else {
                null
            },
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            Modifier
                .matchParentSize()
                .clickable(
                    role = Role.Button,
                    onClickLabel = "Seleccionar fecha y hora del avistamiento"
                ) { showDatePicker = true }
        )
    }

    // 1) Primero se elige la fecha...
    if (showDatePicker) {
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = state.sightingDateMillis,
            selectableDates = object : SelectableDates {
                // No permite fechas futuras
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
        ) {
            DatePicker(state = dateState)
        }
    }

    // 2) ...y luego la hora
    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = state.sightingHour,
            initialMinute = state.sightingMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Hora del avistamiento") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onChange(
                            state.copy(
                                sightingDateMillis = pendingDate,
                                sightingHour = timeState.hour,
                                sightingMinute = timeState.minute
                            )
                        )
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

// ---------- PASO 3: FOTO Y CONTACTO ----------

@Composable
private fun StepPhotoAndContact(
    state: ReportFormState,
    onChange: (ReportFormState) -> Unit,
    showErrors: Boolean,
    onDone: () -> Unit,
) {
    val focusManager = LocalFocusManager.current

    PhotoPicker(
        photoUri = state.photoUri,
        onPhotoChange = { onChange(state.copy(photoUri = it)) }
    )

    Spacer(Modifier.height(4.dp))

    Text(
        text = "Datos de quien reporta",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.semantics { heading() }
    )

    FormField(
        value = state.reporterName,
        onValueChange = { onChange(state.copy(reporterName = it)) },
        label = "Tu nombre",
        isError = showErrors && state.reporterName.isBlank(),
        errorText = "Escribe tu nombre",
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next
        ),
        keyboardActions = KeyboardActions(
            onNext = { focusManager.moveFocus(FocusDirection.Down) }
        )
    )

    FormField(
        value = state.reporterPhone,
        onValueChange = { if (it.length <= 12 && it.all(Char::isDigit)) onChange(state.copy(reporterPhone = it)) },
        label = "Teléfono de contacto",
        isError = showErrors && (state.reporterPhone.length !in 7..12),
        errorText = "Escribe un teléfono válido (mínimo 7 dígitos)",
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                focusManager.clearFocus()
                onDone()
            }
        )
    )

    PrivacyNote()
}

@Composable
private fun PhotoPicker(
    photoUri: Uri?,
    onPhotoChange: (Uri?) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val bitmap = rememberBitmap(photoUri)

    // Selector de fotos del sistema: no requiere permisos
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let(onPhotoChange) }

    Text(
        text = "Fotografía de la persona (opcional)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = colors.onBackground,
        modifier = Modifier.semantics { heading() }
    )

    OutlinedCard(
        onClick = {
            launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = colors.secondary.copy(alpha = 0.08f)
        ),
        border = BorderStroke(1.dp, colors.secondary.copy(alpha = 0.35f))
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Foto seleccionada. Toca para cambiar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.secondary.copy(alpha = 0.14f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AddAPhoto,
                                contentDescription = null,
                                tint = colors.secondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Text(
                        text = "Toca para agregar una foto",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface
                    )
                }
            }
        }
    }

    if (photoUri != null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = {
                    launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            ) {
                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Cambiar foto")
            }
            TextButton(
                onClick = { onPhotoChange(null) },
                colors = ButtonDefaults.textButtonColors(contentColor = colors.error)
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Quitar foto")
            }
        }
    }
}

/** Carga la imagen en segundo plano, reducida para no gastar memoria. */
@Composable
private fun rememberBitmap(uri: Uri?): ImageBitmap? {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = uri) {
        value = if (uri == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val options = BitmapFactory.Options().apply { inSampleSize = 4 }
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, options)
                    }?.asImageBitmap()
                }.getOrNull()
            }
        }
    }
    return bitmap
}

@Composable
private fun PrivacyNote() {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.secondary.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, colors.secondary.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = colors.secondary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Tu teléfono se usará únicamente para que quien tenga información pueda comunicarse contigo.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurface,
                lineHeight = 18.sp
            )
        }
    }
}

// ---------- CAMPO REUTILIZABLE ----------

@Composable
private fun fieldColors(): TextFieldColors {
    val colors = MaterialTheme.colorScheme
    val mutedLabel = colors.onSurface.copy(alpha = 0.78f).compositeOver(colors.surface)
    val mutedBorder = colors.onSurface.copy(alpha = 0.34f).compositeOver(colors.surface)

    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = colors.surface,
        unfocusedContainerColor = colors.surface,
        errorContainerColor = colors.surface,
        focusedTextColor = colors.onSurface,
        unfocusedTextColor = colors.onSurface,
        focusedBorderColor = colors.secondary,
        unfocusedBorderColor = mutedBorder,
        focusedLabelColor = colors.secondary,
        unfocusedLabelColor = mutedLabel,
        focusedSupportingTextColor = mutedLabel,
        unfocusedSupportingTextColor = mutedLabel,
        cursorColor = colors.secondary
    )
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorText: String? = null,
    helper: String? = null,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val supporting = if (isError) errorText else helper

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        isError = isError,
        supportingText = supporting?.let { message -> { Text(message) } },
        singleLine = minLines == 1,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = RoundedCornerShape(14.dp),
        colors = fieldColors()
    )
}

// ---------- PREVIEWS ----------

@Preview(showBackground = true)
@Composable
private fun ReportFormLightPreview() {
    SENTIRTheme(darkTheme = false) {
        ReportFormScreen(
            state = ReportFormState(fullName = "Juan Pérez", age = "34"),
            onStateChange = {},
            isSubmitting = false,
            onSubmit = {},
            onExit = {},
            onNotificationsClick = {},
            onProfileClick = {},
            onBottomDestinationClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ReportFormDarkPreview() {
    SENTIRTheme(darkTheme = true) {
        ReportFormScreen(
            state = ReportFormState(),
            onStateChange = {},
            isSubmitting = false,
            onSubmit = {},
            onExit = {},
            onNotificationsClick = {},
            onProfileClick = {},
            onBottomDestinationClick = {}
        )
    }
}
