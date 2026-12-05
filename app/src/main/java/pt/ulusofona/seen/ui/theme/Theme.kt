/*
 * Projeto: Seen
 * Unidade Curricular: Programação para Dispositivos Móveis
 * Autores:
 * - José Pedro Moreira - a22406337
 * - Ahmed Al-Majmaie - a22407520
 * Universidade Lusófona - Engenharia Informática
 */
package pt.ulusofona.seen.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Esquema de cores escuro fixo da aplicação Seen (sem cores dinâmicas)
private val SeenDarkColorScheme = darkColorScheme(
    primary = SeenPrimary,
    onPrimary = SeenTextPrimary,
    primaryContainer = SeenSurfaceVariant,
    onPrimaryContainer = SeenTextPrimary,
    secondary = SeenAccent,
    onSecondary = SeenBackground,
    secondaryContainer = SeenSurface,
    onSecondaryContainer = SeenTextPrimary,
    tertiary = SeenAccent,
    onTertiary = SeenBackground,
    background = SeenBackground,
    onBackground = SeenTextPrimary,
    surface = SeenSurface,
    onSurface = SeenTextPrimary,
    surfaceVariant = SeenSurfaceVariant,
    onSurfaceVariant = SeenTextSecondary,
    outline = SeenBorderSubtle,
    error = SeenError,
    onError = SeenTextPrimary
)

/**
 * Tema principal da aplicação Seen.
 * Força o tema escuro definido na identidade visual e desativa as cores dinâmicas do Android.
 */
@Composable
fun SeenTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SeenDarkColorScheme,
        typography = Typography,
        content = content
    )
}