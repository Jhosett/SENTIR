package com.ufpso.sentir.data.model

enum class ReportStatus(val label: String) {
    MISSING("En búsqueda"),
    FOUND("Encontrado")
}

data class MissingPersonReport(
    val id: String,
    val fullName: String,
    val description: String,
    val lastSeenLocation: String,
    val reportedAt: String,
    val photoUrl: String? = null,
    val status: ReportStatus = ReportStatus.MISSING,
    val age: Int? = null
)