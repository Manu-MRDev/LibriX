package mx.com.virtualhand.LibriX.domain

import kotlinx.coroutines.flow.Flow
import mx.com.virtualhand.LibriX.data.LibroRepository

class LibroUseCase(private val repository: LibroRepository) {

    fun addOrUpdateProduct(product: Libro, onComplete: (Boolean) -> Unit) {
        repository.addOrUpdateProduct(product, onComplete)
    }

    fun getProductsRealtime(): Flow<List<Libro>> {
        return repository.getProductsRealtime()
    }

    fun deleteProduct(id: String, onComplete: (Boolean) -> Unit) {
        repository.deleteProduct(id, onComplete)
    }

}