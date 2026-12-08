package zubia.camila.sistemaescuela.model

// Mismo cuerpo que espera MensajeriaService: { idTutor, numEmpleado, matricula }
data class CrearConversacionRequestDTO(
    val idTutor: String,
    val numEmpleado: String,
    val matricula: String
)
