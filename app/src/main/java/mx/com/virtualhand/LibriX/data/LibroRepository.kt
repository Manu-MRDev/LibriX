package mx.com.virtualhand.LibriX.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import mx.com.virtualhand.LibriX.domain.Libro

class LibroRepository(private val db: FirebaseFirestore) {

    private val collection = db.collection("Libros")

    fun addOrUpdateProduct(product: Libro, onComplete: (Boolean) -> Unit) {
        val docRef = if (product.id.isEmpty()) collection.document() else collection.document(product.id)
        docRef.set(product.copy(id = docRef.id))
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getProductsRealtime() = callbackFlow<List<Libro>> {
        val listener: ListenerRegistration = collection.addSnapshotListener { snapshot, _ ->
            val list = snapshot?.toObjects(Libro::class.java) ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    fun deleteProduct(id: String, onComplete: (Boolean) -> Unit) {
        collection.document(id)
            .delete()
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }
}
