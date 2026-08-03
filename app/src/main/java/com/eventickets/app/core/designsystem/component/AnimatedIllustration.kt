package com.eventickets.app.core.designsystem.component

import androidx.annotation.RawRes
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.eventickets.app.R

/**
 * Wrapper único para todas as animações Lottie do app (loading, estado vazio, erro, sucesso de
 * compra, decorativas). Centraliza aqui para não duplicar `rememberLottieComposition` +
 * `animateLottieCompositionAsState` em cada tela.
 *
 * Sem [contentDescription], a animação fica fora da árvore de semântica (decorativa) — o
 * TalkBack não a anuncia. Quando o carregamento/estado já tem um texto próprio anunciado por
 * [com.eventickets.app.core.ui.accessibleStatus] no container pai, deixe `contentDescription`
 * nulo para não duplicar o anúncio.
 */
@Composable
fun AnimatedIllustration(
    @RawRes animationRes: Int,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    iterations: Int = LottieConstants.IterateForever,
    speed: Float = 1f,
    contentDescription: String? = null,
    onFinished: (() -> Unit)? = null,
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(animationRes))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = iterations,
        speed = speed,
    )

    if (onFinished != null) {
        LaunchedEffect(progress, iterations) {
            if (iterations != LottieConstants.IterateForever && progress == 1f) {
                onFinished()
            }
        }
    }

    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else {
        Modifier.clearAndSetSemantics {}
    }

    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier
            .size(size)
            .then(semanticsModifier),
    )
}
