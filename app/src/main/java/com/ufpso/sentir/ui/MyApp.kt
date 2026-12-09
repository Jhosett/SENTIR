package com.ufpso.sentir.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.ufpso.sentir.ui.components.BottomDestination
import com.ufpso.sentir.ui.keys.*
import com.ufpso.sentir.ui.screens.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ufpso.sentir.ui.viewmodel.AuthViewModel

@Composable
fun MyApp(modifier: Modifier = Modifier) {
    val backStack = remember { mutableStateListOf<Any>(LoginRoute) }
    val authViewModel: AuthViewModel = viewModel()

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

    // Abre el perfil desde cualquier pantalla sin duplicarlo en la cima de la pila
    fun openProfile() {
        if (backStack.lastOrNull() != ProfileRoute) {
            backStack.add(ProfileRoute)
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
                        onProfileClick = ::openProfile,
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
                        onProfileClick = ::openProfile,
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
                        onProfileClick = ::openProfile,
                        onBottomDestinationClick = ::navigateTo
                    )
                }

                is EmergencyRoute -> NavEntry(key) {
                    EmergencyScreen(
                        // Por ahora vacío. Luego vendrá del ViewModel con los datos de Supabase
                        uiState = EmergencyUiState.Success(emptyList()),
                        onNotificationsClick = { /* próximamente */ },
                        onProfileClick = ::openProfile,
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
                        onProfileClick = ::openProfile,
                        onBottomDestinationClick = ::navigateTo
                    )
                }

                is InfoRoute -> NavEntry(key) {
                    InfoScreen(
                        // Por ahora vacío. Luego vendrá del ViewModel con TODOS los reportes de Supabase
                        missingState = InfoListState.Success(emptyList()),
                        emergencyState = InfoListState.Success(emptyList()),
                        onNotificationsClick = { /* próximamente */ },
                        onProfileClick = ::openProfile,
                        onFilterClick = { /* próximamente */ },
                        onMissingClick = { /* próximamente: detalle */ },
                        onEmergencyClick = { /* próximamente: detalle */ },
                        onRetryClick = { /* próximamente: recargar */ },
                        onBottomDestinationClick = ::navigateTo
                    )
                }

                is ProfileRoute -> NavEntry(key) {
                    // Por ahora datos de prueba; luego vendrán del ViewModel / Supabase
                    val profile = remember {
                        UserProfileUi(
                            fullName = "Nombre y Apellidos",
                            roleLabel = "Ciudadanos",
                            phone = "+57 300 000 0000",
                            email = "usuario@correo.com"
                        )
                    }
                    val reports = remember { emptyList<MissingPersonReportUi>() }

                    ProfileScreen(
                        profile = profile,
                        reports = reports,
                        onNotificationsClick = { /* próximamente */ },
                        onProfileClick = ::openProfile,
                        onEditProfileClick = { /* próximamente: backStack.add(EditProfileRoute) */ },
                        onReportClick = { /* próximamente: detalle del reporte */ },
                        onBottomDestinationClick = ::navigateTo
                    )
                }

                is LoginRoute -> NavEntry(key) {
                    LoginScreen(
                        onLogin = { email, password ->
                            authViewModel.login(email, password) {
                                backStack.clear()
                                backStack.add(DashboardRoute)
                            }
                        },
                        loginError = authViewModel.loginError,
                        isLoading = authViewModel.isLoading,
                        onNavigateToRegister = {
                            authViewModel.clearErrors()
                            backStack.add(RegisterRoute)
                        },
                        onGuestClick = { /* por ahora vacío */ }
                    )
                }

                is RegisterRoute -> NavEntry(key) {
                    RegisterScreen(
                        onRegister = { request ->
                            authViewModel.register(request) {
                                backStack.removeLastOrNull() // vuelve al login
                            }
                        },
                        registerError = authViewModel.registerError,
                        isLoading = authViewModel.isLoading,
                        onBackToLogin = {
                            authViewModel.clearErrors()
                            backStack.removeLastOrNull()
                        }
                    )
                }

                else -> error("Ruta desconocida: $key")
            }
        }
    )
}