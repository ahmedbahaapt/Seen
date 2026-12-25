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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pt.ulusofona.seen.model.WatchStatus
import pt.ulusofona.seen.model.WatchlistItem
import pt.ulusofona.seen.model.toMediaType
import pt.ulusofona.seen.model.toWatchStatus
import pt.ulusofona.seen.ui.components.PosterArt
import pt.ulusofona.seen.ui.components.SeenFilterPill
import pt.ulusofona.seen.ui.components.SeenTopBar
import pt.ulusofona.seen.ui.theme.SeenAccent
import pt.ulusofona.seen.ui.theme.SeenBackground
import pt.ulusofona.seen.ui.theme.SeenBorderSubtle
import pt.ulusofona.seen.ui.theme.SeenSurface
import pt.ulusofona.seen.ui.theme.SeenSurfaceVariant
import pt.ulusofona.seen.ui.theme.SeenTextPrimary
import pt.ulusofona.seen.ui.theme.SeenTextSecondary

@Composable
fun WatchlistScreen(
    watchlist: List<WatchlistItem>,
    onItemClick: (String) -> Unit = {},
    onUpdateWatchStatus: (String, WatchStatus) -> Unit = { _, _ -> },
    onToggleFavorite: (String, Boolean) -> Unit = { _, _ -> },
    onRemoveFromWatchlist: (String) -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    var selectedStatus by remember { mutableStateOf(WatchStatus.WANT_TO_WATCH) }
    var showFavoritesOnly by remember { mutableStateOf(false) }

    val displayedItems = remember(watchlist, selectedStatus, showFavoritesOnly) {
        if (showFavoritesOnly) {
            watchlist.filter { it.isFavorite }
        } else {
            watchlist.filter { it.toWatchStatus() == selectedStatus }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SeenBackground)
    ) {
        SeenTopBar(onProfileClick = onNavigateToProfile)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "A minha lista",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SeenTextPrimary
                )

                Surface(
                    color = if (showFavoritesOnly) Color(0xFFFF6B81).copy(alpha = 0.18f) else SeenSurface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        1.dp,
                        if (showFavoritesOnly) Color(0xFFFF6B81) else SeenBorderSubtle
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { showFavoritesOnly = !showFavoritesOnly }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (showFavoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Filtrar favoritos",
                            tint = if (showFavoritesOnly) Color(0xFFFF6B81) else SeenTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Favoritos",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (showFavoritesOnly) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (showFavoritesOnly) Color(0xFFFF6B81) else SeenTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WatchStatus.entries.forEach { status ->
                    SeenFilterPill(
                        label = status.label,
                        selected = !showFavoritesOnly && selectedStatus == status,
                        onClick = {
                            showFavoritesOnly = false
                            selectedStatus = status
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (displayedItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (showFavoritesOnly) {
                            "Ainda não tens favoritos"
                        } else {
                            "Sem títulos em \"${selectedStatus.label}\""
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = SeenTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (showFavoritesOnly) {
                            "Marca um filme ou série com o coração para o encontrares rapidamente aqui."
                        } else {
                            "Pesquisa um filme ou série e adiciona-o à tua lista para o veres aqui."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SeenTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(displayedItems, key = { it.imdbId }) { item ->
                    WatchlistItemCard(
                        item = item,
                        onClick = { onItemClick(item.imdbId) },
                        onUpdateWatchStatus = { newStatus ->
                            onUpdateWatchStatus(item.imdbId, newStatus)
                        },
                        onToggleFavorite = {
                            onToggleFavorite(item.imdbId, !item.isFavorite)
                        },
                        onRemove = { onRemoveFromWatchlist(item.imdbId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WatchlistItemCard(
    item: WatchlistItem,
    onClick: () -> Unit,
    onUpdateWatchStatus: (WatchStatus) -> Unit,
    onToggleFavorite: () -> Unit,
    onRemove: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val mediaType = item.toMediaType()
    val currentStatus = item.toWatchStatus()

    Surface(
        color = SeenSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SeenBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PosterArt(
                title = item.title,
                typeLabel = mediaType.label,
                posterUrl = item.posterUrl,
                fallbackColorHex = item.fallbackColorHex,
                ratingLabel = item.imdbRating,
                modifier = Modifier
                    .width(74.dp)
                    .height(106.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = SeenTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${mediaType.label} • ${item.year}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SeenTextSecondary
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorito",
                                tint = if (item.isFavorite) Color(0xFFFF6B81) else SeenTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Mais opções",
                                    tint = SeenTextSecondary
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                containerColor = SeenSurfaceVariant
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Ver detalhes", color = SeenTextPrimary) },
                                    onClick = {
                                        menuExpanded = false
                                        onClick()
                                    }
                                )
                                WatchStatus.entries
                                    .filter { it != currentStatus }
                                    .forEach { targetStatus ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    "Mover para ${targetStatus.label}",
                                                    color = SeenTextPrimary
                                                )
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                onUpdateWatchStatus(targetStatus)
                                            }
                                        )
                                    }
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "Remover da lista",
                                            color = Color(0xFFE57373)
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onRemove()
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (item.userRating > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = SeenAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "A tua nota: ${item.userRating}/5",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = SeenAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Text(
                    text = item.genre.ifBlank { item.runtime },
                    style = MaterialTheme.typography.labelMedium,
                    color = SeenTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}