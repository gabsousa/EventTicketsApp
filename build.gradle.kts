plugins {
    id("com.android.application") version "8.5.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.24" apply false
    id("com.google.gms.google-services") version "4.4.2" apply false
    id("com.google.firebase.crashlytics") version "3.0.2" apply false
    id("jacoco")
}

// Versão fixa do JaCoCo — a que acompanha o Gradle 8.9 tem suporte incompleto a bytecode
// gerado pelo Kotlin 1.9/JDK 17; 0.8.11 é a primeira com esse suporte consolidado.
jacoco {
    toolVersion = "0.8.11"
}
