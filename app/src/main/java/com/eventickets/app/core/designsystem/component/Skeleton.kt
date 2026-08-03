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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.accessibleStatus

/**
 * Bloco de esqueleto com animação de shimmer. Átomo base de todo carregamento de conteúdo
 * no app — nunca um [androidx.compose.material3.CircularProgressIndicator] solto para
 * representar lista/tela carregando, sempre uma composição de [SkeletonBox].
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

/**
 * Placeholder de um card (imagem opcional + linhas de texto), no mesmo formato geral de
 * [EventCard]/[TicketCard]. É a peça reutilizável para QUALQUER lugar do app que carregue
 * algo em formato de card — usada por [EventListSkeleton], [HomeSkeleton] e
 * [EventDetailsSkeleton] para garantir a mesma linguagem visual em todo o app.
 */
@Composable
fun SkeletonCard(
    modifier: Modifier = Modifier,
    showImage: Boolean = true,
    lineCount: Int = 3,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (showImage) {
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                cornerRadius = 20.dp,
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.space8))
        }
        repeat(lineCount) { index ->
            val isLastLine = index == lineCount - 1
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth(if (isLastLine) 0.4f else 0.85f)
                    .height(16.dp),
            )
            if (!isLastLine) {
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.space4))
            }
        }
    }
}

/**
 * Placeholder de um banner largo (carrossel de destaques, imagem de cabeçalho...).
 * Peça reutilizável para qualquer bloco de imagem em destaque carregando.
 */
@Composable
fun SkeletonBanner(
    modifier: Modifier = Modifier,
    height: Dp = 180.dp,
) {
    SkeletonBox(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        cornerRadius = 20.dp,
    )
}

/**
 * Lista vertical de itens de esqueleto repetidos, com o item em si totalmente customizável
 * via [itemContent] — permite representar tanto uma lista de cards ([SkeletonCard]) quanto
 * uma lista de linhas de texto simples (ex.: nomes de cidade), sem duplicar o loop/spacing
 * em cada tela.
 */
@Composable
fun SkeletonList(
    modifier: Modifier = Modifier,
    itemCount: Int = 5,
    itemSpacing: Dp = MaterialTheme.spacing.space16,
    itemContent: @Composable () -> Unit = { SkeletonCard() },
) {
    Column(modifier = modifier) {
        repeat(itemCount) {
            itemContent()
            Spacer(modifier = Modifier.height(itemSpacing))
        }
    }
}

/** Placeholder pronto que imita uma lista de cards de evento durante o carregamento. */
@Composable
fun EventListSkeleton(
    modifier: Modifier = Modifier,
    itemCount: Int = 5,
) {
    SkeletonList(
        modifier = modifier
            .padding(MaterialTheme.spacing.space16)
            .accessibleStatus(stringResource(R.string.content_desc_loading_events)),
        itemCount = itemCount,
    ) {
        SkeletonCard(lineCount = 3)
    }
}

/**
 * Placeholder pronto que imita o layout da Home (banner em destaque + grid de 2 colunas)
 * durante o carregamento. Composto a partir de [SkeletonBanner] e [SkeletonCard].
 */
@Composable
fun HomeSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .padding(MaterialTheme.spacing.space16)
            .accessibleStatus(stringResource(R.string.content_desc_loading_featured_events)),
    ) {
        SkeletonBanner()
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.space24))
        repeat(HOME_SKELETON_ROWS) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.space16),
            ) {
                repeat(HOME_SKELETON_COLUMNS) {
                    SkeletonCard(modifier = Modifier.weight(1f), lineCount = 2)
                }
            }
            if (row != HOME_SKELETON_ROWS - 1) {
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.space16))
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
    SkeletonList(
        modifier = modifier
            .padding(MaterialTheme.spacing.space16)
            .accessibleStatus(stringResource(R.string.content_desc_loading_cities)),
        itemCount = itemCount,
    ) {
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(20.dp),
        )
    }
}

/**
 * Placeholder pronto que imita a tela de detalhes do evento: banner + linhas de texto do
 * cabeçalho + lista de tipos de ingresso. Composto a partir de [SkeletonBanner],
 * [SkeletonBox] e [SkeletonList]/[SkeletonCard].
 */
@Composable
fun EventDetailsSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .accessibleStatus(stringResource(R.string.content_desc_loading_event_details)),
    ) {
        SkeletonBanner(height = 220.dp)
        Column(Modifier.padding(MaterialTheme.spacing.space16)) {
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(28.dp),
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.space8))
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .height(18.dp),
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.space16))
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.space24))
            SkeletonList(itemCount = EVENT_DETAILS_SKELETON_ROWS) {
                SkeletonCard(showImage = false, lineCount = 2)
            }
        }
    }
}

private const val EVENT_DETAILS_SKELETON_ROWS = 3

/**
 * Placeholder pronto que imita o layout da tela de perfil: avatar circular + duas linhas de
 * texto (nome/e-mail) + um card de informações, durante o carregamento.
 */
@Composable
fun ProfileSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(MaterialTheme.spacing.space24)
            .accessibleStatus(stringResource(R.string.content_desc_loading_profile)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SkeletonBox(
            modifier = Modifier.size(96.dp),
            cornerRadius = 48.dp,
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.space16))
        SkeletonBox(modifier = Modifier.fillMaxWidth(0.5f).height(20.dp))
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.space8))
        SkeletonBox(modifier = Modifier.fillMaxWidth(0.7f).height(16.dp))
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.space32))
        SkeletonCard(showImage = false, lineCount = 3, modifier = Modifier.fillMaxWidth())
    }
}

@Preview(showBackground = true)
@Composable
private fun SkeletonBoxPreview() {
    EventTicketsTheme {
        SkeletonBox(modifier = Modifier.fillMaxWidth().height(56.dp).padding(MaterialTheme.spacing.space16))
    }
}

@Preview(showBackground = true)
@Composable
private fun SkeletonCardPreview() {
    EventTicketsTheme {
        SkeletonCard(modifier = Modifier.padding(MaterialTheme.spacing.space16))
    }
}

@Preview(showBackground = true)
@Composable
private fun SkeletonBannerPreview() {
    EventTicketsTheme {
        SkeletonBanner(modifier = Modifier.padding(MaterialTheme.spacing.space16))
    }
}

@Preview(showBackground = true)
@Composable
private fun SkeletonListPreview() {
    EventTicketsTheme {
        SkeletonList(modifier = Modifier.padding(MaterialTheme.spacing.space16), itemCount = 3)
    }
}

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
private fun ProfileSkeletonPreview() {
    EventTicketsTheme { ProfileSkeleton() }
}

@Preview(showBackground = true)
@Composable
private fun EventDetailsSkeletonPreview() {
    EventTicketsTheme { EventDetailsSkeleton() }
}
