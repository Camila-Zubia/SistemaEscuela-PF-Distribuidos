package zubia.camila.sistemaescuela.model

data class MensajeDTO(
    val idMensaje: String? = null,
    val idConversacion: String? = null,
    val emisor: String? = null,
    val contenido: String,
    val fechaHora: String? = null,
    val estadoMensaje: String? = null
)
