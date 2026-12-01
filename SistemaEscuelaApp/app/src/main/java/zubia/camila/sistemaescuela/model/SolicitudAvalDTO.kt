package zubia.camila.sistemaescuela.model

data class SolicitudAvalDTO(
    val idSolicitud: String? = null,
    val idEntrega: String? = null,
    val idTutor: String? = null,
    val matricula: String? = null,
    val estado: String? = null,
    val descripcion: String? = null
)