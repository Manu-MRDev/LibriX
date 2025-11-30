package mx.com.virtualhand.LibriX.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import mx.com.virtualhand.LibriX.ui.viewmodels.ReportViewModel
import mx.com.virtualhand.LibriX.ui.screens.ReportUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    viewModel: ReportViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = Color(0xFFFFF8E1), // Fondo beige tipo hoja
        topBar = {
            TopAppBar(
                title = { Text("Reportes de Biblioteca", color = Color(0xFF2E7D32)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar", tint = Color(0xFF2E7D32))
                    }
                },
                colors = TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = Color(0xFF81C784),
                    titleContentColor = Color(0xFF2E7D32),
                    navigationIconContentColor = Color(0xFF2E7D32)
                )
            )
        }
    ) { padding ->

        if (state.isLoading) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF2E7D32))
            }
        } else {
            ReportContent(
                state = state,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

// Card tipo documento
@Composable
fun CardDocument(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp),
            content = content
        )
    }
}

// Título de sección con línea verde
@Composable
fun SectionTitle(title: String) {
    Column {
        Text(
            title,
            color = Color(0xFF2E7D32),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Divider(color = Color(0xFF81C784), thickness = 2.dp)
        Spacer(modifier = Modifier.height(12.dp))
    }
}

// Contenido principal
@Composable
fun ReportContent(state: ReportUiState, modifier: Modifier = Modifier) {
    LazyColumn(modifier.padding(16.dp)) {
        item { ResumenGeneral(state) }
        item { LibrosPocoStock(state) }
        item { ValorPorGenero(state) }
        item { PrestamosRecientes(state) }
    }
}

// Sección Resumen General
@Composable
fun ResumenGeneral(state: ReportUiState) {
    CardDocument {
        SectionTitle("Resumen General")
        Text("Total de libros: ${state.totalProductos}", color = Color(0xFF8D6E63))
        Text("Total de géneros: ${state.totalCategorias}", color = Color(0xFF8D6E63))
        Text("Ejemplares disponibles: ${state.totalStock}", color = Color(0xFF8D6E63))
        Text("Valor total de la biblioteca: $${state.valorTotal}", color = Color(0xFF8D6E63))
    }
}

// Sección Libros con poco stock
@Composable
fun LibrosPocoStock(state: ReportUiState) {
    CardDocument {
        SectionTitle("Libros con pocos ejemplares")
        if (state.productosPocoStock.isEmpty()) {
            Text("No hay libros con stock bajo.", color = Color(0xFF8D6E63))
        } else {
            state.productosPocoStock.forEach { libro ->
                Text("${libro.titulo} • Ejemplares: ${libro.ejemplares}", color = Color(0xFF8D6E63))
            }
        }
    }
}

// Sección Valor por género
@Composable
fun ValorPorGenero(state: ReportUiState) {
    CardDocument {
        SectionTitle("Valor por género")
        state.valorPorCategoria.forEach { (genero, valor) ->
            Text("$genero → $$valor", color = Color(0xFF8D6E63))
        }
    }
}

// Sección Préstamos y devoluciones recientes
@Composable
fun PrestamosRecientes(state: ReportUiState) {
    CardDocument {
        SectionTitle("Préstamos y devoluciones recientes")
        if (state.movimientosRecientes.isEmpty()) {
            Text("No hay movimiento reciente.", color = Color(0xFF8D6E63))
        } else {
            state.movimientosRecientes.forEach { m ->
                val color = if (m.tipo == "Devolucion") Color(0xFF81C784) else Color(0xFFD32F2F)
                Text("${m.libroTitulo} • ${m.tipo} • Cantidad: ${m.cantidad}", color = color)
            }
        }
    }
}
