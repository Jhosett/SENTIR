package com.ufpso.sentir.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ufpso.sentir.data.model.EmergencyStatus
import com.ufpso.sentir.data.model.ReportStatus

/** Rojo = en búsqueda (alerta), verde = encontrado (estado seguro) */
@Composable
fun MissingStatusChip(status: ReportStatus) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (status) {
        ReportStatus.MISSING -> colors.primaryContainer to colors.onPrimaryContainer
        ReportStatus.FOUND -> colors.tertiaryContainer to colors.onTertiaryContainer
    }
    StatusChipBase(status.label, container, content)
}

/** Rojo = activa, azul = controlada, verde = resuelta */
@Composable
fun EmergencyStatusChip(status: EmergencyStatus) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (status) {
        EmergencyStatus.ACTIVE -> colors.primaryContainer to colors.onPrimaryContainer
        EmergencyStatus.CONTROLLED -> colors.secondaryContainer to colors.onSecondaryContainer
        EmergencyStatus.RESOLVED -> colors.tertiaryContainer to colors.onTertiaryContainer
    }
    StatusChipBase(status.label, container, content)
}

@Composable
private fun StatusChipBase(
    text: String,
    container: androidx.compose.ui.graphics.Color,
    content: androidx.compose.ui.graphics.Color
) {
    Surface(shape = RoundedCornerShape(50), color = container) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = content,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}