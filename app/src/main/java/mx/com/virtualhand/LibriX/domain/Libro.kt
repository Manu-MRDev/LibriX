package mx.com.virtualhand.LibriX.domain

data class Libro(
    val id: String = "",
    val titulo: String = "",
    val autor: String = "",
    val isbn: String = "",
    val precio: Double = 0.0,
    val ejemplares: Int = 0,
    val descripcion: String = "",
    val generoId: String = ""   // Relación con Género
)



