package com.eventickets.app.di

import org.koin.core.module.Module

/**
 * Lista única de módulos passada ao `startKoin`. Um ponto de composição para toda a árvore
 * de dependências do app (Composition Root).
 */
val appModules: List<Module> = listOf(
    networkModule,
    databaseModule,
    firebaseModule,
    repositoryModule,
    useCaseModule,
    viewModelModule,
)
