package com.eventickets.app.data.firebase

import com.eventickets.app.domain.session.SessionManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * O Firebase Authentication já persiste a sessão localmente (sobrevive a reinícios do app) —
 * esta classe só expõe essa informação através da porta [SessionManager], sem guardar nenhum
 * estado próprio.
 */
class FirebaseSessionManager(
    private val firebaseAuth: FirebaseAuth,
) : SessionManager {
    override fun isUserAuthenticated(): Boolean = firebaseAuth.currentUser != null

    override fun currentUserId(): String? = firebaseAuth.currentUser?.uid

    override fun observeAuthState(): Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth -> trySend(auth.currentUser != null) }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()
}
