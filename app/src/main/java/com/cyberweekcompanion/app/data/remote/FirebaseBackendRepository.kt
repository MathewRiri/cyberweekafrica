package com.cyberweekcompanion.app.data.remote

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException

/** Auth and Firestore access for future shared networking features. This layer never signs in or syncs Room data. */
class FirebaseBackendRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    val currentUserId: String?
        get() = auth.currentUser?.uid

    fun connectionRequests(): CollectionReference =
        firestore.collection(FirebaseCollectionPaths.forUser(currentUserId, "connectionRequests"))

    fun privateConversations(): CollectionReference =
        firestore.collection(FirebaseCollectionPaths.forUser(currentUserId, "conversations"))

    companion object {
        /** Firebase is initialized by the Google Services plugin from app/google-services.json. */
        fun fromDefaultApp(): FirebaseBackendRepository = FirebaseBackendRepository(
            auth = FirebaseAuth.getInstance(),
            firestore = FirebaseFirestore.getInstance()
        )
    }
}

internal object FirebaseCollectionPaths {
    fun forUser(userId: String?, collection: String): String {
        val authenticatedUserId = userId?.takeIf(String::isNotBlank)
            ?: throw FirebaseAuthenticationRequiredException()
        require(collection == "connectionRequests" || collection == "conversations") {
            "Unsupported Firebase collection."
        }
        return "users/$authenticatedUserId/$collection"
    }
}

class FirebaseAuthenticationRequiredException : IllegalStateException(
    "Sign-in is required before accessing shared attendee data."
)

enum class FirebaseFailureKind {
    NETWORK,
    PERMISSION_DENIED,
    AUTHENTICATION_REQUIRED,
    SERVICE_UNAVAILABLE,
    UNKNOWN
}

data class FirebaseOperationFailure(
    val kind: FirebaseFailureKind,
    val cause: Exception
)

sealed interface FirebaseCallResult<out T> {
    data class Success<T>(val value: T) : FirebaseCallResult<T>
    data class Failure(val failure: FirebaseOperationFailure) : FirebaseCallResult<Nothing>
}

/** Wrap future Firebase tasks without leaking SDK exceptions into UI or losing the original cause. */
suspend fun <T> runFirebaseCall(operation: suspend () -> T): FirebaseCallResult<T> = try {
    FirebaseCallResult.Success(operation())
} catch (error: Exception) {
    FirebaseCallResult.Failure(FirebaseOperationFailure(classifyFirebaseFailure(error), error))
}

fun classifyFirebaseFailure(error: Exception): FirebaseFailureKind = when (error) {
    is FirebaseAuthenticationRequiredException,
    is FirebaseAuthException -> FirebaseFailureKind.AUTHENTICATION_REQUIRED
    is FirebaseNetworkException -> FirebaseFailureKind.NETWORK
    is FirebaseFirestoreException -> classifyFirestoreCode(error.code.name)
    else -> FirebaseFailureKind.UNKNOWN
}

internal fun classifyFirestoreCode(codeName: String): FirebaseFailureKind = when (codeName) {
    "PERMISSION_DENIED" -> FirebaseFailureKind.PERMISSION_DENIED
    "UNAUTHENTICATED" -> FirebaseFailureKind.AUTHENTICATION_REQUIRED
    "UNAVAILABLE", "DEADLINE_EXCEEDED" -> FirebaseFailureKind.NETWORK
    else -> FirebaseFailureKind.SERVICE_UNAVAILABLE
}
