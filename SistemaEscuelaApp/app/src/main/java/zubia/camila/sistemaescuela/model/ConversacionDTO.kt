package zubia.camila.sistemaescuela.model

data class ConversacionDTO(
    val idConversacion: String,
    val titulo: String? = null,
    val ultimoMensaje: String? = null
)