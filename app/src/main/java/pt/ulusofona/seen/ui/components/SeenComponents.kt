/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 * - José Pedro Moreira - a22406337
 * - Ahmed Al-Majmaie - a22407520
 * Universidade Lusófona - Engenharia Informática
 */
package pt.ulusofona.seen.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.ulusofona.seen.model.MediaItem
import pt.ulusofona.seen.ui.theme.SeenAccent
import pt.ulusofona.seen.ui.theme.SeenBackground
import pt.ulusofona.seen.ui.theme.SeenBorderSubtle
import pt.ulusofona.seen.ui.theme.SeenPrimary
import pt.ulusofona.seen.ui.theme.SeenSurface
import pt.ulusofona.seen.ui.theme.SeenSurfaceVariant
import pt.ulusofona.seen.ui.theme.SeenTextPrimary
import pt.ulusofona.seen.ui.theme.SeenTextSecondary

/**
 * Cabeçalho superior padrão da aplicação com o logótipo "Seen" e atalho para o Perfil.
 */
@Composable
fun SeenTopBar(
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Seen",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            ),
            color = SeenTextPrimary
        )

        Surface(
            shape = CircleShape,
            color = SeenSurface,
            border = BorderStroke(1.dp, SeenBorderSubtle),
            modifier = Modifier.size(40.dp)
        ) {
            IconButton(onClick = onProfileClick) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Abrir perfil",
                    tint = SeenTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Poster visual de demonstração (substituirá o carregamento remoto via OMDb API na etapa seguinte).
 */
@Composable
fun PosterPlaceholder(
    item: MediaItem,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val baseColor = Color(item.posterColorHex)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(baseColor, SeenSurface, SeenBackground)
                )
            )
            .padding(if (compact) 8.dp else 10.dp)
    ) {
        // Etiqueta discreta do tipo de conteúdo no topo do cartaz
        Surface(
            color = SeenBackground.copy(alpha = 0.72f),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Text(
                text = item.type.label,
                color = SeenAccent,
                fontSize = if (compact) 9.sp else 10.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        // Classificação no canto superior direito quando o cartão não é compacto
        if (!compact) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(6.dp))
                    .background(SeenBackground.copy(alpha = 0.72f))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = SeenAccent,
                    modifier = Modifier.size(10.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = item.imdbRating,
                    color = SeenTextPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Título estilizado no fundo do cartaz de demonstração
        Text(
            text = item.title,
            color = SeenTextPrimary.copy(alpha = 0.92f),
            fontSize = if (compact) 11.sp else 13.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = if (compact) 13.sp else 16.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.BottomStart)
        )
    }
}

/**
 * Cartão vertical de poster usado nas listas horizontais do ecrã Início.
 */
@Composable
fun MediaPosterCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(114.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        PosterPlaceholder(
            item = item,
            modifier = Modifier
                .fillMaxWidth()
                .height(158.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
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

/**
 * Chip/botão de filtro reutilizado nos ecrãs de Pesquisa e A Minha Lista.
 */
@Composable
fun SeenFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) SeenPrimary else SeenSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) SeenAccent else SeenBorderSubtle
        ),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
        ) {
            Text(
                text = label,
                color = if (selected) SeenTextPrimary else SeenTextSecondary,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * Diálogo simples de pré-visualização ao tocar num cartão de filme ou série (dados de demonstração).
 */
@Composable
fun MediaPreviewDialog(
    item: MediaItem,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SeenSurface,
        titleContentColor = SeenTextPrimary,
        textContentColor = SeenTextSecondary,
        title = {
            Column {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = SeenTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${item.type.label} • ${item.year} • ${item.durationLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SeenAccent
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = SeenSurfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = SeenAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${item.imdbRating} (Demo)",
                                color = SeenTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Text(
                        text = item.genre,
                        style = MaterialTheme.typography.labelMedium,
                        color = SeenTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = item.synopsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SeenTextPrimary.copy(alpha = 0.9f)
                )

                Text(
                    text = "Nota: dados locais de demonstração. A integração com a OMDb API será adicionada na etapa seguinte.",
                    style = MaterialTheme.typography.labelMedium,
                    color = SeenTextSecondary.copy(alpha = 0.8f)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar", color = SeenAccent, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
