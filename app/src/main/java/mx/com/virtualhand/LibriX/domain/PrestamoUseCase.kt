package mx.com.virtualhand.LibriX.domain

import mx.com.virtualhand.LibriX.data.PrestamoRepository

class PrestamoUseCase(private val repository: PrestamoRepository) {

    fun addMovement(movimiento: Prestamo, onComplete: (Boolean, String?) -> Unit) {
        repository.addMovementAndUpdateStock(movimiento, onComplete)
    }

    fun getMovementsRealtime() = repository.getMovementsRealtime()
}

