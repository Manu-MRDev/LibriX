package mx.com.virtualhand.LibriX.ui.libros

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import mx.com.virtualhand.LibriX.domain.Libro
import mx.com.virtualhand.LibriX.ui.viewmodels.LibroViewModel
import mx.com.virtualhand.LibriX.ui.viewmodels.GeneroViewModel

// 🎨 PALETA OFICIAL
val VerdeSuave = Color(0xFF81C784)
val VerdeProfundo = Color(0xFF2E7D32)
val BeigeLibro = Color(0xFFFFF8E1)
val CafeSuave = Color(0xFF8D6E63)
val GrisCalido = Color(0xFFBCAAA4)

// ========================================================================
//  PANTALLA PRINCIPAL: LIBROS
// ========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibrosScreen(
    onBack: (() -> Unit)? = null,
    libroVM: LibroViewModel = viewModel()
) {
    val libros by libroVM.products.collectAsState()

    var showForm by remember { mutableStateOf(false) }
    var currentLibro by remember { mutableStateOf<Libro?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Libros", color = Color.White) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = { onBack() }) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VerdeProfundo
                )
            )
        },
        containerColor = BeigeLibro
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            Button(
                onClick = {
                    currentLibro = null
                    showForm = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = VerdeProfundo)
            ) {
                Text("Agregar Libro", color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(libros.size) { index ->
                    val libro = libros[index]

                    LibroItem(
                        libro = libro,
                        onClick = {
                            currentLibro = it
                            showForm = true
                        },
                        onDelete = { l ->
                            libroVM.deleteProduct(l.id)
                        }
                    )

                    Divider(color = GrisCalido, thickness = 1.dp)
                }
            }
        }

        if (showForm) {
            LibroForm(
                libro = currentLibro,
                onSave = { saved ->
                    libroVM.saveProduct(saved)
                    showForm = false
                    currentLibro = null
                },
                onCancel = {
                    showForm = false
                    currentLibro = null
                }
            )
        }
    }
}

// ========================================================================
//  ITEM DE LIBRO — estilo Play Books
// ========================================================================

@Composable
fun LibroItem(
    libro: Libro,
    onClick: (Libro) -> Unit,
    onDelete: (Libro) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {

        // 📚 Portada estilo Play Books
        Box(
            modifier = Modifier
                .size(60.dp, 80.dp)
                .shadow(6.dp, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            VerdeSuave.copy(alpha = 0.8f),
                            VerdeProfundo
                        )
                    )
                )
                .clickable { onClick(libro) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.MenuBook,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .clickable { onClick(libro) }
        ) {
            Text(libro.titulo, style = MaterialTheme.typography.titleMedium, color = VerdeProfundo)
            Text("Autor: ${libro.autor}", color = CafeSuave)
            Text("Precio: ${libro.precio}", color = CafeSuave)
            Text("Ejemplares: ${libro.ejemplares}", color = CafeSuave)
        }

        IconButton(onClick = { onDelete(libro) }) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Eliminar",
                tint = Color(0xFFD32F2F)
            )
        }
    }
}

// ========================================================================
//  FORMULARIO DE LIBRO
// ========================================================================

@Composable
fun LibroForm(
    libro: Libro?,
    onSave: (Libro) -> Unit,
    onCancel: () -> Unit,
    generoVM: GeneroViewModel = viewModel()
) {
    val generos by generoVM.categorias.collectAsState()

    var titulo by remember { mutableStateOf(libro?.titulo ?: "") }
    var autor by remember { mutableStateOf(libro?.autor ?: "") }
    var precio by remember { mutableStateOf(libro?.precio?.toString() ?: "") }
    var stock by remember { mutableStateOf(libro?.ejemplares?.toString() ?: "") }
    var descripcion by remember { mutableStateOf(libro?.descripcion ?: "") }

    var generoId by remember { mutableStateOf(libro?.generoId ?: "") }
    var expanded by remember { mutableStateOf(false) }

    val generoSeleccionado =
        generos.firstOrNull { it.id == generoId }?.nombre ?: ""

    val inputColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = VerdeProfundo,
        unfocusedBorderColor = GrisCalido,
        focusedLabelColor = VerdeProfundo,
        unfocusedLabelColor = CafeSuave,
        cursorColor = VerdeProfundo,
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BeigeLibro.copy(alpha = 0.3f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            tonalElevation = 8.dp,
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth(0.92f)
        ) {

            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = if (libro == null) "Agregar Libro" else "Editar Libro",
                    style = MaterialTheme.typography.headlineSmall,
                    color = VerdeProfundo
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = inputColors
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = autor,
                    onValueChange = { autor = it },
                    label = { Text("Autor") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = inputColors
                )

                Spacer(Modifier.height(12.dp))

                Row {
                    OutlinedTextField(
                        value = precio,
                        onValueChange = { precio = it },
                        label = { Text("Precio") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = inputColors
                    )

                    Spacer(Modifier.width(12.dp))

                    OutlinedTextField(
                        value = stock,
                        onValueChange = { stock = it },
                        label = { Text("Ejemplares") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = inputColors
                    )
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = inputColors
                )

                Spacer(Modifier.height(20.dp))

                Text("Género", style = MaterialTheme.typography.titleMedium, color = VerdeProfundo)

                Box {
                    OutlinedTextField(
                        value = generoSeleccionado.ifEmpty { "Selecciona un género" },
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { expanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = true },
                        colors = inputColors
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        generos.forEach { g ->
                            DropdownMenuItem(
                                text = { Text(g.nombre) },
                                onClick = {
                                    generoId = g.id
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = VerdeProfundo)
                    ) {
                        Text("Cancelar")
                    }

                    Button(
                        onClick = {
                            if (titulo.isNotEmpty() && generoId.isNotEmpty()) {
                                onSave(
                                    Libro(
                                        id = libro?.id ?: "",
                                        titulo = titulo,
                                        autor = autor,
                                        precio = precio.toDoubleOrNull() ?: 0.0,
                                        ejemplares = stock.toIntOrNull() ?: 0,
                                        descripcion = descripcion,
                                        generoId = generoId
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VerdeProfundo)
                    ) {
                        Text("Guardar", color = Color.White)
                    }
                }
            }
        }
    }
}
