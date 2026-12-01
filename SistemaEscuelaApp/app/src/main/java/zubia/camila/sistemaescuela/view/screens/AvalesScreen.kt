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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import zubia.camila.sistemaescuela.model.ErrorApiDTO
import zubia.camila.sistemaescuela.model.ResolverAvalRequestDTO
import zubia.camila.sistemaescuela.model.SolicitudAvalDTO
import zubia.camila.sistemaescuela.ui.theme.Botones
import zubia.camila.sistemaescuela.view.components.EstadoCargando
import zubia.camila.sistemaescuela.view.components.EtiquetaEstado
import zubia.camila.sistemaescuela.view.components.TarjetaContenedora
import zubia.camila.sistemaescuela.view.components.TarjetaErrorGateway
import zubia.camila.sistemaescuela.ui.theme.Typography

data class AvalesUiState(
    val cargando: Boolean = false,
    val enviandoResolucion: Boolean = false,
    val solicitudes: List<SolicitudAvalDTO> = emptyList(),
    val errorApi: ErrorApiDTO? = null,
    val errorRed: String? = null,
    val mensajeFeedback: String? = null
)

@Composable
fun AvalesScreen(
    innerPadding: PaddingValues,
    idTutor: String,
    uiState: AvalesUiState,
    onVolver: () -> Unit,
    onRecargar: () -> Unit,
    onResolverSolicitud: (ResolverAvalRequestDTO) -> Unit
) {
    var comentario by remember { mutableStateOf("") }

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
            Text("Avales", style = Typography.headlineLarge)
            TextButton(onClick = onVolver) {
                Text("Volver", color = MaterialTheme.colorScheme.primary)
            }
        }

        uiState.mensajeFeedback?.let { aviso ->
            Spacer(Modifier.height(8.dp))
            TarjetaContenedora {
                Text(
                    text = aviso,
                    modifier = Modifier.padding(16.dp),
                    style = Typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondary
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text("Comentario opcional para resolución", style = Typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        TextField(
            value = comentario,
            onValueChange = { comentario = it },
            placeholder = { Text("Motivo o nota de revisión") },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp)),
            singleLine = true,
            colors = TextFieldDefaults.colors()
        )

        Spacer(Modifier.height(16.dp))

        when {
            uiState.cargando -> EstadoCargando()
            uiState.errorApi != null || uiState.errorRed != null -> {
                TarjetaErrorGateway(
                    titulo = "Error al consultar avales",
                    errorApi = uiState.errorApi,
                    detalleRed = uiState.errorRed,
                    onReintentar = onRecargar
                )
            }
            uiState.solicitudes.isEmpty() -> {
                TarjetaContenedora {
                    Text(
                        text = "No tienes solicitudes de aval pendientes.",
                        modifier = Modifier.padding(20.dp),
                        style = Typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(
                        items = uiState.solicitudes,
                        key = { it.idSolicitud ?: it.idEntrega ?: it.hashCode().toString() }
                    ) { solicitud ->
                        val idRef = solicitud.idSolicitud ?: solicitud.idEntrega ?: ""
                        TarjetaContenedora {
                            Column(Modifier.padding(20.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = solicitud.matricula?.let { "Alumno: $it" } ?: "Solicitud $idRef",
                                        style = Typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondary
                                    )
                                    EtiquetaEstado(texto = solicitud.estado ?: "PENDIENTE")
                                }
                                solicitud.descripcion?.let { desc ->
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = desc,
                                        style = Typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondary
                                    )
                                }
                            }

                            HorizontalDivider(color = Botones.copy(alpha = 0.3f), thickness = 1.dp)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onResolverSolicitud(
                                            ResolverAvalRequestDTO(
                                                idSolicitud = idRef,
                                                idTutor = idTutor,
                                                aprobado = true,
                                                comentario = comentario.ifBlank { null }
                                            )
                                        )
                                    },
                                    enabled = !uiState.enviandoResolucion && idRef.isNotBlank(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text("Aprobar", fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        onResolverSolicitud(
                                            ResolverAvalRequestDTO(
                                                idSolicitud = idRef,
                                                idTutor = idTutor,
                                                aprobado = false,
                                                comentario = comentario.ifBlank { null }
                                            )
                                        )
                                    },
                                    enabled = !uiState.enviandoResolucion && idRef.isNotBlank(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Rechazar", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}