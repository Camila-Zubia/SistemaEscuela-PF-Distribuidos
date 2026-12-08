package zubia.camila.sistemaescuela.model

data class AlertaBuzonDTO(
    val idAlerta: String,
    val tipo: String? = null,
    val matricula: String? = null,
    val mensaje: String? = null,
    val fechaEmision: String? = null,
    val leida: Boolean = false
)
