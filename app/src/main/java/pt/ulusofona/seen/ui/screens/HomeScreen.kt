/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 *  - José Pedro Moreira - a22406337
 *  - Ahmed Al-Majmaie - a22407520
 * Universidade Lusófona - Engenharia Informática
 */
package pt.ulusofona.seen.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.ulusofona.seen.data.DemoData
import pt.ulusofona.seen.model.DemoUser
import pt.ulusofona.seen.model.MediaType
import pt.ulusofona.seen.model.WatchStatus
import pt.ulusofona.seen.model.WatchlistItem
import pt.ulusofona.seen.model.toMediaType
import pt.ulusofona.seen.model.toWatchStatus
import pt.ulusofona.seen.ui.components.PosterArt
import pt.ulusofona.seen.ui.components.SeenTopBar
import pt.ulusofona.seen.ui.theme.SeenAccent
import pt.ulusofona.seen.ui.theme.SeenBackground
import pt.ulusofona.seen.ui.theme.SeenBorderSubtle
import pt.ulusofona.seen.ui.theme.SeenSurface
import pt.ulusofona.seen.ui.theme.SeenTextPrimary
import pt.ulusofona.seen.ui.theme.SeenTextSecondary

@Composable
fun HomeScreen(
    user: DemoUser = DemoData.defaultUser,
    watchlist: List<WatchlistItem> = emptyList(),
    onItemClick: (String) -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToList: () -> Unit = {}
) {
    val moviesWatched = remember(watchlist) {
        watchlist.count {
            it.toWatchStatus() == WatchStatus.WATCHED && it.toMediaType() == MediaType.MOVIE
        }
    }

    val seriesWatched = remember(watchlist) {
        watchlist.count {
            it.toWatchStatus() == WatchStatus.WATCHED && it.toMediaType() == MediaType.SERIES
        }
    }

    val totalTimeLabel = remember(watchlist) {
        val totalMinutes = watchlist
            .filter { it.toWatchStatus() == WatchStatus.WATCHED }
            .sumOf { extractMinutes(it.runtime) }
        when {
            totalMinutes <= 0 -> "0h"
            totalMinutes < 60 -> "${totalMinutes}m"
            else -> "${totalMinutes / 60}h"
        }
    }

    val continuingItems = remember(watchlist) {
        watchlist.filter { it.toWatchStatus() == WatchStatus.WATCHING }
    }

    val recentItems = remember(watchlist) {
        watchlist.take(10)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SeenBackground),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            SeenTopBar(onProfileClick = onNavigateToProfile)
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "Olá, ${user.name}!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SeenTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Aqui está o resumo da tua atividade.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SeenTextSecondary
                )
                Spacer(modifier = Modifier.height(18.dp))
            }
        }

        item {
            Surface(
                color = SeenSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SeenBorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatColumn(
                        value = moviesWatched.toString(),
                        label = "Filmes vistos",
                        modifier = Modifier.weight(1f)
                    )
                    StatDivider()
                    StatColumn(
                        value = seriesWatched.toString(),
                        label = "Séries vistas",
                        modifier = Modifier.weight(1f)
                    )
                    StatDivider()
                    StatColumn(
                        value = totalTimeLabel,
                        label = "Tempo total",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(26.dp))
        }

        item {
            SectionHeader(
                title = "Continua a ver",
                onSeeAllClick = onNavigateToList
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (continuingItems.isEmpty()) {
                EmptySectionCard(
                    message = "Ainda não tens filmes ou séries marcados como \"A ver\"."
                )
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(continuingItems, key = { it.imdbId }) { item ->
                        HomePosterCard(
                            item = item,
                            onClick = { onItemClick(item.imdbId) }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(26.dp))
        }

        item {
            SectionHeader(
                title = "Adicionados recentemente",
                onSeeAllClick = onNavigateToList
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (recentItems.isEmpty()) {
                EmptySectionCard(
                    message = "Pesquisa um filme ou série e adiciona-o à tua lista."
                )
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentItems, key = { it.imdbId }) { item ->
                        HomePosterCard(
                            item = item,
                            onClick = { onItemClick(item.imdbId) }
                        )
                    }
                }
            }
        }
    }
}

private fun extractMinutes(runtime: String): Int {
    return Regex("\\d+").find(runtime)?.value?.toIntOrNull() ?: 0
}

@Composable
private fun HomePosterCard(
    item: WatchlistItem,
    onClick: () -> Unit
) {
    val mediaType = item.toMediaType()

    Column(
        modifier = Modifier
            .width(116.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        PosterArt(
            title = item.title,
            typeLabel = mediaType.label,
            posterUrl = item.posterUrl,
            fallbackColorHex = item.fallbackColorHex,
            ratingLabel = item.imdbRating,
            modifier = Modifier
                .width(116.dp)
                .height(168.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = SeenTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = item.year,
            style = MaterialTheme.typography.labelMedium,
            color = SeenTextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun EmptySectionCard(message: String) {
    Surface(
        color = SeenSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SeenBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = SeenTextSecondary,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun StatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = SeenTextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = SeenTextSecondary
        )
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(36.dp)
            .background(SeenBorderSubtle)
    )
}

@Composable
private fun SectionHeader(
    title: String,
    onSeeAllClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = SeenTextPrimary
        )
        Text(
            text = "Ver tudo >",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = SeenAccent,
            modifier = Modifier
                .clickable(onClick = onSeeAllClick)
                .padding(vertical = 4.dp)
        )
    }
}