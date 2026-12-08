package zubia.camila.sistemaescuela.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import zubia.camila.sistemaescuela.model.ErrorApiDTO
import zubia.camila.sistemaescuela.model.HijoDTO
import zubia.camila.sistemaescuela.ui.theme.Botones
import zubia.camila.sistemaescuela.view.components.EstadoCargando
import zubia.camila.sistemaescuela.view.components.EtiquetaEstado
import zubia.camila.sistemaescuela.view.components.TarjetaContenedora
import zubia.camila.sistemaescuela.view.components.TarjetaErrorGateway
import zubia.camila.sistemaescuela.ui.theme.Typography
import zubia.camila.sistemaescuela.view.components.BotonPrincipal

data class MenuPrincipalUiState(
    val cargandoHijos: Boolean = false,
    val hijos: List<HijoDTO> = emptyList(),
    val hijoSeleccionado: HijoDTO? = null,
    val errorApi: ErrorApiDTO? = null,
    val errorRed: String? = null,
    val alertasNoLeidas: Int = 0
)

@Composable
fun MenuPrincipalScreen(
    innerPadding: PaddingValues,
    uiState: MenuPrincipalUiState,
    onRecargarHijos: () -> Unit,
    onSeleccionarHijo: (HijoDTO) -> Unit,
    onIrAvales: (matriculaFiltro: String?) -> Unit,
    onIrMensajeria: () -> Unit,
    onIrBuzon: () -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .background(MaterialTheme.colorScheme.background)
            .padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Panel del Tutor", style = Typography.headlineLarge)
                    TextButton(onClick = onCerrarSesion) {
                        Text("Salir", color = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Consulta a tus hijos, revisa avales y envía mensajes",
                    style = Typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
                )
            }
        }

        item {
            TarjetaContenedora {
                Column(Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mis hijos",
                            style = Typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                        EtiquetaEstado(texto = "${uiState.hijos.size} registrados")
                    }

                    Spacer(Modifier.height(12.dp))

                    when {
                        uiState.cargandoHijos -> {
                            EstadoCargando()
                        }
                        uiState.errorApi != null || uiState.errorRed != null -> {
                            TarjetaErrorGateway(
                                titulo = "No se pudieron cargar los hijos",
                                errorApi = uiState.errorApi,
                                detalleRed = uiState.errorRed,
                                onReintentar = onRecargarHijos
                            )
                        }
                        uiState.hijos.isEmpty() -> {
                            Text(
                                text = "No hay alumnos asociados a este tutor.",
                                style = Typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondary
                            )
                        }
                        else -> {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(uiState.hijos, key = { it.matricula }) { hijo ->
                                    val seleccionado = uiState.hijoSeleccionado?.matricula == hijo.matricula
                                    Column(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (seleccionado) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.background
                                            )
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = hijo.nombre,
                                            style = Typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (seleccionado) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onBackground
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Matrícula: ${hijo.matricula}",
                                            style = Typography.bodySmall,
                                            color = if (seleccionado) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onBackground
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        TextButton(
                                            onClick = { onSeleccionarHijo(hijo) },
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(
                                                text = if (seleccionado) "Seleccionado" else "Seleccionar",
                                                color = if (seleccionado) MaterialTheme.colorScheme.onPrimary
                                                else MaterialTheme.colorScheme.primary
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

        // Buzón de alertas (NotificarService)
        item {
            TarjetaContenedora {
                Column(Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Buzón de alertas",
                            style = Typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                        EtiquetaEstado(texto = "${uiState.alertasNoLeidas} sin leer")
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Calificaciones bajas, tareas no entregadas y avales pendientes de tus hijos.",
                        style = Typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
                HorizontalDivider(color = Botones.copy(alpha = 0.3f), thickness = 1.dp)
                Box(Modifier.padding(20.dp)) {
                    BotonPrincipal(texto = "Ver alertas", onClick = onIrBuzon)
                }
            }
        }

        // Sección 2: Avales
        item {
            TarjetaContenedora {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        text = "Avales pendientes",
                        style = Typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = uiState.hijoSeleccionado?.let {
                            "Filtrar por ${it.nombre} (${it.matricula}) o ver todos los pendientes."
                        } ?: "Revisa solicitudes y envía tu aprobación o rechazo.",
                        style = Typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
                HorizontalDivider(color = Botones.copy(alpha = 0.3f), thickness = 1.dp)
                Box(Modifier.padding(20.dp)) {
                    BotonPrincipal(
                        texto = "Gestionar avales",
                        onClick = { onIrAvales(uiState.hijoSeleccionado?.matricula) }
                    )
                }
            }
        }

        item {
            TarjetaContenedora {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        text = "Mensajería",
                        style = Typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Consulta tus conversaciones o inicia un mensaje nuevo.",
                        style = Typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
                HorizontalDivider(color = Botones.copy(alpha = 0.3f), thickness = 1.dp)
                Box(Modifier.padding(20.dp)) {
                    BotonPrincipal(
                        texto = "Abrir mensajes",
                        onClick = onIrMensajeria
                    )
                }
            }
        }
    }
}