package zubia.camila.sistemaescuela.model

data class ConversacionDTO(
    val idConversacion: String,
    val idTutor: String? = null,
    val numEmpleado: String? = null,
    val matricula: String? = null,
    val ultimoMensaje: String? = null,
    val noLeidosTutor: Int = 0
) {
    val titulo: String
        get() = "Profesor ${numEmpleado ?: "?"} · Alumno ${matricula ?: "?"}"
}
