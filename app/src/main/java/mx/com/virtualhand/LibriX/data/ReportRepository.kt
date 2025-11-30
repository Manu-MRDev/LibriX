package mx.com.virtualhand.LibriX.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import mx.com.virtualhand.LibriX.domain.Genero
import mx.com.virtualhand.LibriX.domain.Prestamo
import mx.com.virtualhand.LibriX.domain.Libro

class ReportRepository(
    private val db: FirebaseFirestore
) {

    fun listenProducts(): Flow<List<Libro>> = callbackFlow {
        val sub = db.collection("Libros")
            .addSnapshotListener { snap, _ ->
                if (snap != null) trySend(snap.toObjects(Libro::class.java))
            }
        awaitClose { sub.remove() }
    }

    fun listenCategories(): Flow<List<Genero>> = callbackFlow {
        val sub = db.collection("Generos") // 🔹 nombre exacto de la colección
            .addSnapshotListener { snap, _ ->
                if (snap != null) trySend(snap.toObjects(Genero::class.java))
            }
        awaitClose { sub.remove() }
    }

    fun listenMovements(): Flow<List<Prestamo>> = callbackFlow {
        val sub = db.collection("Prestamos") // 🔹 nombre exacto de la colección
            .orderBy("fecha", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(10)
            .addSnapshotListener { snap, _ ->
                if (snap != null) trySend(snap.toObjects(Prestamo::class.java))
            }
        awaitClose { sub.remove() }
    }
}
