package mx.com.virtualhand.LibriX.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import mx.com.virtualhand.LibriX.domain.Libro
import mx.com.virtualhand.LibriX.domain.LibroUseCase

class LibroViewModel(private val useCase: LibroUseCase) : ViewModel() {

    private val _libros = MutableStateFlow<List<Libro>>(emptyList())
    val products: StateFlow<List<Libro>> = _libros

    init {
        viewModelScope.launch {
            useCase.getProductsRealtime().collect {
                _libros.value = it
            }
        }
    }

    fun saveProduct(product: Libro) {
        useCase.addOrUpdateProduct(product) { success ->
            // Aquí podrías mostrar un snackbar si necesitas
        }
    }

    fun deleteProduct(id: String) {
        viewModelScope.launch {
            useCase.deleteProduct(id) { success ->
                // Aquí puedes poner logs o snackbar
            }
        }
    }


}

