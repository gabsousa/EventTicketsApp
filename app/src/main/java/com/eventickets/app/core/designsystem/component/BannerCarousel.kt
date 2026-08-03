package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.PillShape
import com.eventickets.app.core.designsystem.theme.ScrimEnd
import com.eventickets.app.core.designsystem.theme.ScrimStart
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.accessibleButton
import com.eventickets.app.core.ui.accessibleStatus
import kotlinx.coroutines.delay

/** Item exibido no carrossel: dados já formatados, sem dependência do domínio. */
data class BannerItem(
    val id: String,
    val title: String,
    val imageUrl: String,
    val priceText: String,
)

/**
 * Carrossel de banners para eventos em destaque. Stateless: recebe a lista de itens e um
 * callback de clique — não decide para onde navegar, apenas notifica qual banner foi tocado.
 * Cada slide é um [FeaturedBanner]; os indicadores usam uma pílula para a página atual.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BannerCarousel(
    banners: List<BannerItem>,
    onBannerClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (banners.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { banners.size })

    if (banners.size > 1) {
        LaunchedEffect(banners.size) {
            while (true) {
                delay(4000)
                val nextPage = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Column(modifier = modifier) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            val banner = banners[page]
            FeaturedBanner(banner = banner, onClick = { onBannerClick(banner.id) })
        }

        if (banners.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MaterialTheme.spacing.space12)
                    .accessibleStatus(
                        stringResource(R.string.content_desc_banner_page, pagerState.currentPage + 1, banners.size),
                    ),
                horizontalArrangement = Arrangement.Center,
            ) {
                repeat(banners.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (selected) 20.dp else 6.dp)
                            .clip(PillShape)
                            .background(
                                if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                            ),
                    )
                }
            }
        }
    }
}

/**
 * Banner em destaque, usado sozinho (Home futura seção "destaque único") ou como slide do
 * [BannerCarousel]: imagem cheia + gradiente escuro na base para garantir contraste do texto,
 * nome do evento e preço sobrepostos.
 */
@Composable
fun FeaturedBanner(
    banner: BannerItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .accessibleButton(
                label = stringResource(R.string.content_desc_open_featured_event, banner.title),
            ),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = banner.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(colors = listOf(ScrimStart, ScrimEnd))),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(MaterialTheme.spacing.space16),
            ) {
                Text(
                    text = banner.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = banner.priceText,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.space4),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Preview(showBackground = true)
@Composable
private fun BannerCarouselPreview() {
    EventTicketsTheme {
        BannerCarousel(
            banners = listOf(
                BannerItem("1", "Festival de Verão", "", "a partir de R$ 120,00"),
                BannerItem("2", "Show da Banda X", "", "a partir de R$ 90,00"),
            ),
            onBannerClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FeaturedBannerPreview() {
    EventTicketsTheme {
        FeaturedBanner(
            banner = BannerItem("1", "Festival de Verão", "", "a partir de R$ 120,00"),
            onClick = {},
            modifier = Modifier.padding(MaterialTheme.spacing.space16),
        )
    }
}
