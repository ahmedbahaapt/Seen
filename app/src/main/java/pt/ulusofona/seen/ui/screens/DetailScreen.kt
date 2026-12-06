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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pt.ulusofona.seen.model.MediaDetail
import pt.ulusofona.seen.model.MediaType
import pt.ulusofona.seen.ui.DetailUiState
import pt.ulusofona.seen.ui.components.PosterArt
import pt.ulusofona.seen.ui.theme.SeenAccent
import pt.ulusofona.seen.ui.theme.SeenBackground
import pt.ulusofona.seen.ui.theme.SeenBorderSubtle
import pt.ulusofona.seen.ui.theme.SeenPrimary
import pt.ulusofona.seen.ui.theme.SeenSurface
import pt.ulusofona.seen.ui.theme.SeenSurfaceVariant
import pt.ulusofona.seen.ui.theme.SeenTextPrimary
import pt.ulusofona.seen.ui.theme.SeenTextSecondary

/**
 * Ecrã dedicado aos detalhes de um filme ou série obtidos através da OMDb API pelo IMDb ID.
 */
@Composable
fun DetailScreen(
    imdbId: String,
    detailState: DetailUiState,
    onLoadDetails: (String) -> Unit,
    onBackClick: () -> Unit
) {
    LaunchedEffect(imdbId) {
        onLoadDetails(imdbId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SeenBackground)
    ) {
        // Barra superior com botão para regressar ao ecrã anterior
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = SeenSurface,
                border = BorderStroke(1.dp, SeenBorderSubtle),
                modifier = Modifier.size(40.dp)
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = SeenTextPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Detalhes",
                style = MaterialTheme.typography.titleLarge,
                color = SeenTextPrimary
            )
        }

        when {
            detailState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = SeenAccent)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "A carregar detalhes...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SeenTextSecondary
                        )
                    }
                }
            }

            detailState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = detailState.errorMessage,
                            style = MaterialTheme.typography.bodyLarge,
                            color = SeenTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { onLoadDetails(imdbId) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SeenPrimary,
                                contentColor = SeenTextPrimary
                            )
                        ) {
                            Text("Tentar novamente")
                        }
                    }
                }
            }

            detailState.detail != null -> {
                DetailContent(detail = detailState.detail)
            }
        }
    }
}

@Composable
private fun DetailContent(detail: MediaDetail) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cabeçalho com poster e informação principal
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            PosterArt(
                title = detail.title,
                typeLabel = detail.type.label,
                posterUrl = detail.posterUrl,
                fallbackColorHex = detail.fallbackColorHex,
                ratingLabel = detail.imdbRating,
                modifier = Modifier
                    .width(136.dp)
                    .height(202.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = SeenPrimary.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = detail.type.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = SeenTextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = detail.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = SeenTextPrimary
                )

                Text(
                    text = "${detail.year} • ${detail.runtime}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SeenTextSecondary
                )

                if (detail.type == MediaType.SERIES && !detail.totalSeasons.isNullOrBlank()) {
                    val seasonsLabel = if (detail.totalSeasons == "1") {
                        "1 temporada"
                    } else {
                        "${detail.totalSeasons} temporadas"
                    }
                    Text(
                        text = seasonsLabel,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = SeenAccent
                    )
                }

                Surface(
                    color = SeenSurfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SeenBorderSubtle)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Classificação IMDb",
                            tint = SeenAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "IMDb ${detail.imdbRating}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = SeenTextPrimary
                        )
                    }
                }
            }
        }

        // Cartão de metadados (Género, Duração e Temporadas quando aplicável)
        DetailSectionCard(title = "Informação") {
            DetailMetaRow(label = "Ano", value = detail.year)
            DetailMetaRow(label = "Género", value = detail.genre)
            DetailMetaRow(label = "Duração", value = detail.runtime)
            if (detail.type == MediaType.SERIES && !detail.totalSeasons.isNullOrBlank()) {
                DetailMetaRow(label = "Temporadas", value = detail.totalSeasons)
            }
        }

        // Sinopse
        DetailSectionCard(title = "Sinopse") {
            Text(
                text = detail.plot,
                style = MaterialTheme.typography.bodyMedium,
                color = SeenTextPrimary.copy(alpha = 0.92f)
            )
        }

        // Elenco
        DetailSectionCard(title = "Elenco") {
            Text(
                text = detail.actors,
                style = MaterialTheme.typography.bodyMedium,
                color = SeenTextSecondary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = SeenSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SeenBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = SeenAccent
            )
            content()
        }
    }
}

@Composable
private fun DetailMetaRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = SeenTextSecondary,
            modifier = Modifier.width(100.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = SeenTextPrimary,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}
