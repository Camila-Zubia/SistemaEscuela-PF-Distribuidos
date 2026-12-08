package zubia.camila.sistemaescuela.model

// Mismo cuerpo que espera AvalService: { idEntrega, idTutor, aprobado }
data class ResolverAvalRequestDTO(
    val idEntrega: String,
    val idTutor: String,
    val aprobado: Boolean
)
