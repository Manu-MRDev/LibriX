package mx.com.virtualhand.LibriX.domain

data class Prestamo(
    val id: String = "",
    val libroId: String = "",
    val libroTitulo: String = "",
    val tipo: String = "", // "Prestamo" o "Devolucion"
    val cantidad: Int = 1,
    val fecha: Long = System.currentTimeMillis()
)
