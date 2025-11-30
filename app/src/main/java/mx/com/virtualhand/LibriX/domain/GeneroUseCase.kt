import mx.com.virtualhand.LibriX.domain.Genero

import kotlinx.coroutines.flow.Flow
import mx.com.virtualhand.LibriX.data.GeneroRepository

class GeneroUseCase(private val repo: GeneroRepository) {

    fun addOrUpdateCategory(cat: Genero, onComplete: (Boolean) -> Unit) {
        repo.addOrUpdateCategory(cat, onComplete)
    }

    fun getCategoriesRealtime(): Flow<List<Genero>> {
        return repo.getCategoriesRealtime()
    }

    fun deleteCategory(id: String, onComplete: (Boolean) -> Unit) {
        repo.deleteCategory(id, onComplete)
    }
}

