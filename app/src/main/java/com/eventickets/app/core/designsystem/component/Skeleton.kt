package com.eventickets.app.core.designsystem.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing

/**
 * Bloco de esqueleto com animação de shimmer. Base para placeholders de carregamento,
 * oferecendo percepção de velocidade melhor que um spinner puro.
 */
@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shimmer-alpha",
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha)),
    )
}

/** Placeholder pronto que imita uma lista de cards de evento durante o carregamento. */
@Composable
fun EventListSkeleton(
    modifier: Modifier = Modifier,
    itemCount: Int = 5,
) {
    Column(modifier = modifier.padding(MaterialTheme.spacing.md)) {
        repeat(itemCount) {
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .padding(bottom = MaterialTheme.spacing.md),
            )
        }
    }
}

/**
 * Placeholder pronto que imita o layout da Home (banner em destaque + grid de 2 colunas)
 * durante o carregamento. Composto a partir de [SkeletonBox] — nenhuma lógica nova, só a
 * disposição específica da tela.
 */
@Composable
fun HomeSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(MaterialTheme.spacing.md)) {
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.lg))
        repeat(HOME_SKELETON_ROWS) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
            ) {
                repeat(HOME_SKELETON_COLUMNS) {
                    SkeletonBox(
                        modifier = Modifier
                            .weight(1f)
                            .height(200.dp),
                    )
                }
            }
            if (row != HOME_SKELETON_ROWS - 1) {
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.md))
            }
        }
    }
}

private const val HOME_SKELETON_ROWS = 3
private const val HOME_SKELETON_COLUMNS = 2

/** Placeholder pronto que imita uma lista simples de texto (ex.: nomes de cidade). */
@Composable
fun CityPickerSkeleton(
    modifier: Modifier = Modifier,
    itemCount: Int = 8,
) {
    Column(modifier = modifier.padding(MaterialTheme.spacing.md)) {
        repeat(itemCount) {
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(20.dp)
                    .padding(bottom = MaterialTheme.spacing.lg),
            )
        }
    }
}

/**
 * Placeholder pronto que imita a tela de detalhes do evento: imagem + linhas de texto do
 * cabeçalho + linhas de tipos de ingresso. Composto a partir de [SkeletonBox].
 */
@Composable
fun EventDetailsSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            cornerRadius = 0.dp,
        )
        Column(Modifier.padding(MaterialTheme.spacing.md)) {
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(28.dp),
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.sm))
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .height(18.dp),
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.md))
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.lg))
            repeat(EVENT_DETAILS_SKELETON_ROWS) {
                SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .padding(bottom = MaterialTheme.spacing.md),
                )
            }
        }
    }
}

private const val EVENT_DETAILS_SKELETON_ROWS = 3

@Preview(showBackground = true)
@Composable
private fun SkeletonPreview() {
    EventTicketsTheme { EventListSkeleton() }
}

@Preview(showBackground = true)
@Composable
private fun HomeSkeletonPreview() {
    EventTicketsTheme { HomeSkeleton() }
}

@Preview(showBackground = true)
@Composable
private fun CityPickerSkeletonPreview() {
    EventTicketsTheme { CityPickerSkeleton() }
}

@Preview(showBackground = true)
@Composable
private fun EventDetailsSkeletonPreview() {
    EventTicketsTheme { EventDetailsSkeleton() }
}
