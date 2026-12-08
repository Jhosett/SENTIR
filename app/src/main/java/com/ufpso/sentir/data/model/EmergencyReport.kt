package com.ufpso.sentir.data.model

enum class EmergencyStatus(val label: String) {
    ACTIVE("Activa"),
    CONTROLLED("Controlada"),
    RESOLVED("Resuelta")
}

data class EmergencyReport(
    val id: String,
    val title: String,          // Ej: "Inundación", "Incendio"
    val description: String,
    val location: String,       // Barrio o zona
    val reportedAt: String,
    val status: EmergencyStatus = EmergencyStatus.ACTIVE
)