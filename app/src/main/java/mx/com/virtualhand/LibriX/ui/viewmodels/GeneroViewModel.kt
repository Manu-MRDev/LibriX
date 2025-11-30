package mx.com.virtualhand.LibriX.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import mx.com.virtualhand.LibriX.domain.Genero
import mx.com.virtualhand.LibriX.data.GeneroRepository

class GeneroViewModel(
    private val repo: GeneroRepository
) : ViewModel() {

    private val _generos = MutableStateFlow<List<Genero>>(emptyList())
    val categorias: StateFlow<List<Genero>> = _generos

    init {
        loadRealtime()
    }

    /** ESCUCHAR CAMBIOS EN TIEMPO REAL */
    private fun loadRealtime() {
        viewModelScope.launch {
            repo.getCategoriesRealtime().collectLatest { list ->
                _generos.value = list
            }
        }
    }

    /** GUARDAR */
    fun saveCategory(cat: Genero) {
        repo.addOrUpdateCategory(cat) { success ->
            // No hace falta recargar, realtime ya actualiza solo
        }
    }

    /** ELIMINAR */
    fun deleteCategory(id: String) {
        repo.deleteCategory(id) { success ->
            // Tampoco hace falta recargar
        }
    }
}


