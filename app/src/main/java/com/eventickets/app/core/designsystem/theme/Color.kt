package com.eventickets.app.core.designsystem.theme

import androidx.compose.ui.graphics.Color

/**
 * Paleta única do app — só tons de azul como identidade principal, inspirada em apps
 * financeiros modernos (Cielo, Nubank, PicPay). Centralizada aqui para que nenhuma tela
 * use cores "mágicas" soltas no meio do código.
 *
 * O app usa fundo branco/claro sempre — não há paleta escura própria (ver `Theme.kt`).
 */
val Primary = Color(0xFF2563EB)
val PrimaryDark = Color(0xFF1D4ED8)
val PrimaryLight = Color(0xFF60A5FA)
val Secondary = Color(0xFF7C3AED)

val Background = Color(0xFFF8FAFC)
val Surface = Color(0xFFFFFFFF)
val Border = Color(0xFFE2E8F0)

val Success = Color(0xFF10B981)
val Warning = Color(0xFFF59E0B)

/** ~4.83:1 sobre branco — atende WCAG AA (4.5:1) para texto normal; #EF4444 original ficava em ~3.76:1. */
val ErrorRed = Color(0xFFDC2626)

val TextPrimary = Color(0xFF0F172A)
val TextSecondary = Color(0xFF64748B)

/** Fundo suave usado por overlays sobre imagem (banners, hero do EventDetails). */
val ScrimStart = Color(0x00000000)
val ScrimEnd = Color(0x99000000)
