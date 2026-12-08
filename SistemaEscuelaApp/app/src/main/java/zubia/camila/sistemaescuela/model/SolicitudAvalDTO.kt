package zubia.camila.sistemaescuela.model

data class SolicitudAvalDTO(
    val idEntrega: String? = null,
    val idTutor: String? = null,
    val idTarea: String? = null,
    val idCurso: String? = null,
    val matricula: String? = null,
    val estado: String? = null,
    val fechaSolicitud: String? = null
) {
    val descripcion: String?
        get() = if (idTarea == null && idCurso == null) null
        else "Tarea ${idTarea ?: "?"} · Curso ${idCurso ?: "?"}"
}
