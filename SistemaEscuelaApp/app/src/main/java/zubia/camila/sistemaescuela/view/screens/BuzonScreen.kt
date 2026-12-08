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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import zubia.camila.sistemaescuela.model.AlertaBuzonDTO
import zubia.camila.sistemaescuela.model.ErrorApiDTO
import zubia.camila.sistemaescuela.ui.theme.Typography
import zubia.camila.sistemaescuela.view.components.EstadoCargando
import zubia.camila.sistemaescuela.view.components.EtiquetaEstado
import zubia.camila.sistemaescuela.view.components.TarjetaContenedora
import zubia.camila.sistemaescuela.view.components.TarjetaErrorGateway

data class BuzonUiState(
    val cargando: Boolean = false,
    val alertas: List<AlertaBuzonDTO> = emptyList(),
    val soloNoLeidas: Boolean = false,
    val errorApi: ErrorApiDTO? = null,
    val errorRed: String? = null
)

private fun nombreTipo(tipo: String?): String = when (tipo) {
    "CALIFICACION_REPROBATORIA" -> "Calificación reprobatoria"
    "DESCENSO_PROMEDIO" -> "Bajó el promedio"
    "TAREA_NO_ENTREGADA" -> "Tarea no entregada"
    "TAREA_PENDIENTE_AVAL" -> "Tarea pendiente de aval"
    "TAREAS_OMITIDAS_ACUMULADAS" -> "Varias tareas sin entregar"
    else -> tipo ?: "Alerta"
}

/** "2026-12-08T06:24:03.598931Z" -> "08/12/2026 06:24" */
private fun fechaCorta(iso: String?): String {
    if (iso == null || iso.length < 16) return iso ?: ""
    return "${iso.substring(8, 10)}/${iso.substring(5, 7)}/${iso.substring(0, 4)} ${iso.substring(11, 16)}"
}

@Composable
fun BuzonScreen(
    innerPadding: PaddingValues,
    uiState: BuzonUiState,
    onVolver: () -> Unit,
    onRecargar: () -> Unit,
    onCambiarSoloNoLeidas: (Boolean) -> Unit,
    onMarcarLeida: (AlertaBuzonDTO) -> Unit
) {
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
            Text("Buzón de alertas", style = Typography.headlineLarge)
            TextButton(onClick = onVolver) {
                Text("Volver", color = MaterialTheme.colorScheme.primary)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Solo no leídas", style = Typography.labelLarge)
            Switch(checked = uiState.soloNoLeidas, onCheckedChange = onCambiarSoloNoLeidas)
        }

        Spacer(Modifier.height(12.dp))

        when {
            uiState.cargando -> EstadoCargando()
            uiState.errorApi != null || uiState.errorRed != null -> {
                TarjetaErrorGateway(
                    titulo = "No se pudo cargar el buzón",
                    errorApi = uiState.errorApi,
                    detalleRed = uiState.errorRed,
                    onReintentar = onRecargar
                )
            }
            uiState.alertas.isEmpty() -> {
                Text(
                    text = if (uiState.soloNoLeidas) "No tienes alertas sin leer." else "No hay alertas.",
                    style = Typography.bodyMedium
                )
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.alertas, key = { it.idAlerta }) { alerta ->
                        TarjetaContenedora {
                            Column(Modifier.padding(20.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = nombreTipo(alerta.tipo),
                                        style = Typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    EtiquetaEstado(texto = if (alerta.leida) "Leída" else "Nueva")
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = alerta.mensaje ?: "",
                                    style = Typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondary
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Alumno ${alerta.matricula ?: "?"} · ${fechaCorta(alerta.fechaEmision)}",
                                    style = Typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondary
                                )
                                if (!alerta.leida) {
                                    TextButton(
                                        onClick = { onMarcarLeida(alerta) },
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text("Marcar como leída", color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
