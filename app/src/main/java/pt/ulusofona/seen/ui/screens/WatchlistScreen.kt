/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 * - José Pedro Moreira - a22406337
 * - Ahmed Al-Majmaie - a22407520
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pt.ulusofona.seen.data.DemoData
import pt.ulusofona.seen.model.MediaItem
import pt.ulusofona.seen.model.WatchStatus
import pt.ulusofona.seen.ui.components.MediaPreviewDialog
import pt.ulusofona.seen.ui.components.PosterPlaceholder
import pt.ulusofona.seen.ui.components.SeenFilterPill
import pt.ulusofona.seen.ui.components.SeenTopBar
import pt.ulusofona.seen.ui.theme.SeenAccent
import pt.ulusofona.seen.ui.theme.SeenBackground
import pt.ulusofona.seen.ui.theme.SeenBorderSubtle
import pt.ulusofona.seen.ui.theme.SeenSurface
import pt.ulusofona.seen.ui.theme.SeenSurfaceVariant
import pt.ulusofona.seen.ui.theme.SeenTextPrimary
import pt.ulusofona.seen.ui.theme.SeenTextSecondary

/**
 * Ecrã "A minha lista" baseado no mockup da Fase 1.
 * Apresenta filtros por estado (Quero ver, A ver, Visto) e cartões com dados de demonstração.
 */
@Composable
fun WatchlistScreen(
    onNavigateToProfile: () -> Unit = {}
) {
    var selectedStatus by remember { mutableStateOf(WatchStatus.WATCHING) }
    var selectedItem by remember { mutableStateOf<MediaItem?>(null) }

    // DADOS DE DEMONSTRAÇÃO: Lista filtrada por estado sem persistência
    val itemsForStatus = remember(selectedStatus) {
        DemoData.getWatchlistByStatus(selectedStatus)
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
            Text(
                text = "A minha lista",
                style = MaterialTheme.typography.headlineSmall,
                color = SeenTextPrimary
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Filtros de estado: Quero ver, A ver, Visto
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WatchStatus.entries.forEach { status ->
                    SeenFilterPill(
                        label = status.label,
                        selected = selectedStatus == status,
                        onClick = { selectedStatus = status },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(itemsForStatus, key = { it.imdbId }) { item ->
                WatchlistItemCard(
                    item = item,
                    onClick = { selectedItem = item }
                )
            }
        }
    }

    selectedItem?.let { item ->
        MediaPreviewDialog(
            item = item,
            onDismiss = { selectedItem = null }
        )
    }
}

@Composable
private fun WatchlistItemCard(
    item: MediaItem,
    onClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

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
            PosterPlaceholder(
                item = item,
                compact = true,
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
                            text = "${item.type.label} • ${item.year}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SeenTextSecondary
                        )
                    }

                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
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
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Gestão de lista (Fase seguinte)",
                                        color = SeenTextSecondary
                                    )
                                },
                                onClick = { menuExpanded = false }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Barra de progresso visual alinhada com o mockup da Fase 1
                val progressValue = item.progressFraction
                if (progressValue != null) {
                    LinearProgressIndicator(
                        progress = { progressValue },
                        color = SeenAccent,
                        trackColor = SeenSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                Text(
                    text = item.progressLabel ?: item.durationLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = SeenTextSecondary
                )
            }
        }
    }
}
