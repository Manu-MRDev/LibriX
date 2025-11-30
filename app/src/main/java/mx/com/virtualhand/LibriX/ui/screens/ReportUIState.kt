package mx.com.virtualhand.LibriX.ui.screens

import mx.com.virtualhand.LibriX.domain.*

data class ReportUiState(
    val isLoading: Boolean = true,
    val products: List<Libro> = emptyList(),
    val categories: List<Genero> = emptyList(),
    val movements: List<Prestamo> = emptyList()
) {
    val totalProductos get() = products.size
    val totalCategorias get() = categories.size
    val totalStock get() = products.sumOf { it.ejemplares }
    val valorTotal get() = products.sumOf { it.ejemplares * it.precio }

    val productosPocoStock get() = products.filter { it.ejemplares <= 5 }

    // 🔹 Valor por categoría corregido
    val valorPorCategoria get() = categories.map { cat ->
        val suma = products.filter { it.generoId == cat.id }
            .sumOf { it.ejemplares * it.precio }
        cat.nombre to suma
    }

    // 🔹 Movimientos recientes ordenados por fecha descendente y máximo 10
    val movimientosRecientes get() = movements
        .sortedByDescending { it.fecha }
        .take(10)
}
