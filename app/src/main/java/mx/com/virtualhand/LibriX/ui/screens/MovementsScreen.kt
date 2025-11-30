package mx.com.virtualhand.LibriX.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mx.com.virtualhand.LibriX.domain.Prestamo
import mx.com.virtualhand.LibriX.domain.Libro
import mx.com.virtualhand.LibriX.ui.viewmodels.MovementViewModel
import mx.com.virtualhand.LibriX.ui.viewmodels.LibroViewModel
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.TextFieldDefaults


// 🎨 Paleta oficial

val RojoMovimiento = Color(0xFFE57373)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrestamosScreen(
    onBack: () -> Unit,
    movementViewModel: MovementViewModel,
    libroViewModel: LibroViewModel
) {
    val movimientos by movementViewModel.movements.collectAsState()
    val loading by movementViewModel.loading.collectAsState()
    val libros by libroViewModel.products.collectAsState()

    var showForm by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Préstamos y Devoluciones") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VerdeProfundo, titleContentColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showForm = true },
                containerColor = VerdeSuave
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar", tint = Color.White)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = BeigeLibro
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (loading && movimientos.isEmpty()) {
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator(color = VerdeProfundo)
                }
                return@Box
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                items(movimientos) { mov ->
                    PrestamoCard(mov)
                }
            }

            if (showForm) {
                PrestamoFormModal(
                    libros = libros,
                    onCancel = { showForm = false },
                    onSave = { mov ->
                        movementViewModel.saveMovement(mov) { success, msg ->
                            if (success) {
                                showForm = false
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        msg ?: "Error al guardar movimiento"
                                    )
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun PrestamoCard(mov: Prestamo) {
    val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        .format(Date(mov.fecha))

    // Colores corregidos: Prestamo rojo, Devolucion verde
    val bgColor = if (mov.tipo == "Prestamo") RojoMovimiento.copy(alpha = 0.3f) else VerdeSuave.copy(alpha = 0.3f)
    val iconColor = if (mov.tipo == "Prestamo") RojoMovimiento else VerdeProfundo
    val icon = if (mov.tipo == "Prestamo") Icons.Default.ArrowDownward else Icons.Default.ArrowUpward

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(iconColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = mov.tipo, tint = Color.White)
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(mov.libroTitulo, style = MaterialTheme.typography.titleMedium, color = VerdeProfundo)
                Text("Tipo: ${mov.tipo}", color = CafeSuave)
                Text("Cantidad: ${mov.cantidad}", color = CafeSuave)
                Text("Fecha: $fecha", color = GrisCalido)
            }

            IconButton(onClick = { /* eliminar */ }) {
                Icon(Icons.Default.Close, contentDescription = "Eliminar", tint = RojoMovimiento)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrestamoFormModal(
    libros: List<Libro>,
    onCancel: () -> Unit,
    onSave: (Prestamo) -> Unit
) {
    var selectedLibro by remember { mutableStateOf<Libro?>(null) }
    var libroText by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Prestamo") }
    var cantidad by remember { mutableStateOf("") }
    var showDropdown by remember { mutableStateOf(false) }

    val filteredLibros = libros.filter { it.titulo.contains(libroText, ignoreCase = true) }

    // 🌿 Colores consistentes para todos los OutlinedTextField
    val inputColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = VerdeProfundo,
        unfocusedTextColor = VerdeProfundo,
        cursorColor = VerdeProfundo,
        focusedBorderColor = VerdeProfundo,
        unfocusedBorderColor = VerdeProfundo,
        focusedLabelColor = VerdeProfundo,
        unfocusedLabelColor = VerdeProfundo,
        focusedPlaceholderColor = VerdeProfundo.copy(alpha = 0.5f),
        unfocusedPlaceholderColor = VerdeProfundo.copy(alpha = 0.5f),
        focusedLeadingIconColor = VerdeProfundo,
        unfocusedLeadingIconColor = VerdeProfundo,
        focusedTrailingIconColor = VerdeProfundo,
        unfocusedTrailingIconColor = VerdeProfundo
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BeigeLibro.copy(alpha = 0.95f)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                tonalElevation = 8.dp,
                color = Color.White,
                modifier = Modifier.fillMaxWidth().wrapContentHeight()
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        "Registrar Movimiento",
                        style = MaterialTheme.typography.headlineSmall,
                        color = VerdeProfundo
                    )
                    Spacer(Modifier.height(12.dp))

                    // Autocomplete libro
                    ExposedDropdownMenuBox(
                        expanded = showDropdown,
                        onExpandedChange = { showDropdown = !showDropdown }
                    ) {
                        OutlinedTextField(
                            value = libroText,
                            onValueChange = { value ->
                                libroText = value
                                selectedLibro = null
                                showDropdown = true
                            },
                            label = { Text("Libro") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = inputColors
                        )

                        ExposedDropdownMenu(
                            expanded = showDropdown && filteredLibros.isNotEmpty(),
                            onDismissRequest = { showDropdown = false }
                        ) {
                            filteredLibros.forEach { libro ->
                                DropdownMenuItem(
                                    text = { Text(libro.titulo, color = VerdeProfundo) },
                                    onClick = {
                                        selectedLibro = libro
                                        libroText = libro.titulo
                                        showDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Selección tipo: Préstamo / Devolución
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        FilterChip(
                            selected = tipo == "Prestamo",
                            onClick = { tipo = "Prestamo" },
                            label = { Text("Préstamo") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = RojoMovimiento.copy(alpha = 0.3f),
                                labelColor = RojoMovimiento
                            )
                        )
                        FilterChip(
                            selected = tipo == "Devolucion",
                            onClick = { tipo = "Devolucion" },
                            label = { Text("Devolución") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = VerdeSuave.copy(alpha = 0.3f),
                                labelColor = VerdeProfundo
                            )
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Cantidad
                    OutlinedTextField(
                        value = cantidad,
                        onValueChange = { cantidad = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Cantidad") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = inputColors
                    )

                    Spacer(Modifier.height(20.dp))

                    // Botones Cancelar y Guardar
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = VerdeProfundo)
                        ) { Text("Cancelar") }

                        Button(
                            onClick = {
                                val qty = cantidad.toIntOrNull() ?: 0
                                if (selectedLibro == null || qty <= 0) return@Button

                                val mov = Prestamo(
                                    libroId = selectedLibro!!.id,
                                    libroTitulo = selectedLibro!!.titulo,
                                    tipo = tipo,
                                    cantidad = qty
                                )
                                onSave(mov)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VerdeProfundo)
                        ) { Text("Guardar", color = Color.White) }
                    }
                }
            }
        }
    }
}

