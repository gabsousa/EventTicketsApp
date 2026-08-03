import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    id("jacoco")
}

// Credenciais Cielo Smart lidas de local.properties (nunca versionado — veja .gitignore).
// O Emulador Cielo valida que accessToken/clientID sejam strings não vazias antes de
// processar o pedido; sem isso ele responde code=2 "Parâmetros inválidos: Json inválido".
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    namespace = "com.eventickets.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.eventickets.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // A URL base fica no BuildConfig para nunca vazar regra de infraestrutura
        // para dentro das camadas de domínio/apresentação.
        buildConfigField("String", "BASE_URL", "\"https://api.eventickets.dev/\"")
        // Cielo Smart — credenciais obrigatórias (Client-ID e Access Token) obtidas no
        // Portal de Desenvolvedores da Cielo (docs.cielo.com.br/cielo-smart/docs/autenticacao-e-credenciais).
        // Defina CIELO_ACCESS_TOKEN e CIELO_CLIENT_ID em local.properties (nunca no gradle
        // versionado). Vazio faz o Emulador Cielo rejeitar o pedido como JSON inválido.
        buildConfigField(
            "String",
            "CIELO_ACCESS_TOKEN",
            "\"${localProperties.getProperty("CIELO_ACCESS_TOKEN", "")}\"",
        )
        buildConfigField(
            "String",
            "CIELO_CLIENT_ID",
            "\"${localProperties.getProperty("CIELO_CLIENT_ID", "")}\"",
        )
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        // Habilita java.time (LocalDateTime, DateTimeFormatter) em minSdk 24.
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // ---------- Desugaring (java.time em minSdk 24) ----------
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    // ---------- Compose / UI ----------
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // ---------- Lifecycle / ViewModel ----------
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.3")

    // ---------- Navigation ----------
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // ---------- Dependency Injection: Koin ----------
    implementation("io.insert-koin:koin-android:3.5.6")
    implementation("io.insert-koin:koin-androidx-compose:3.5.6")

    // ---------- Coroutines / Flow ----------
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // ---------- Rede: Retrofit + OkHttp + Kotlin Serialization ----------
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.jakewharton.retrofit:retrofit2-kotlinx-serialization-converter:1.0.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")

    // ---------- Imagens: Coil ----------
    implementation("io.coil-kt:coil-compose:2.6.0")

    // ---------- Animações: Lottie ----------
    implementation("com.airbnb.android:lottie-compose:6.4.0")

    // ---------- Firebase ----------
    implementation(platform("com.google.firebase:firebase-bom:33.5.1"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-analytics-ktx")
    implementation("com.google.firebase:firebase-crashlytics-ktx")
    // Ponte suspend/await para Task<T> do Firebase (signInWithEmailAndPassword, .get(), etc.).
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")

    // ---------- Preferências do usuário: DataStore ----------
    // Cidade selecionada e ordenação da Search — nunca Room para isso (não é dado de catálogo).
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // ---------- Testes ----------
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    testImplementation("app.cash.turbine:turbine:1.1.0")
    testImplementation("io.insert-koin:koin-test:3.5.6")
    testImplementation("io.insert-koin:koin-test-junit4:3.5.6")
    testImplementation("io.mockk:mockk:1.13.11")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.06.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

// MockK usa manipulação de bytecode (self-attach) para mockar classes finais (ex.: os SDKs do
// Firebase) em testes JVM puros — sem essa flag o agente falha ao se anexar na própria JVM em
// alguns runners de teste no JDK 17.
tasks.withType<Test> {
    jvmArgs("-Djdk.attach.allowAttachSelf=true")
    extensions.configure<JacocoTaskExtension> {
        isIncludeNoLocationClasses = true
        excludes = listOf("jdk.internal.*")
    }
}

// ---------- JaCoCo: cobertura de testes unitários (variante debug) ----------
// Pacotes/arquivos gerados ou sem lógica de negócio (R, BuildConfig, Manifest, previews do
// Compose etc.) não agregam valor à métrica de cobertura e distorcem o percentual real.
val jacocoFileFilter = listOf(
    // Android/AGP
    "**/R.class",
    "**/R$*.class",
    "**/BuildConfig.*",
    "**/Manifest*.*",
    "**/*Test*.*",
    "android/**/*.*",
    // DataBinding / navigation-safe-args (não usados aqui, mas padrão de mercado manter)
    "**/databinding/*",
    "**/android/databinding/*",
    "**/androidx/databinding/*",
    "**/*_ViewBinding*.*",
    // Compose: código gerado pelo compilador e previews não representam lógica própria
    "**/*ComposableSingletons*.*",
    "**/*\$Preview*.*",
    "**/*Preview.class",
    "**/*Preview$*.class",
    // Koin: definições de módulo geradas via DSL não são lógica de negócio
    "**/di/**/*ModuleKt*.*",
    // Serialização Kotlinx: serializers gerados por plugin de compilador
    "**/*\$serializer.*",
    // Hilt/Dagger (caso venha a ser adotado) — mantido por padrão de mercado
    "**/*_Factory.*",
    "**/*_MembersInjector.*",
    "**/Dagger*Component*.*",
    "**/*Module_*Factory.*",
    "**/hilt_aggregated_deps/**",
    "**/*_HiltModules*.*",
    "**/*_Hilt*.*",
)

val debugTree = fileTree("${layout.buildDirectory.get()}/tmp/kotlin-classes/debug") {
    exclude(jacocoFileFilter)
}
val mainSrc = "${project.projectDir}/src/main/java"

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")
    group = "Reporting"
    description = "Gera relatório HTML/XML de cobertura dos testes unitários (variante debug)."

    reports {
        xml.required.set(true)
        html.required.set(true)
    }

    sourceDirectories.setFrom(files(mainSrc))
    classDirectories.setFrom(files(debugTree))
    executionData.setFrom(
        fileTree(layout.buildDirectory.get()) {
            include("jacoco/testDebugUnitTest.exec")
        },
    )
}
