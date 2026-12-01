package zubia.camila.sistemaescuela.model

data class ResolverAvalRequestDTO(
    val idSolicitud: String,
    val idTutor: String,
    val aprobado: Boolean,
    val comentario: String? = null
)