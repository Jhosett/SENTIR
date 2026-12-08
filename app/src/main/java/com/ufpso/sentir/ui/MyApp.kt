package com.ufpso.sentir.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.ufpso.sentir.ui.components.BottomDestination
import com.ufpso.sentir.ui.keys.*
import com.ufpso.sentir.ui.screens.*
import androidx.compose.runtime.*

@Composable
fun MyApp(modifier: Modifier = Modifier) {
    val backStack = remember {
        mutableStateListOf<Any>(DashboardRoute) // empieza en el dashboard
    }

    // Navegación de la barra inferior: limpia la pila y va al destino
    fun navigateTo(destination: BottomDestination) {
        val route: Any = when (destination) {
            BottomDestination.HOME -> DashboardRoute
            BottomDestination.SEARCH -> SearchRoute
            BottomDestination.EMERGENCY -> EmergencyRoute
            BottomDestination.INFO -> InfoRoute
        }
        if (backStack.lastOrNull() != route) {
            backStack.clear()
            if (route != DashboardRoute) backStack.add(DashboardRoute)
            backStack.add(route)
        }
    }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {
                is DashboardRoute -> NavEntry(key) {
                    DashboardScreen(
                        onNotificationsClick = { /* próximamente */ },
                        onProfileClick = { /* próximamente */ },
                        onMissingPersonsClick = { backStack.add(MissingPersonsRoute) },
                        onEmergencyStatusClick = { backStack.add(EmergencyRoute) },
                        onBottomDestinationClick = ::navigateTo
                    )
                }

                is SearchRoute -> NavEntry(key) {
                    SearchScreen(
                        // Por ahora vacío. Luego vendrá del ViewModel con los datos de Supabase
                        uiState = SearchUiState.Success(emptyList()),
                        onNotificationsClick = { /* próximamente */ },
                        onProfileClick = { /* próximamente */ },
                        onFilterClick = { /* próximamente */ },
                        onReportClick = { backStack.add(ReportMissingPersonRoute) },
                        onReportItemClick = { /* próximamente: detalle */ },
                        onRetryClick = { /* próximamente: recargar */ },
                        onBottomDestinationClick = ::navigateTo
                    )
                }

                is ReportMissingPersonRoute -> NavEntry(key) {
                    var form by remember { mutableStateOf(ReportFormState()) }

                    ReportFormScreen(
                        state = form,
                        onStateChange = { form = it },
                        isSubmitting = false, // luego vendrá del ViewModel
                        onSubmit = {
                            // próximamente: enviar `form` a Supabase
                            backStack.removeLastOrNull()
                        },
                        onExit = { backStack.removeLastOrNull() },
                        onNotificationsClick = { /* próximamente */ },
                        onProfileClick = { /* próximamente */ },
                        onBottomDestinationClick = ::navigateTo
                    )
                }

                is EmergencyRoute -> NavEntry(key) {
                    EmergencyScreen(
                        // Por ahora vacío. Luego vendrá del ViewModel con los datos de Supabase
                        uiState = EmergencyUiState.Success(emptyList()),
                        onNotificationsClick = { /* próximamente */ },
                        onProfileClick = { /* próximamente */ },
                        onFilterClick = { /* próximamente */ },
                        onReportClick = { backStack.add(ReportEmergencyRoute) },
                        onReportItemClick = { /* próximamente: detalle */ },
                        onRetryClick = { /* próximamente: recargar */ },
                        onBottomDestinationClick = ::navigateTo
                    )
                }

                is ReportEmergencyRoute -> NavEntry(key) {
                    var form by remember { mutableStateOf(EmergencyFormState()) }

                    EmergencyFormScreen(
                        state = form,
                        onStateChange = { form = it },
                        isSubmitting = false, // luego vendrá del ViewModel
                        onSubmit = {
                            // próximamente: enviar `form` a Supabase
                            backStack.removeLastOrNull()
                        },
                        onExit = { backStack.removeLastOrNull() },
                        onNotificationsClick = { /* próximamente */ },
                        onProfileClick = { /* próximamente */ },
                        onBottomDestinationClick = ::navigateTo
                    )
                }

                // Las demás pantallas las iremos agregando aquí:
                // is SearchRoute -> NavEntry(key) { SearchScreen(...) }
                // is MissingPersonsRoute -> NavEntry(key) { MissingPersonsScreen(...) }

                else -> error("Ruta desconocida: $key")
            }
        }
    )
}