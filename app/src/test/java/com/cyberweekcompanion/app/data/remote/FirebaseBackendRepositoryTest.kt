package com.cyberweekcompanion.app.data.remote

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class FirebaseBackendRepositoryTest {
    @Test fun sharedDataCollectionsAreScopedToTheAuthenticatedUser() {
        assertEquals(
            "users/user-123/connectionRequests",
            FirebaseCollectionPaths.forUser("user-123", "connectionRequests")
        )
        assertEquals(
            "users/user-123/conversations",
            FirebaseCollectionPaths.forUser("user-123", "conversations")
        )
    }

    @Test fun privateCollectionsRequireAnAuthenticatedUserAndKnownCollection() {
        val missingUser = org.junit.Assert.assertThrows(FirebaseAuthenticationRequiredException::class.java) {
            FirebaseCollectionPaths.forUser(null, "conversations")
        }
        assertEquals(FirebaseFailureKind.AUTHENTICATION_REQUIRED, classifyFirebaseFailure(missingUser))
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            FirebaseCollectionPaths.forUser("user-123", "profiles")
        }
    }

    @Test fun mapsFirestorePermissionNetworkAndAuthenticationCodesWithoutAProjectConnection() {
        assertEquals(FirebaseFailureKind.NETWORK, classifyFirestoreCode("UNAVAILABLE"))
        assertEquals(FirebaseFailureKind.NETWORK, classifyFirestoreCode("DEADLINE_EXCEEDED"))
        assertEquals(FirebaseFailureKind.PERMISSION_DENIED, classifyFirestoreCode("PERMISSION_DENIED"))
        assertEquals(FirebaseFailureKind.AUTHENTICATION_REQUIRED, classifyFirestoreCode("UNAUTHENTICATED"))
    }

    @Test fun firebaseCallResultPreservesSuccessAndOriginalFailure() = runBlocking {
        assertEquals(FirebaseCallResult.Success("ready"), runFirebaseCall { "ready" })

        val error = IllegalStateException("offline")
        val result = runFirebaseCall<Int> { throw error }
        assertTrue(result is FirebaseCallResult.Failure)
        result as FirebaseCallResult.Failure
        assertEquals(FirebaseFailureKind.UNKNOWN, result.failure.kind)
        assertSame(error, result.failure.cause)
    }
}
