/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 * - José Pedro Moreira - a22406337
 * - Ahmed Al-Majmaie - a22407520
 * Universidade Lusófona - Engenharia Informática
 */
package pt.ulusofona.seen.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Repositório responsável pela autenticação e gestão básica do perfil do utilizador no Firebase.
 */
class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    fun isLoggedIn(): Boolean = auth.currentUser != null

    suspend fun login(email: String, password: String): Result<FirebaseUser> =
        suspendCancellableCoroutine { continuation ->
            auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener { result ->
                    val user = result.user
                    if (user != null) {
                        continuation.resume(Result.success(user))
                    } else {
                        continuation.resume(Result.failure(Exception("Utilizador não encontrado.")))
                    }
                }
                .addOnFailureListener { e ->
                    continuation.resume(Result.failure(e))
                }
        }

    suspend fun register(name: String, email: String, password: String): Result<FirebaseUser> =
        suspendCancellableCoroutine { continuation ->
            auth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener { result ->
                    val user = result.user
                    if (user == null) {
                        continuation.resume(Result.failure(Exception("Erro ao criar conta.")))
                        return@addOnSuccessListener
                    }

                    // Guarda o nome no perfil do Firebase Auth
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(name.trim())
                        .build()
                    user.updateProfile(profileUpdates)

                    // Cria o documento base do utilizador no Cloud Firestore (users/{uid})
                    val userData = hashMapOf(
                        "uid" to user.uid,
                        "name" to name.trim(),
                        "email" to email.trim(),
                        "createdAt" to System.currentTimeMillis()
                    )

                    db.collection("users")
                        .document(user.uid)
                        .set(userData)
                        .addOnSuccessListener {
                            continuation.resume(Result.success(user))
                        }
                        .addOnFailureListener { e ->
                            continuation.resume(Result.failure(e))
                        }
                }
                .addOnFailureListener { e ->
                    continuation.resume(Result.failure(e))
                }
        }

    /**
     * Obtém o nome persistido do utilizador no Cloud Firestore (users/{uid}).
     */
    suspend fun getUserName(uid: String): String? =
        suspendCancellableCoroutine { continuation ->
            db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener { document ->
                    val storedName = document.getString("name")?.trim()?.takeIf { it.isNotEmpty() }
                    continuation.resume(storedName)
                }
                .addOnFailureListener {
                    continuation.resume(null)
                }
        }

    /**
     * Atualiza o nome do utilizador no Firebase Authentication e no Cloud Firestore.
     */
    suspend fun updateUserName(newName: String): Result<String> =
        suspendCancellableCoroutine { continuation ->
            val user = auth.currentUser
            if (user == null) {
                continuation.resume(Result.failure(Exception("Sessão expirada. Inicia sessão novamente.")))
                return@suspendCancellableCoroutine
            }

            val cleanName = newName.trim()
            if (cleanName.isEmpty()) {
                continuation.resume(Result.failure(Exception("O nome não pode estar vazio.")))
                return@suspendCancellableCoroutine
            }

            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(cleanName)
                .build()

            user.updateProfile(profileUpdates)
                .addOnSuccessListener {
                    val userData = mapOf(
                        "uid" to user.uid,
                        "name" to cleanName,
                        "email" to (user.email ?: "")
                    )
                    db.collection("users")
                        .document(user.uid)
                        .set(userData, SetOptions.merge())
                        .addOnSuccessListener {
                            continuation.resume(Result.success(cleanName))
                        }
                        .addOnFailureListener { e ->
                            continuation.resume(Result.failure(e))
                        }
                }
                .addOnFailureListener { e ->
                    continuation.resume(Result.failure(e))
                }
        }

    /**
     * Termina a sessão atual no Firebase Authentication.
     */
    fun logout() {
        auth.signOut()
    }
}