package zubia.camila.sistemaescuela.model

data class MensajeDTO(
    val idMensaje: String? = null,
    val idConversacion: String? = null,
    val idRemitente: String? = null,
    val contenido: String,
    val fechaEnvio: String? = null
)