package zubia.camila.sistemaescuela.model

data class CrearConversacionRequestDTO(
    val idRemitente: String,
    val idDestinatario: String,
    val mensajeInicial: String? = null
)