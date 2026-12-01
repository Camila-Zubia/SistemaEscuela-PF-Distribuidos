package zubia.camila.sistemaescuela.model

data class AlertaBuzonDTO(
    val idAlerta: String,
    val idTutor: String? = null,
    val matricula: String? = null,
    val titulo: String? = null,
    val mensaje: String? = null,
    val leida: Boolean = false
)