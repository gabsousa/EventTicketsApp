package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme

/**
 * Estado de carregamento de tela inteira: indicador centralizado ocupando todo o espaço
 * disponível. Use para telas sem um [Skeleton][SkeletonBox] dedicado ainda — quando existir
 * um específico para a tela, prefira-o (melhor percepção de velocidade).
 */
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingScreenPreview() {
    EventTicketsTheme { LoadingScreen() }
}
