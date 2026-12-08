package com.ufpso.sentir.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ufpso.sentir.data.model.EmergencyReport
import com.ufpso.sentir.data.model.EmergencyStatus
import com.ufpso.sentir.ui.components.BottomDestination
import com.ufpso.sentir.ui.components.SentirBottomBar
import com.ufpso.sentir.ui.components.SentirTopBar
import com.ufpso.sentir.ui.components.StateMessage
import com.ufpso.sentir.ui.theme.SENTIRTheme

/** Estados de la pantalla. El ViewModel con Supabase emitirá uno de estos. */
sealed interface EmergencyUiState {
    data object Loading : EmergencyUiState
    data class Success(val reports: List<EmergencyReport>) : EmergencyUiState
    data class Error(val message: String) : EmergencyUiState
}

@Composable
fun EmergencyScreen(
    uiState: EmergencyUiState,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onFilterClick: () -> Unit,
    onReportClick: () -> Unit,
    onReportItemClick: (EmergencyReport) -> Unit,
    onRetryClick: () -> Unit,
    onBottomDestinationClick: (BottomDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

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
                selected = BottomDestination.EMERGENCY,
                onDestinationClick = onBottomDestinationClick
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onReportClick,
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Reportar", fontWeight = FontWeight.SemiBold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Lista de Emergencias",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground
                )
                IconButton(onClick = onFilterClick) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filtrar emergencias",
                        tint = colors.primary
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp),
                color = colors.outlineVariant
            )

            when (uiState) {
                is EmergencyUiState.Loading -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colors.primary)
                }

                is EmergencyUiState.Error -> StateMessage(
                    icon = Icons.Default.Warning,
                    title = "No pudimos cargar las emergencias",
                    message = uiState.message,
                    iconTint = colors.error
                ) {
                    Button(
                        onClick = onRetryClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        )
                    ) { Text("Reintentar") }
                }

                is EmergencyUiState.Success -> {
                    if (uiState.reports.isEmpty()) {
                        // Verde: no hay emergencias = estado seguro
                        StateMessage(
                            icon = Icons.Default.CheckCircle,
                            title = "Sin emergencias reportadas",
                            message = "Cuando alguien reporte una emergencia, aparecerá aquí.",
                            iconTint = colors.tertiary
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            // El padding inferior evita que el botón tape la última tarjeta
                            contentPadding = PaddingValues(
                                start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(items = uiState.reports, key = { it.id }) { report ->
                                EmergencyCard(
                                    report = report,
                                    onClick = { onReportItemClick(report) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmergencyCard(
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
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = colors.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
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

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${report.location} · ${report.reportedAt}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Rojo = activa, azul = controlada, verde = resuelta */
@Composable
private fun EmergencyStatusChip(status: EmergencyStatus) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (status) {
        EmergencyStatus.ACTIVE -> colors.primaryContainer to colors.onPrimaryContainer
        EmergencyStatus.CONTROLLED -> colors.secondaryContainer to colors.onSecondaryContainer
        EmergencyStatus.RESOLVED -> colors.tertiaryContainer to colors.onTertiaryContainer
    }

    Surface(shape = RoundedCornerShape(50), color = container) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = content,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

// ---------- PREVIEWS ----------

private val sampleEmergencies = listOf(
    EmergencyReport(
        id = "1",
        title = "Inundación",
        description = "Desbordamiento del río. Varias viviendas afectadas y calles bloqueadas.",
        location = "Barrio La Playa",
        reportedAt = "Hace 30 min"
    ),
    EmergencyReport(
        id = "2",
        title = "Incendio forestal",
        description = "Humo visible desde la vía principal. Bomberos en el sitio.",
        location = "Vereda El Carmen",
        reportedAt = "Hace 3 h",
        status = EmergencyStatus.CONTROLLED
    ),
    EmergencyReport(
        id = "3",
        title = "Deslizamiento",
        description = "Derrumbe parcial sobre la carretera. Ya fue despejada.",
        location = "Sector Alto Viento",
        reportedAt = "Ayer",
        status = EmergencyStatus.RESOLVED
    )
)

@Preview(showBackground = true)
@Composable
private fun EmergencyScreenLightPreview() {
    SENTIRTheme(darkTheme = false) {
        EmergencyScreen(
            uiState = EmergencyUiState.Success(sampleEmergencies),
            onNotificationsClick = {}, onProfileClick = {}, onFilterClick = {},
            onReportClick = {}, onReportItemClick = {}, onRetryClick = {},
            onBottomDestinationClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmergencyScreenDarkPreview() {
    SENTIRTheme(darkTheme = true) {
        EmergencyScreen(
            uiState = EmergencyUiState.Success(sampleEmergencies),
            onNotificationsClick = {}, onProfileClick = {}, onFilterClick = {},
            onReportClick = {}, onReportItemClick = {}, onRetryClick = {},
            onBottomDestinationClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmergencyScreenEmptyPreview() {
    SENTIRTheme {
        EmergencyScreen(
            uiState = EmergencyUiState.Success(emptyList()),
            onNotificationsClick = {}, onProfileClick = {}, onFilterClick = {},
            onReportClick = {}, onReportItemClick = {}, onRetryClick = {},
            onBottomDestinationClick = {}
        )
    }
}