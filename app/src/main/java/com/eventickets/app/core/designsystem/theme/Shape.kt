package com.eventickets.app.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Cantos sempre arredondados, em graus diferentes por categoria de componente:
 * `medium` (16dp) para botões/campos, `large` (20dp) para cards.
 */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/** Bottom Navigation: só os cantos superiores arredondados (24dp), a barra "flutua" no rodapé. */
val BottomNavigationShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

/** Cantos totalmente arredondados — usado por pílulas (FilterHeader, seleção da Bottom Nav). */
val PillShape = RoundedCornerShape(percent = 50)

/** Só os cantos superiores arredondados, no raio de um card (20dp) — imagem no topo de um card. */
val CardImageTopShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
