package mx.com.virtualhand.LibriX.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.com.virtualhand.LibriX.R


@Composable
fun LoginScreen(
    state: LoginUiState,
    onGoogleLogin: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BeigeLibro)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.padding(32.dp)
            ) {

                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = "LibriX Logo",
                    modifier = Modifier.size(130.dp)
                )

                Text(
                    text = "Bienvenido a LibriX",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = VerdeProfundo
                    )
                )

                Text(
                    text = "Tu biblioteca inteligente",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = CafeSuave,
                        fontSize = 16.sp
                    )
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = onGoogleLogin,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdeProfundo,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_google),
                        contentDescription = "Google",
                        tint = Color.White
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = if (state.isLoading) "Cargando..." else "Continuar con Google"
                    )
                }

                state.error?.let {
                    Text(
                        text = "⚠ $it",
                        color = Color.Red,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
