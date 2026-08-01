package com.eventickets.app

import android.app.Application
import com.eventickets.app.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

/**
 * Composition Root: inicia o Koin com todos os módulos. Único ponto onde a árvore de
 * dependências é montada — o resto do app apenas as consome por injeção.
 */
class EventTicketsApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.ERROR else Level.NONE)
            androidContext(this@EventTicketsApplication)
            modules(appModules)
        }
    }
}
