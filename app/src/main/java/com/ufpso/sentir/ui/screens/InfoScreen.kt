package com.ufpso.sentir.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ufpso.sentir.data.model.EmergencyReport
import com.ufpso.sentir.data.model.EmergencyStatus
import com.ufpso.sentir.data.model.MissingPersonReport
import com.ufpso.sentir.data.model.ReportStatus
import com.ufpso.sentir.ui.components.BottomDestination
import com.ufpso.sentir.ui.components.EmergencyStatusChip
import com.ufpso.sentir.ui.components.MissingStatusChip
import com.ufpso.sentir.ui.components.SentirBottomBar
import com.ufpso.sentir.ui.components.SentirTopBar
import com.ufpso.sentir.ui.components.StateMessage
import com.ufpso.sentir.ui.theme.SENTIRTheme

// ---------- ESTADOS ----------

enum class InfoTab(val label: String) {
    MISSING("Desaparecidos"),
    EMERGENCIES("Emergencias")
}

/** Estado de una lista. El ViewModel emitirá uno por cada pestaña. */
sealed interface InfoListState<out T> {
    data object Loading : InfoListState<Nothing>
    data class Success<T>(val items: List<T>) : InfoListState<T>
    data class Error(val message: String) : InfoListState<Nothing>
}

// ---------- PANTALLA ----------

@Composable
fun InfoScreen(
    missingState: InfoListState<MissingPersonReport>,
    emergencyState: InfoListState<EmergencyReport>,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onFilterClick: () -> Unit,
    onMissingClick: (MissingPersonReport) -> Unit,
    onEmergencyClick: (EmergencyReport) -> Unit,
    onRetryClick: () -> Unit,
    onBottomDestinationClick: (BottomDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    // Sobreviven a rotaciones de pantalla
    var tab by rememberSaveable { mutableStateOf(InfoTab.MISSING) }
    var query by rememberSaveable { mutableStateOf("") }

    // Azul para búsqueda de personas, rojo para emergencias
    val accent = if (tab == InfoTab.MISSING) colors.secondary else colors.primary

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
            SentirBottomBar(
                selected = BottomDestination.INFO,
                onDestinationClick = onBottomDestinationClick
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Encabezado
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Consultar información",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground
                )
                IconButton(onClick = onFilterClick) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filtrar",
                        tint = accent
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp),
                color = colors.outlineVariant
            )

            SearchField(
                query = query,
                onQueryChange = { query = it },
                accent = accent,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp)
            )

            TabSelector(
                selected = tab,
                onSelected = { tab = it },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            // Contenido según la pestaña
            when (tab) {
                InfoTab.MISSING -> ListContent(
                    state = missingState,
                    query = query,
                    accent = accent,
                    matches = { r, q ->
                        r.fullName.contains(q, ignoreCase = true) ||
                                r.lastSeenLocation.contains(q, ignoreCase = true)
                    },
                    itemKey = { it.id },
                    errorTitle = "No pudimos cargar los reportes",
                    emptyTitle = "Aún no hay personas reportadas",
                    emptyMessage = "Los reportes de personas desaparecidas aparecerán aquí.",
                    onRetryClick = onRetryClick
                ) { report ->
                    MissingInfoCard(report = report, onClick = { onMissingClick(report) })
                }

                InfoTab.EMERGENCIES -> ListContent(
                    state = emergencyState,
                    query = query,
                    accent = accent,
                    matches = { r, q ->
                        r.title.contains(q, ignoreCase = true) ||
                                r.location.contains(q, ignoreCase = true) ||
                                r.description.contains(q, ignoreCase = true)
                    },
                    itemKey = { it.id },
                    errorTitle = "No pudimos cargar las emergencias",
                    emptyTitle = "Sin emergencias reportadas",
                    emptyMessage = "Cuando alguien reporte una emergencia, aparecerá aquí.",
                    onRetryClick = onRetryClick
                ) { report ->
                    EmergencyInfoCard(report = report, onClick = { onEmergencyClick(report) })
                }
            }
        }
    }
}

// ---------- BUSCADOR Y PESTAÑAS ----------

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    accent: Color,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text("Buscar") },
        placeholder = { Text("Nombre, lugar o tipo...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Borrar búsqueda")
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            focusedLabelColor = accent,
            focusedLeadingIconColor = accent,
            cursorColor = accent
        )
    )
}

@Composable
private fun TabSelector(
    selected: InfoTab,
    onSelected: (InfoTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        InfoTab.entries.forEach { tab ->
            val isMissing = tab == InfoTab.MISSING
            val accent = if (isMissing) colors.secondary else colors.primary
            val container = if (isMissing) colors.secondaryContainer else colors.primaryContainer
            val onContainer = if (isMissing) colors.onSecondaryContainer else colors.onPrimaryContainer

            FilterChip(
                selected = tab == selected,
                onClick = { onSelected(tab) },
                modifier = Modifier.weight(1f),
                label = {
                    Text(
                        text = tab.label,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = container,
                    selectedLabelColor = onContainer
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = tab == selected,
                    borderColor = colors.outlineVariant,
                    selectedBorderColor = accent
                )
            )
        }
    }
}

// ---------- LISTA GENÉRICA (sirve para las dos pestañas) ----------

@Composable
private fun <T> ListContent(
    state: InfoListState<T>,
    query: String,
    accent: Color,
    matches: (item: T, query: String) -> Boolean,
    itemKey: (T) -> String,
    errorTitle: String,
    emptyTitle: String,
    emptyMessage: String,
    onRetryClick: () -> Unit,
    itemContent: @Composable (T) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    when (state) {
        is InfoListState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = accent)
        }

        is InfoListState.Error -> StateMessage(
            icon = Icons.Default.Warning,
            title = errorTitle,
            message = state.message,
            iconTint = colors.error
        ) {
            Button(
                onClick = onRetryClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = if (accent == colors.primary) colors.onPrimary else colors.onSecondary
                )
            ) { Text("Reintentar") }
        }

        is InfoListState.Success -> {
            val filtered = remember(state.items, query) {
                val q = query.trim()
                if (q.isEmpty()) state.items else state.items.filter { matches(it, q) }
            }

            when {
                state.items.isEmpty() -> StateMessage(
                    icon = Icons.Default.CheckCircle,
                    title = emptyTitle,
                    message = emptyMessage,
                    iconTint = colors.tertiary
                )

                filtered.isEmpty() -> StateMessage(
                    icon = Icons.Default.SearchOff,
                    title = "Sin resultados",
                    message = "No encontramos nada para \"${query.trim()}\". Prueba con otra palabra.",
                    iconTint = accent
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(items = filtered, key = itemKey) { item -> itemContent(item) }
                }
            }
        }
    }
}

// ---------- TARJETAS ----------

@Composable
private fun MissingInfoCard(
    report: MissingPersonReport,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.elevatedCardElevation(),
        border = BorderStroke(1.dp, colors.secondary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Foto. Cuando uses Supabase Storage, aquí va AsyncImage (Coil) con report.photoUrl
            Surface(
                modifier = Modifier.size(84.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.secondaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = colors.onSecondaryContainer,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = report.fullName + (report.age?.let { ", $it" } ?: ""),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = colors.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${report.lastSeenLocation} · ${report.reportedAt}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                MissingStatusChip(status = report.status)
            }
        }
    }
}

@Composable
private fun EmergencyInfoCard(
    report: EmergencyReport,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.elevatedCardElevation(),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = report.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                EmergencyStatusChip(status = report.status)
            }

            Text(
                text = report.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Caja de ubicación, como en tu boceto
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.primaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${report.location} · ${report.reportedAt}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ---------- PREVIEWS ----------

private val sampleMissing = listOf(
    MissingPersonReport(
        id = "1", fullName = "Juan Pérez Gómez", age = 34,
        description = "Camiseta azul y jeans.", lastSeenLocation = "Cúcuta",
        reportedAt = "Hace 2 h"
    ),
    MissingPersonReport(
        id = "2", fullName = "María Rodríguez", age = 71,
        description = "Usa bastón y lentes.", lastSeenLocation = "Villa del Rosario",
        reportedAt = "Hace 5 h", status = ReportStatus.FOUND
    )
)

private val sampleEmergencies = listOf(
    EmergencyReport(
        id = "1", title = "Inundación",
        description = "Desbordamiento del río. Varias viviendas afectadas.",
        location = "Barrio La Playa", reportedAt = "Hace 30 min"
    ),
    EmergencyReport(
        id = "2", title = "Incendio forestal",
        description = "Humo visible desde la vía principal.",
        location = "Vereda El Carmen", reportedAt = "Hace 3 h",
        status = EmergencyStatus.CONTROLLED
    )
)

@Preview(showBackground = true)
@Composable
private fun InfoScreenLightPreview() {
    SENTIRTheme(darkTheme = false) {
        InfoScreen(
            missingState = InfoListState.Success(sampleMissing),
            emergencyState = InfoListState.Success(sampleEmergencies),
            onNotificationsClick = {}, onProfileClick = {}, onFilterClick = {},
            onMissingClick = {}, onEmergencyClick = {}, onRetryClick = {},
            onBottomDestinationClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun InfoScreenDarkPreview() {
    SENTIRTheme(darkTheme = true) {
        InfoScreen(
            missingState = InfoListState.Success(sampleMissing),
            emergencyState = InfoListState.Success(sampleEmergencies),
            onNotificationsClick = {}, onProfileClick = {}, onFilterClick = {},
            onMissingClick = {}, onEmergencyClick = {}, onRetryClick = {},
            onBottomDestinationClick = {}
        )
    }
}