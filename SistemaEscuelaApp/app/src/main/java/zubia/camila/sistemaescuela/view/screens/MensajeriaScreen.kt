package zubia.camila.sistemaescuela.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import zubia.camila.sistemaescuela.model.ConversacionDTO
import zubia.camila.sistemaescuela.model.CrearConversacionRequestDTO
import zubia.camila.sistemaescuela.model.ErrorApiDTO
import zubia.camila.sistemaescuela.model.MensajeDTO
import zubia.camila.sistemaescuela.view.components.EstadoCargando
import zubia.camila.sistemaescuela.view.components.TarjetaContenedora
import zubia.camila.sistemaescuela.view.components.TarjetaErrorGateway
import zubia.camila.sistemaescuela.ui.theme.Typography
import zubia.camila.sistemaescuela.view.components.BotonPrincipal

data class MensajeriaUiState(
    val cargando: Boolean = false,
    val enviando: Boolean = false,
    val conversaciones: List<ConversacionDTO> = emptyList(),
    val conversacionActiva: ConversacionDTO? = null,
    val mensajes: List<MensajeDTO> = emptyList(),
    val errorApi: ErrorApiDTO? = null,
    val errorRed: String? = null
)

@Composable
fun MensajeriaScreen(
    innerPadding: PaddingValues,
    idUsuario: String,
    uiState: MensajeriaUiState,
    onVolver: () -> Unit,
    onRecargar: () -> Unit,
    onSeleccionarConversacion: (ConversacionDTO) -> Unit,
    onEnviarMensaje: (CrearConversacionRequestDTO) -> Unit
) {
    var destinatario by remember { mutableStateOf("") }
    var textoMensaje by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .background(MaterialTheme.colorScheme.background)
            .padding(15.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Mensajería", style = Typography.headlineLarge)
            TextButton(onClick = onVolver) {
                Text("Volver", color = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(Modifier.height(12.dp))

        // Caja para enviar nuevo mensaje / iniciar conversación
        TarjetaContenedora {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = uiState.conversacionActiva?.let {
                        "Enviar en: ${it.titulo ?: it.idConversacion}"
                    } ?: "Nuevo mensaje",
                    style = Typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondary
                )

                if (uiState.conversacionActiva == null) {
                    Spacer(Modifier.height(8.dp))
                    TextField(
                        value = destinatario,
                        onValueChange = { destinatario = it },
                        placeholder = { Text("ID destinatario (ej. DOC01)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)),
                        singleLine = true,
                        colors = TextFieldDefaults.colors()
                    )
                }

                Spacer(Modifier.height(8.dp))
                TextField(
                    value = textoMensaje,
                    onValueChange = { textoMensaje = it },
                    placeholder = { Text("Escribe tu mensaje...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    singleLine = true,
                    colors = TextFieldDefaults.colors()
                )

                Spacer(Modifier.height(12.dp))
                BotonPrincipal(
                    texto = if (uiState.enviando) "Enviando..." else "Enviar mensaje",
                    onClick = {
                        val destinoFinal = uiState.conversacionActiva?.idConversacion
                            ?: destinatario.trim()
                        if (destinoFinal.isNotBlank() && textoMensaje.isNotBlank()) {
                            onEnviarMensaje(
                                CrearConversacionRequestDTO(
                                    idRemitente = idUsuario,
                                    idDestinatario = destinoFinal,
                                    mensajeInicial = textoMensaje.trim()
                                )
                            )
                            textoMensaje = ""
                        }
                    }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        when {
            uiState.cargando -> EstadoCargando()
            uiState.errorApi != null || uiState.errorRed != null -> {
                TarjetaErrorGateway(
                    titulo = "Error al cargar mensajería",
                    errorApi = uiState.errorApi,
                    detalleRed = uiState.errorRed,
                    onReintentar = onRecargar
                )
            }
            uiState.conversacionActiva != null -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mensajes (${uiState.mensajes.size})",
                        style = Typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onRecargar) {
                        Text("Ver conversaciones", color = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.mensajes, key = { it.idMensaje ?: it.hashCode().toString() }) { msg ->
                        TarjetaContenedora {
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    text = msg.idRemitente ?: "Usuario",
                                    style = Typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = msg.contenido,
                                    style = Typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondary
                                )
                            }
                        }
                    }
                }
            }
            else -> {
                Text(
                    text = "Conversaciones",
                    style = Typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.conversaciones, key = { it.idConversacion }) { conv ->
                        TarjetaContenedora(onClick = { onSeleccionarConversacion(conv) }) {
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    text = conv.titulo ?: conv.idConversacion,
                                    style = Typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondary
                                )
                                conv.ultimoMensaje?.let { ultimo ->
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = ultimo,
                                        style = Typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}