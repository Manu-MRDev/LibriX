package mx.com.virtualhand.LibriX.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import mx.com.virtualhand.LibriX.domain.Genero
import mx.com.virtualhand.LibriX.ui.viewmodels.GeneroViewModel
import mx.com.virtualhand.LibriX.ui.viewmodels.LibroViewModel

// 🎨 PALETA OFICIAL


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    categoryVM: GeneroViewModel,
    productVM: LibroViewModel,
    onBack: (() -> Unit)? = null
) {
    val generos by categoryVM.categorias.collectAsState()
    val libros by productVM.products.collectAsState()

    var showForm by remember { mutableStateOf(false) }
    var currentGenero by remember { mutableStateOf<Genero?>(null) }

    var detailGenero by remember { mutableStateOf<Genero?>(null) }

    // ================================================================
    // DETALLE DE GÉNERO
    // ================================================================
    if (detailGenero != null) {
        val gen = detailGenero!!
        val librosGenero = libros.filter { it.generoId == gen.id }
        val valorTotal = librosGenero.sumOf { it.precio * it.ejemplares }

        var nombre by remember { mutableStateOf(gen.nombre) }
        var descripcion by remember { mutableStateOf(gen.descripcion) }
        var editDetail by remember { mutableStateOf(false) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Detalles de ${gen.nombre}", color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = {
                            detailGenero = null
                            editDetail = false
                        }) {
                            Icon(Icons.Default.ArrowBack, "Volver", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = VerdeProfundo)
                )
            },
            containerColor = BeigeLibro
        ) { padding ->
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                if (!editDetail) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = VerdeSuave.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(gen.nombre, style = MaterialTheme.typography.titleLarge, color = VerdeProfundo)
                            Text(gen.descripcion, color = CafeSuave)
                            Spacer(Modifier.height(8.dp))
                            Text("Libros: ${librosGenero.size}", color = CafeSuave)
                            Text("Valor total: $${"%.2f".format(valorTotal)}", color = CafeSuave)
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = { editDetail = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = VerdeProfundo)
                    ) {
                        Text("Editar género", color = Color.White)
                    }

                    Spacer(Modifier.height(24.dp))
                    Text("Libros de este género:", style = MaterialTheme.typography.titleMedium, color = VerdeProfundo)
                    librosGenero.forEach { libro ->
                        Text("• ${libro.titulo}", color = CafeSuave)
                    }

                } else {
                    val inputColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VerdeProfundo,
                        unfocusedBorderColor = GrisCalido,
                        focusedLabelColor = VerdeProfundo,
                        unfocusedLabelColor = CafeSuave,
                        cursorColor = VerdeProfundo,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = inputColors
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = inputColors
                    )

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            categoryVM.saveCategory(gen.copy(nombre = nombre, descripcion = descripcion))
                            detailGenero = null
                            editDetail = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = VerdeProfundo)
                    ) {
                        Text("Guardar cambios", color = Color.White)
                    }
                }
            }
        }

        return
    }

    // ================================================================
    // LISTA DE GÉNEROS
    // ================================================================
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Géneros", color = Color.White) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = { onBack() }) {
                            Icon(Icons.Default.Close, contentDescription = "Volver", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VerdeProfundo)
            )
        },
        containerColor = BeigeLibro,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    currentGenero = null
                    showForm = true
                },
                containerColor = VerdeSuave
            ) {
                Icon(Icons.Default.Category, contentDescription = "Agregar género", tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(16.dp)) {
            items(generos) { gen ->
                var expanded by remember { mutableStateOf(false) }

                val librosGenero = libros.filter { it.generoId == gen.id }
                val valorTotal = librosGenero.sumOf { it.precio * it.ejemplares }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { expanded = !expanded },
                    elevation = CardDefaults.cardElevation(6.dp),
                    colors = CardDefaults.cardColors(containerColor = BeigeLibro),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(gen.nombre, style = MaterialTheme.typography.titleMedium, color = VerdeProfundo)
                                Text(gen.descripcion, color = CafeSuave)
                                Spacer(Modifier.height(6.dp))
                                Text("Libros: ${librosGenero.size}", color = CafeSuave)
                                Text("Valor: $${"%.2f".format(valorTotal)}", color = CafeSuave)
                            }

                            Column {
                                IconButton(onClick = { currentGenero = gen; showForm = true }) {
                                    Icon(Icons.Default.Close, "Editar", tint = VerdeProfundo)
                                }

                                IconButton(onClick = { categoryVM.deleteCategory(gen.id) }) {
                                    Icon(Icons.Default.Delete, "Eliminar", tint = Color(0xFFD32F2F))
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = expanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(top = 12.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(VerdeSuave.copy(alpha = 0.1f), Color.Transparent)
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(12.dp)
                            ) {
                                Text("Libros:", style = MaterialTheme.typography.titleSmall, color = VerdeProfundo)
                                librosGenero.forEach { libro ->
                                    Text("• ${libro.titulo}", color = CafeSuave)
                                }

                                Spacer(Modifier.height(12.dp))

                                Button(
                                    onClick = { detailGenero = gen },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = VerdeSuave)
                                ) {
                                    Text("Ver detalles", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showForm) {
            GeneroForm(
                genero = currentGenero,
                onSave = {
                    categoryVM.saveCategory(it)
                    showForm = false
                },
                onCancel = { showForm = false }
            )
        }
    }
}

@Composable
fun GeneroForm(
    genero: Genero?,
    onSave: (Genero) -> Unit,
    onCancel: () -> Unit
) {
    var nombre by remember { mutableStateOf(genero?.nombre ?: "") }
    var descripcion by remember { mutableStateOf(genero?.descripcion ?: "") }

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
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    if (genero == null) "Agregar género" else "Editar género",
                    style = MaterialTheme.typography.headlineSmall,
                    color = VerdeProfundo
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = inputColors
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = inputColors
                )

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
                            if (nombre.isNotEmpty()) {
                                onSave(
                                    Genero(
                                        id = genero?.id ?: "",
                                        nombre = nombre,
                                        descripcion = descripcion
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
