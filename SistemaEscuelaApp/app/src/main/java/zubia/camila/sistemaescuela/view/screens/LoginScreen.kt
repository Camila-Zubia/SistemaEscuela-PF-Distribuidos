package zubia.camila.sistemaescuela.view.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zubia.camila.sistemaescuela.view.components.LoginBox
import zubia.camila.sistemaescuela.ui.theme.Typography

@Composable
fun LoginScreen(innerPadding: PaddingValues, onNavigateToPrincipal: () -> Unit){
    Column(Modifier.fillMaxSize().padding(innerPadding).padding(15.dp)
        .background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.Center) {
        Text("Bienvenido", style = Typography.headlineLarge)
        Spacer(Modifier.size(50.dp))
        LoginBox(onNavigateToPrincipal)
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewLogin(){
    LoginScreen(PaddingValues(), {})
}