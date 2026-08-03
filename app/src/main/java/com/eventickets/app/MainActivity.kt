package com.eventickets.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.presentation.navigation.AppNavGraph

/**
 * Activity única (single-activity architecture). Só monta o tema e o grafo de navegação —
 * nenhuma regra de negócio, nenhuma lógica de tela.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Precisa vir antes de qualquer outra chamada (inclusive super.onCreate) — é o que
        // troca o tema da janela de Theme.EventTicketsApp.Splash de volta para
        // Theme.EventTicketsApp assim que o primeiro frame do Compose está pronto.
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            EventTicketsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AppNavGraph()
                }
            }
        }
    }
}
