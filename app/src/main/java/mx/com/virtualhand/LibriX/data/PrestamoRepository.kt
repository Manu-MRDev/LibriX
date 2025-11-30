package mx.com.virtualhand.LibriX.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import mx.com.virtualhand.LibriX.domain.Prestamo
import mx.com.virtualhand.LibriX.domain.Libro

class PrestamoRepository(private val db: FirebaseFirestore) {

    private val movimientosCollection = db.collection("Prestamos")
    private val productsCollection = db.collection("Libros")

    /**
     * Agrega un movimiento y actualiza stock del producto en una TRANSACTION.
     * Si tipo == "Entrada" suma, si "Salida" resta (y valida que no quede negativo).
     */
    fun addMovementAndUpdateStock(movimiento: Prestamo, onComplete: (Boolean, String?) -> Unit) {
        val prodRef = productsCollection.document(movimiento.libroId)
        val movRef = movimientosCollection.document() // nuevo id

        db.runTransaction { transaction ->
            val prodSnap = transaction.get(prodRef)
            val prod = prodSnap.toObject(Libro::class.java)
                ?: throw Exception("Producto no encontrado")

            val currentStock = prod.ejemplares
            val delta = movimiento.cantidad
            val newStock = if (movimiento.tipo == "Entrada") currentStock + delta else currentStock - delta

            if (newStock < 0) throw Exception("Stock insuficiente")

            // actualizar producto (manteniendo otros campos)
            val updatedProduct = prod.copy(ejemplares = newStock, id = prodRef.id)
            transaction.set(prodRef, updatedProduct, SetOptions.merge())

            // guardar movimiento (con id y fecha)
            val movToSave = movimiento.copy(id = movRef.id, fecha = System.currentTimeMillis(), libroTitulo = prod.titulo)
            transaction.set(movRef, movToSave, SetOptions.merge())

            // retorna cualquier valor (no usado)
            null
        }.addOnSuccessListener {
            onComplete(true, null)
        }.addOnFailureListener { ex ->
            onComplete(false, ex.message)
        }
    }

    /** Stream realtime de movimientos, ordenado por fecha descendente */
    fun getMovementsRealtime() = callbackFlow<List<Prestamo>> {
        val listener: ListenerRegistration = movimientosCollection
            .orderBy("fecha", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.toObjects(Prestamo::class.java) ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }
}
