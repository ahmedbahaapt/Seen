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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.ulusofona.seen.data.DemoData
import pt.ulusofona.seen.model.DemoUser
import pt.ulusofona.seen.model.MediaItem
import pt.ulusofona.seen.ui.components.MediaPosterCard
import pt.ulusofona.seen.ui.components.MediaPreviewDialog
import pt.ulusofona.seen.ui.components.SeenTopBar
import pt.ulusofona.seen.ui.theme.SeenAccent
import pt.ulusofona.seen.ui.theme.SeenBackground
import pt.ulusofona.seen.ui.theme.SeenBorderSubtle
import pt.ulusofona.seen.ui.theme.SeenSurface
import pt.ulusofona.seen.ui.theme.SeenTextPrimary
import pt.ulusofona.seen.ui.theme.SeenTextSecondary

/**
 * Ecrã Início com saudação, indicadores de resumo e secções horizontais.
 * Segue o layout do mockup da Fase 1 com dados locais de demonstração.
 */
@Composable
fun HomeScreen(
    user: DemoUser = DemoData.defaultUser,
    onNavigateToProfile: () -> Unit = {},
    onNavigateToList: () -> Unit = {}
) {
    // DADOS DE DEMONSTRAÇÃO: Estatísticas e listas obtidas localmente
    val stats = DemoData.homeStats
    val continuingItems = remember { DemoData.getContinuingItems() }
    val recentItems = remember { DemoData.getRecentItems() }
    var selectedItem by remember { mutableStateOf<MediaItem?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SeenBackground),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            SeenTopBar(onProfileClick = onNavigateToProfile)
        }

        // Saudação ao utilizador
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

        // Cartão com os três indicadores principais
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
                        value = stats.moviesWatched.toString(),
                        label = "Filmes vistos",
                        modifier = Modifier.weight(1f)
                    )
                    StatDivider()
                    StatColumn(
                        value = stats.seriesWatched.toString(),
                        label = "Séries vistas",
                        modifier = Modifier.weight(1f)
                    )
                    StatDivider()
                    StatColumn(
                        value = stats.totalHoursLabel,
                        label = "Tempo total",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(26.dp))
        }

        // Secção "Continua a ver"
        item {
            SectionHeader(
                title = "Continua a ver",
                onSeeAllClick = onNavigateToList
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(continuingItems, key = { it.imdbId }) { item ->
                    MediaPosterCard(
                        item = item,
                        onClick = { selectedItem = item }
                    )
                }
            }
            Spacer(modifier = Modifier.height(26.dp))
        }

        // Secção "Adicionados recentemente"
        item {
            SectionHeader(
                title = "Adicionados recentemente",
                onSeeAllClick = onNavigateToList
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(recentItems, key = { it.imdbId }) { item ->
                    MediaPosterCard(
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
