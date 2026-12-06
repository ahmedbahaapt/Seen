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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pt.ulusofona.seen.model.MediaSearchItem
import pt.ulusofona.seen.model.SearchFilter
import pt.ulusofona.seen.ui.SearchUiState
import pt.ulusofona.seen.ui.components.PosterArt
import pt.ulusofona.seen.ui.components.SeenFilterPill
import pt.ulusofona.seen.ui.components.SeenTopBar
import pt.ulusofona.seen.ui.theme.SeenAccent
import pt.ulusofona.seen.ui.theme.SeenBackground
import pt.ulusofona.seen.ui.theme.SeenBorderSubtle
import pt.ulusofona.seen.ui.theme.SeenPrimary
import pt.ulusofona.seen.ui.theme.SeenSurface
import pt.ulusofona.seen.ui.theme.SeenSurfaceVariant
import pt.ulusofona.seen.ui.theme.SeenTextPrimary
import pt.ulusofona.seen.ui.theme.SeenTextSecondary

/**
 * Ecrã de Pesquisa ligado à OMDb API através do [SearchUiState].
 * Apresenta barra de pesquisa, filtros (Todos, Filmes, Séries) e estados de carregamento, erro ou vazio.
 */
@Composable
fun SearchScreen(
    searchState: SearchUiState = SearchUiState(),
    onQueryChange: (String) -> Unit = {},
    onFilterChange: (SearchFilter) -> Unit = {},
    onSearchSubmit: () -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current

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
                value = searchState.query,
                onValueChange = onQueryChange,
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
                    if (searchState.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Limpar pesquisa",
                                tint = SeenTextSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        focusManager.clearFocus()
                        onSearchSubmit()
                    }
                ),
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
                        selected = searchState.selectedFilter == filter,
                        onClick = { onFilterChange(filter) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        when {
            searchState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = SeenAccent)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "A pesquisar na OMDb...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SeenTextSecondary
                        )
                    }
                }
            }

            searchState.errorMessage != null -> {
                SearchStateMessage(
                    title = "Não foi possível pesquisar",
                    description = searchState.errorMessage,
                    actionLabel = "Tentar novamente",
                    onAction = onSearchSubmit
                )
            }

            !searchState.hasSearched -> {
                SearchStateMessage(
                    title = "Descobre filmes e séries",
                    description = "Escreve pelo menos 2 caracteres para pesquisar títulos reais na OMDb API."
                )
            }

            searchState.results.isEmpty() -> {
                SearchStateMessage(
                    title = "Nenhum resultado encontrado",
                    description = "Tenta outro título ou altera o filtro selecionado."
                )
            }

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(searchState.results, key = { it.imdbId }) { item ->
                        SearchResultCard(
                            item = item,
                            onClick = { onItemClick(item.imdbId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchStateMessage(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = SeenTextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = SeenTextSecondary,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SeenPrimary,
                    contentColor = SeenTextPrimary
                )
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    item: MediaSearchItem,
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
            PosterArt(
                title = item.title,
                typeLabel = item.type.label,
                posterUrl = item.posterUrl,
                fallbackColorHex = item.fallbackColorHex,
                compact = true,
                modifier = Modifier
                    .width(70.dp)
                    .height(98.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = SeenTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = item.year,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SeenTextSecondary
                )

                Surface(
                    color = SeenSurfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = item.type.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = SeenAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}
