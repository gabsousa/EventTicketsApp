package com.eventickets.app.core.designsystem.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Escala de espaçamento única do app (grid de 8dp), exposta via CompositionLocal.
 * Evita números mágicos de padding espalhados (DRY) e mantém ritmo visual consistente.
 * Nomes numéricos (não xs/sm/md) para deixar o valor em dp explícito em cada uso.
 */
data class Spacing(
    val space4: Dp = 4.dp,
    val space8: Dp = 8.dp,
    val space12: Dp = 12.dp,
    val space16: Dp = 16.dp,
    val space24: Dp = 24.dp,
    val space32: Dp = 32.dp,
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }
