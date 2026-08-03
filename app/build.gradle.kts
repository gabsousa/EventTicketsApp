import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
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
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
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
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    // ---------- Compose / UI ----------
    implementation(platform(libs.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // ---------- Lifecycle / ViewModel ----------
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // ---------- Navigation ----------
    implementation(libs.androidx.navigation.compose)

    // ---------- Dependency Injection: Koin ----------
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    // ---------- Coroutines / Flow ----------
    implementation(libs.kotlinx.coroutines.android)

    // ---------- Kotlin Serialization (payload do deep link Cielo Smart) ----------
    implementation(libs.kotlinx.serialization.json)

    // ---------- Imagens: Coil ----------
    implementation(libs.coil.compose)

    // ---------- Animações: Lottie ----------
    implementation(libs.lottie.compose)

    // ---------- Geração de QR Code (ver TicketQRCode.kt) ----------
    implementation(libs.zxing.core)

    // ---------- Firebase ----------
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth.ktx)
    implementation(libs.firebase.firestore.ktx)
    implementation(libs.firebase.analytics.ktx)
    implementation(libs.firebase.crashlytics.ktx)
    // Ponte suspend/await para Task<T> do Firebase (signInWithEmailAndPassword, .get(), etc.).
    implementation(libs.kotlinx.coroutines.play.services)

    // ---------- Preferências do usuário: DataStore ----------
    // Cidade selecionada e ordenação da Search — nunca Room para isso (não é dado de catálogo).
    implementation(libs.androidx.datastore.preferences)

    // ---------- Testes ----------
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.koin.test)
    testImplementation(libs.koin.test.junit4)
    testImplementation(libs.mockk)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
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
