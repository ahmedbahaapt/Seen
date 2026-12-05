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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pt.ulusofona.seen.data.DemoData
import pt.ulusofona.seen.model.DemoUser
import pt.ulusofona.seen.ui.theme.SeenAccent
import pt.ulusofona.seen.ui.theme.SeenBackground
import pt.ulusofona.seen.ui.theme.SeenBorderSubtle
import pt.ulusofona.seen.ui.theme.SeenError
import pt.ulusofona.seen.ui.theme.SeenSurface
import pt.ulusofona.seen.ui.theme.SeenTextPrimary
import pt.ulusofona.seen.ui.theme.SeenTextSecondary

/**
 * Ecrã de Perfil baseado no mockup da Fase 1.
 * Mostra dados do utilizador de demonstração, opções da conta e ação de Terminar Sessão.
 */
@Composable
fun ProfileScreen(
    user: DemoUser = DemoData.defaultUser,
    onLogout: () -> Unit = {}
) {
    var pendingOptionTitle by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SeenBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Avatar circular de demonstração
        Surface(
            shape = CircleShape,
            color = SeenSurface,
            border = BorderStroke(2.dp, SeenAccent),
            modifier = Modifier.size(92.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Avatar do utilizador",
                    tint = SeenTextPrimary,
                    modifier = Modifier.size(46.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Nome e email de demonstração
        Text(
            text = user.name,
            style = MaterialTheme.typography.titleLarge,
            color = SeenTextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = user.email,
            style = MaterialTheme.typography.bodyMedium,
            color = SeenTextSecondary
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Lista de opções prevista no mockup
        Surface(
            color = SeenSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, SeenBorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ProfileOptionRow(
                    icon = Icons.Default.Settings,
                    title = "Preferências",
                    onClick = { pendingOptionTitle = "Preferências" }
                )
                OptionDivider()
                ProfileOptionRow(
                    icon = Icons.Default.Notifications,
                    title = "Notificações",
                    onClick = { pendingOptionTitle = "Notificações" }
                )
                OptionDivider()
                ProfileOptionRow(
                    icon = Icons.Default.Edit,
                    title = "Editar Perfil",
                    onClick = { pendingOptionTitle = "Editar Perfil" }
                )
                OptionDivider()
                ProfileOptionRow(
                    icon = Icons.Default.Info,
                    title = "Ajuda",
                    onClick = { pendingOptionTitle = "Ajuda" }
                )
                OptionDivider()
                ProfileOptionRow(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    title = "Terminar Sessão",
                    isDestructive = true,
                    onClick = onLogout
                )
            }
        }
    }

    // Aviso informativo simples para funcionalidades secundárias ainda não implementadas
    pendingOptionTitle?.let { title ->
        AlertDialog(
            onDismissRequest = { pendingOptionTitle = null },
            containerColor = SeenSurface,
            title = {
                Text(text = title, color = SeenTextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Esta opção secundária será implementada numa etapa posterior.",
                    color = SeenTextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { pendingOptionTitle = null }) {
                    Text("Fechar", color = SeenAccent, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun ProfileOptionRow(
    icon: ImageVector,
    title: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val contentColor = if (isDestructive) SeenError else SeenTextPrimary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDestructive) SeenError else SeenAccent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = contentColor
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = SeenTextSecondary
        )
    }
}

@Composable
private fun OptionDivider() {
    HorizontalDivider(
        color = SeenBorderSubtle,
        thickness = 1.dp,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}
