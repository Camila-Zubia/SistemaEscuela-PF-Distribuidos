package zubia.camila.sistemaescuela.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import zubia.camila.sistemaescuela.ui.theme.Botones
import zubia.camila.sistemaescuela.ui.theme.Typography

/**
 * El sistema no tiene servicio de autenticación: se entra con el ID del tutor
 * y la app lo valida contra el Gateway (GET /tutores/{id}/hijos; 404 si no existe).
 */
@Composable
fun LoginBox(
    cargando: Boolean,
    error: String?,
    onIniciarSesion: (idTutor: String) -> Unit
) {
    var idTutor by remember { mutableStateOf("") }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.secondary)
    ) {
        Column(Modifier.padding(24.dp)) {
            Text("ID del tutor", style = Typography.labelLarge, color = MaterialTheme.colorScheme.onSecondary)
            Spacer(Modifier.height(8.dp))
            TextField(
                value = idTutor,
                onValueChange = { idTutor = it },
                placeholder = { Text(text = "Ej. T001") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)),
                singleLine = true,
                colors = TextFieldDefaults.colors()
            )
            error?.let {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = it,
                    style = Typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        HorizontalDivider(color = Botones, thickness = 1.dp)

        Box(Modifier.padding(24.dp)) {
            BotonPrincipal(
                texto = if (cargando) "Entrando..." else "Iniciar Sesión",
                onClick = {
                    if (!cargando && idTutor.isNotBlank()) onIniciarSesion(idTutor.trim().uppercase())
                }
            )
        }
    }
}
