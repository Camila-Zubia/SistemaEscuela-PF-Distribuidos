package zubia.camila.sistemaescuela.view.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import zubia.camila.sistemaescuela.model.ErrorApiDTO
import zubia.camila.sistemaescuela.ui.theme.Botones
import zubia.camila.sistemaescuela.ui.theme.Typography

@Composable
fun TarjetaErrorGateway(
    titulo: String,
    errorApi: ErrorApiDTO? = null,
    detalleRed: String? = null,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    TarjetaContenedora(modifier = modifier) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = titulo,
                style = Typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondary
            )
            Spacer(Modifier.height(6.dp))
            val descripcion = errorApi?.mensaje
                ?: detalleRed
                ?: "No se pudo completar la operación."
            Text(
                text = descripcion,
                style = Typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondary
            )
            errorApi?.error?.let { codigo ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Código: $codigo",
                    style = Typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f)
                )
            }
        }
        HorizontalDivider(color = Botones.copy(alpha = 0.3f), thickness = 1.dp)
        Box(Modifier.padding(16.dp)) {
            BotonPrincipal(texto = "Reintentar", onClick = onReintentar)
        }
    }
}