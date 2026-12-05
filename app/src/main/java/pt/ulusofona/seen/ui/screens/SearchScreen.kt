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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pt.ulusofona.seen.data.DemoData
import pt.ulusofona.seen.model.MediaItem
import pt.ulusofona.seen.model.SearchFilter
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
 * Ecrã de Pesquisa com campo de texto, filtros (Todos, Filmes, Séries) e resultados.
 * Utiliza dados locais de demonstração com estrutura preparada para a futura OMDb API.
 */
@Composable
fun SearchScreen(
    onNavigateToProfile: () -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(SearchFilter.ALL) }
    var selectedItem by remember { mutableStateOf<MediaItem?>(null) }

    // DADOS DE DEMONSTRAÇÃO: Na etapa seguinte será substituído por pesquisa na OMDb API
    val results = remember(query, selectedFilter) {
        DemoData.searchMedia(query = query, filter = selectedFilter)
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
                text = "Pesquisa",
                style = MaterialTheme.typography.headlineSmall,
                color = SeenTextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Campo de pesquisa estilizado no tema escuro
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        text = "Pesquisar filmes ou séries...",
                        color = SeenTextSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Pesquisar",
                        tint = SeenAccent
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Limpar pesquisa",
                                tint = SeenTextSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SeenSurface,
                    unfocusedContainerColor = SeenSurface,
                    focusedBorderColor = SeenAccent,
                    unfocusedBorderColor = SeenBorderSubtle,
                    focusedTextColor = SeenTextPrimary,
                    unfocusedTextColor = SeenTextPrimary,
                    cursorColor = SeenAccent
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Filtros: Todos, Filmes e Séries
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SearchFilter.entries.forEach { filter ->
                    SeenFilterPill(
                        label = filter.label,
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        if (results.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Nenhum resultado encontrado",
                    style = MaterialTheme.typography.titleMedium,
                    color = SeenTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tenta outro termo de pesquisa ou altera o filtro selecionado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SeenTextSecondary
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(results, key = { it.imdbId }) { item ->
                    SearchResultCard(
                        item = item,
                        onClick = { selectedItem = item }
                    )
                }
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
private fun SearchResultCard(
    item: MediaItem,
    onClick: () -> Unit
) {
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
                    .width(70.dp)
                    .height(98.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = SeenTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${item.type.label} • ${item.year} • ${item.durationLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SeenTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = item.genre,
                    style = MaterialTheme.typography.labelMedium,
                    color = SeenTextSecondary.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Surface(
                    color = SeenSurfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = SeenAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = item.imdbRating,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = SeenTextPrimary
                        )
                    }
                }
            }
        }
    }
}
