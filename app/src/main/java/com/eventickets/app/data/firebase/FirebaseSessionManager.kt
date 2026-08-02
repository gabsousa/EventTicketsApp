package com.eventickets.app.data.firebase

import com.eventickets.app.domain.session.SessionManager
import com.google.firebase.auth.FirebaseAuth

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
}
