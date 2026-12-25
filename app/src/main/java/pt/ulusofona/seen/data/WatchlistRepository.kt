/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 *  - José Pedro Moreira - a22406337
 *  - Ahmed Al-Majmaie - a22407520
 * Universidade Lusófona - Engenharia Informática
 */
package pt.ulusofona.seen.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import pt.ulusofona.seen.model.WatchStatus
import pt.ulusofona.seen.model.WatchlistItem
import kotlin.coroutines.resume

class WatchlistRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private fun watchlistCollection(uid: String) =
        db.collection("users").document(uid).collection("watchlist")

    fun observeWatchlist(uid: String): Flow<List<WatchlistItem>> = callbackFlow {
        val registration = watchlistCollection(uid)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents
                    ?.mapNotNull { it.toObject(WatchlistItem::class.java) }
                    .orEmpty()
                trySend(items)
            }

        awaitClose { registration.remove() }
    }

    suspend fun saveItem(uid: String, item: WatchlistItem): Result<Unit> =
        suspendCancellableCoroutine { continuation ->
            watchlistCollection(uid)
                .document(item.imdbId)
                .set(item.copy(updatedAt = System.currentTimeMillis()))
                .addOnSuccessListener {
                    continuation.resume(Result.success(Unit))
                }
                .addOnFailureListener { e ->
                    continuation.resume(Result.failure(e))
                }
        }

    suspend fun updateStatus(uid: String, imdbId: String, status: WatchStatus): Result<Unit> =
        suspendCancellableCoroutine { continuation ->
            watchlistCollection(uid)
                .document(imdbId)
                .update(
                    mapOf(
                        "status" to status.name,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .addOnSuccessListener {
                    continuation.resume(Result.success(Unit))
                }
                .addOnFailureListener { e ->
                    continuation.resume(Result.failure(e))
                }
        }

    suspend fun removeItem(uid: String, imdbId: String): Result<Unit> =
        suspendCancellableCoroutine { continuation ->
            watchlistCollection(uid)
                .document(imdbId)
                .delete()
                .addOnSuccessListener {
                    continuation.resume(Result.success(Unit))
                }
                .addOnFailureListener { e ->
                    continuation.resume(Result.failure(e))
                }
        }
    suspend fun updateFavorite(uid: String, imdbId: String, isFavorite: Boolean): Result<Unit> =
        suspendCancellableCoroutine { continuation ->
            watchlistCollection(uid)
                .document(imdbId)
                .update(
                    mapOf(
                        "isFavorite" to isFavorite,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .addOnSuccessListener {
                    continuation.resume(Result.success(Unit))
                }
                .addOnFailureListener { e ->
                    continuation.resume(Result.failure(e))
                }
        }

    suspend fun updateRating(uid: String, imdbId: String, rating: Int): Result<Unit> =
        suspendCancellableCoroutine { continuation ->
            watchlistCollection(uid)
                .document(imdbId)
                .update(
                    mapOf(
                        "userRating" to rating.coerceIn(0, 5),
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .addOnSuccessListener {
                    continuation.resume(Result.success(Unit))
                }
                .addOnFailureListener { e ->
                    continuation.resume(Result.failure(e))
                }
        }
}
