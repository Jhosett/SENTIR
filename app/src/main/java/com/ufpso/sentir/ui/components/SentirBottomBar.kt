package com.ufpso.sentir.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomDestination(val label: String, val icon: ImageVector) {
    HOME("Inicio", Icons.Default.Home),
    SEARCH("Búsqueda", Icons.Default.Search),
    EMERGENCY("Emergencia", Icons.Default.Emergency),
    INFO("Info", Icons.Default.Info)
}

@Composable
fun SentirBottomBar(
    selected: BottomDestination,
    onDestinationClick: (BottomDestination) -> Unit
) {
    NavigationBar {
        BottomDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = destination == selected,
                onClick = { onDestinationClick(destination) },
                icon = { Icon(destination.icon, contentDescription = destination.label) },
                label = { Text(destination.label) }
            )
        }
    }
}