plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
    id("jacoco")
}

// Versão fixa do JaCoCo (gradle/libs.versions.toml) — a que acompanha o Gradle 8.9 tem suporte
// incompleto a bytecode gerado pelo Kotlin 1.9/JDK 17; 0.8.11 é a primeira com esse suporte
// consolidado.
jacoco {
    toolVersion = libs.versions.jacoco.get()
}
