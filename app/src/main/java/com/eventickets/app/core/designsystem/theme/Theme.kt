package com.eventickets.app.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * Única paleta do app — sempre clara. Identidade visual (Cielo/fintech moderno) exige fundo
 * branco em qualquer contexto, então não existe uma paleta escura própria: mesmo que o
 * sistema esteja em modo escuro, o app renderiza com estas cores (todo o restante do app já
 * lê cor via `MaterialTheme.colorScheme`, nunca hardcoded, então a estrutura está pronta
 * para o dia em que uma paleta escura fizer sentido — só não é o caso hoje).
 */
private val AppColors = lightColorScheme(
    primary = Primary,
    onPrimary = Surface,
    primaryContainer = PrimaryLight,
    secondary = Secondary,
    onSecondary = Surface,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = Background,
    onSurfaceVariant = TextSecondary,
    outline = Border,
    outlineVariant = Border,
    error = ErrorRed,
    onError = Surface,
)

/**
 * Tema raiz do app. Único ponto que conhece cores/tipografia/formas.
 * Também injeta a escala de [Spacing] via CompositionLocal.
 *
 * `darkTheme` é mantido só por compatibilidade de assinatura (usado em `@Preview`s) — o
 * app sempre renderiza com a paleta clara, nunca fundo escuro (ver [AppColors]).
 *
 * Atalho de acesso: `MaterialTheme.spacing`.
 */
@Composable
fun EventTicketsTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalSpacing provides Spacing()) {
        MaterialTheme(
            colorScheme = AppColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

val MaterialTheme.spacing: Spacing
    @Composable get() = LocalSpacing.current
