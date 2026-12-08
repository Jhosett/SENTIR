package com.ufpso.sentir.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ufpso.sentir.data.model.MissingPersonReport
import com.ufpso.sentir.data.model.ReportStatus
import com.ufpso.sentir.ui.components.BottomDestination
import com.ufpso.sentir.ui.components.SentirBottomBar
import com.ufpso.sentir.ui.components.SentirTopBar
import com.ufpso.sentir.ui.theme.SENTIRTheme

/**
 * Los 3 estados posibles de la pantalla.
 * Cuando conectes la API, tu ViewModel solo tendrá que emitir uno de estos.
 */
sealed interface SearchUiState {
    data object Loading : SearchUiState
    data class Success(val reports: List<MissingPersonReport>) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

@Composable
fun SearchScreen(
    uiState: SearchUiState,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onFilterClick: () -> Unit,
    onReportClick: () -> Unit,
    onReportItemClick: (MissingPersonReport) -> Unit,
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
                selected = BottomDestination.SEARCH,
                onDestinationClick = onBottomDestinationClick
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onReportClick,
                containerColor = colors.secondary,
                contentColor = colors.onSecondary,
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
            // Encabezado: título + botón de filtros
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Lista de Reportes",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground
                )
                IconButton(onClick = onFilterClick) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filtrar reportes",
                        tint = colors.secondary
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp),
                color = colors.outlineVariant
            )

            // Contenido según el estado
            when (uiState) {
                is SearchUiState.Loading -> LoadingContent()

                is SearchUiState.Error -> ErrorContent(
                    message = uiState.message,
                    onRetryClick = onRetryClick
                )

                is SearchUiState.Success -> {
                    if (uiState.reports.isEmpty()) {
                        EmptyContent()
                    } else {
                        ReportsList(
                            reports = uiState.reports,
                            onReportItemClick = onReportItemClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportsList(
    reports: List<MissingPersonReport>,
    onReportItemClick: (MissingPersonReport) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        // El padding inferior evita que el botón "Reportar" tape la última tarjeta
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(items = reports, key = { it.id }) { report ->
            ReportCard(report = report, onClick = { onReportItemClick(report) })
        }
    }
}

@Composable
private fun ReportCard(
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
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Avatar. Cuando tengas fotos reales, aquí va AsyncImage (librería Coil)
            // usando report.photoUrl
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = colors.secondaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = colors.onSecondaryContainer,
                        modifier = Modifier.size(36.dp)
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
                        text = report.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    StatusChip(status = report.status)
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
                        tint = colors.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${report.lastSeenLocation} · ${report.reportedAt}",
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

/** Rojo = desaparecida (alerta), verde = encontrada (estado seguro) */
@Composable
private fun StatusChip(status: ReportStatus) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (status) {
        ReportStatus.MISSING -> colors.primaryContainer to colors.onPrimaryContainer
        ReportStatus.FOUND -> colors.tertiaryContainer to colors.onTertiaryContainer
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

@Composable
private fun LoadingContent() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
private fun EmptyContent() {
    StateMessage(
        icon = Icons.Default.SearchOff,
        title = "Aún no hay reportes",
        message = "Cuando se registre una persona desaparecida, aparecerá aquí.",
        iconTint = MaterialTheme.colorScheme.secondary
    )
}

@Composable
private fun ErrorContent(message: String, onRetryClick: () -> Unit) {
    StateMessage(
        icon = Icons.Default.Warning,
        title = "No pudimos cargar los reportes",
        message = message,
        iconTint = MaterialTheme.colorScheme.error
    ) {
        Button(
            onClick = onRetryClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        ) {
            Text("Reintentar")
        }
    }
}

@Composable
private fun StateMessage(
    icon: ImageVector,
    title: String,
    message: String,
    iconTint: androidx.compose.ui.graphics.Color,
    action: @Composable (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(Modifier.height(16.dp))
            action()
        }
    }
}

// ---------- PREVIEWS ----------

private val sampleReports = listOf(
    MissingPersonReport(
        id = "1",
        fullName = "Juan Pérez Gómez",
        description = "Mide 1.70 m, cabello negro, camiseta azul y jeans. Visto por última vez cerca del parque.",
        lastSeenLocation = "Cúcuta",
        reportedAt = "Hace 2 h"
    ),
    MissingPersonReport(
        id = "2",
        fullName = "María Rodríguez",
        description = "Adulta mayor, usa bastón y lentes. Puede estar desorientada.",
        lastSeenLocation = "Villa del Rosario",
        reportedAt = "Hace 5 h",
        status = ReportStatus.FOUND
    )
)

@Preview(showBackground = true)
@Composable
private fun SearchScreenLightPreview() {
    SENTIRTheme(darkTheme = false) {
        SearchScreen(
            uiState = SearchUiState.Success(sampleReports),
            onNotificationsClick = {}, onProfileClick = {}, onFilterClick = {},
            onReportClick = {}, onReportItemClick = {}, onRetryClick = {},
            onBottomDestinationClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenDarkPreview() {
    SENTIRTheme(darkTheme = true) {
        SearchScreen(
            uiState = SearchUiState.Success(sampleReports),
            onNotificationsClick = {}, onProfileClick = {}, onFilterClick = {},
            onReportClick = {}, onReportItemClick = {}, onRetryClick = {},
            onBottomDestinationClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenEmptyPreview() {
    SENTIRTheme {
        SearchScreen(
            uiState = SearchUiState.Success(emptyList()),
            onNotificationsClick = {}, onProfileClick = {}, onFilterClick = {},
            onReportClick = {}, onReportItemClick = {}, onRetryClick = {},
            onBottomDestinationClick = {}
        )
    }
}