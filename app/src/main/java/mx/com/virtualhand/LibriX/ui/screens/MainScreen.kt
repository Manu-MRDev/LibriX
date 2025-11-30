package mx.com.virtualhand.LibriX.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.com.virtualhand.LibriX.ui.viewmodels.LoginViewModel

// 🎨 PALETA OFICIAL
val VerdeSuave = Color(0xFF81C784)
val VerdeProfundo = Color(0xFF2E7D32)
val BeigeLibro = Color(0xFFFFF8E1)
val CafeSuave = Color(0xFF8D6E63)
val GrisCalido = Color(0xFFBCAAA4)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    loginViewModel: LoginViewModel,
    onNavigateToProducts: () -> Unit,
    onNavigateToMovements: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToCategories: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BeigeLibro,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("LibriX", fontSize = 24.sp, color = Color.White)
                        Text(
                            "Gestión de Biblioteca",
                            fontSize = 14.sp,
                            color = Color.White.copy(0.8f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VerdeProfundo
                ),
                actions = {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, null, tint = Color.White)
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Información") },
                            onClick = {
                                menuExpanded = false
                                showInfoDialog = true
                            },
                            leadingIcon = { Icon(Icons.Default.Info, null) }
                        )

                        DropdownMenuItem(
                            text = { Text("Cerrar sesión") },
                            onClick = {
                                menuExpanded = false
                                loginViewModel.logout()
                            },
                            leadingIcon = { Icon(Icons.Default.Logout, null) }
                        )
                    }
                }
            )
        }
    ) { padding ->

        if (showInfoDialog) {
            AlertDialog(
                onDismissRequest = { showInfoDialog = false },
                title = { Text("Información") },
                text = { Text("Desarrollado por: Germán Ramírez Martínez\nVersión 1.0\nUPP") },
                confirmButton = {
                    TextButton(onClick = { showInfoDialog = false }) { Text("OK") }
                }
            )
        }

        Column(
            Modifier
                .padding(padding)
                .padding(20.dp)
        ) {

            Text(
                text = "Panel Principal",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = VerdeProfundo
                )
            )

            Spacer(Modifier.height(20.dp))

            // 🟢 CARDS estilo LISTA ELEGANTE
            DashboardListCard(
                title = "Libros",
                subtitle = "Consulta y administra el catálogo",
                icon = Icons.Default.MenuBook,
                onClick = onNavigateToProducts
            )

            DashboardListCard(
                title = "Movimientos",
                subtitle = "Préstamos y devoluciones",
                icon = Icons.Default.CompareArrows,
                onClick = onNavigateToMovements
            )

            DashboardListCard(
                title = "Géneros",
                subtitle = "Organiza por categorías",
                icon = Icons.Default.Category,
                onClick = onNavigateToCategories
            )

            DashboardListCard(
                title = "Reportes",
                subtitle = "Estadísticas detalladas",
                icon = Icons.Default.Assessment,
                onClick = onNavigateToReports
            )
        }
    }
}

@Composable
fun DashboardListCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .scale(if (pressed) 0.97f else 1f)
            .clickable(
                onClickLabel = "Abrir sección",
                onClick = {
                    pressed = true
                    onClick()
                    pressed = false
                }
            ),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            Modifier
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(VerdeSuave.copy(0.35f), RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = VerdeProfundo, modifier = Modifier.size(30.dp))
            }

            Spacer(Modifier.width(16.dp))

            Column {
                Text(title, fontSize = 20.sp, color = CafeSuave)
                Text(subtitle, fontSize = 13.sp, color = GrisCalido)
            }
        }
    }
}
