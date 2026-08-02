package com.eventickets.app.di

import com.eventickets.app.data.firebase.FirebaseSessionManager
import com.eventickets.app.domain.session.SessionManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.dsl.module

/**
 * Instâncias singleton dos SDKs do Firebase usados pelo app. Nenhuma ViewModel/tela injeta
 * `FirebaseAuth`/`FirebaseFirestore` diretamente — sempre através das portas de domínio
 * (`AuthRepository`, `SessionManager`, e futuramente `EventRepository`/`PurchaseRepository`).
 */
val firebaseModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single<SessionManager> { FirebaseSessionManager(get()) }
}
