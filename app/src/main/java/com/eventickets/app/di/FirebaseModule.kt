package com.eventickets.app.di

import com.eventickets.app.data.firebase.FirebaseAnalyticsTracker
import com.eventickets.app.data.firebase.FirebaseSessionManager
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.session.SessionManager
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * Instâncias singleton dos SDKs do Firebase usados pelo app. Nenhuma ViewModel/tela injeta
 * `FirebaseAuth`/`FirebaseFirestore`/`FirebaseAnalytics` diretamente — sempre através das
 * portas de domínio (`AuthRepository`, `SessionManager`, `AnalyticsTracker`, `EventRepository`,
 * `PurchaseRepository`).
 */
val firebaseModule = module {
    single { FirebaseAuth.getInstance() }

    single {
        FirebaseFirestore.getInstance().apply {
            // Cache offline do próprio SDK do Firestore — substitui o Room que existia antes
            // da migração; não há necessidade de uma segunda camada de cache local.
            firestoreSettings = firestoreSettings { setLocalCacheSettings(persistentCacheSettings {}) }
        }
    }

    single { FirebaseAnalytics.getInstance(androidContext()) }
    single { FirebaseCrashlytics.getInstance() }

    single<SessionManager> { FirebaseSessionManager(get()) }
    single<AnalyticsTracker> { FirebaseAnalyticsTracker(get()) }
}
