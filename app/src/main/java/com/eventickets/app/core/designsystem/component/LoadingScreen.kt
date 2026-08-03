package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieConstants
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.ui.accessibleStatus

/**
 * Estado de carregamento de tela inteira: indicador centralizado ocupando todo o espaço
 * disponível. Use para telas sem um [Skeleton][SkeletonBox] dedicado ainda — quando existir
 * um específico para a tela, prefira-o (melhor percepção de velocidade).
 */
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .accessibleStatus(stringResource(R.string.content_desc_loading_content)),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedIllustration(
            animationRes = R.raw.loading,
            size = 120.dp,
            iterations = LottieConstants.IterateForever,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingScreenPreview() {
    EventTicketsTheme { LoadingScreen() }
}
