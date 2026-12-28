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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import pt.ulusofona.seen.ui.ProfileUiState
import pt.ulusofona.seen.ui.components.SeenLogo
import pt.ulusofona.seen.ui.theme.SeenAccent
import pt.ulusofona.seen.ui.theme.SeenBackground
import pt.ulusofona.seen.ui.theme.SeenBorderSubtle
import pt.ulusofona.seen.ui.theme.SeenError
import pt.ulusofona.seen.ui.theme.SeenPrimary
import pt.ulusofona.seen.ui.theme.SeenSurface
import pt.ulusofona.seen.ui.theme.SeenTextPrimary
import pt.ulusofona.seen.ui.theme.SeenTextSecondary

private enum class ProfileDialogType {
    EDIT_PROFILE,
    HELP,
    ABOUT
}

/**
 * Ecrã de Perfil do utilizador.
 * Apresenta os dados da conta, permite editar o nome, consultar Ajuda,
 * ver informações Sobre a Seen e terminar sessão.
 */
@Composable
fun ProfileScreen(
    user: DemoUser = DemoData.defaultUser,
    isAuthenticated: Boolean = false,
    profileState: ProfileUiState = ProfileUiState(),
    onUpdateName: (String, () -> Unit) -> Unit = { _, _ -> },
    onClearProfileMessages: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    var activeDialog by remember { mutableStateOf<ProfileDialogType?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(profileState.successMessage) {
        val message = profileState.successMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            onClearProfileMessages()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SeenBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Avatar circular do utilizador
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

            // Nome e email do utilizador autenticado (ou de demonstração)
            Text(
                text = user.name,
                style = MaterialTheme.typography.titleLarge,
                color = SeenTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isAuthenticated && user.email.isNotBlank()) {
                    user.email
                } else {
                    "Modo de demonstração"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = SeenTextSecondary
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Menu principal do perfil
            Surface(
                color = SeenSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SeenBorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ProfileOptionRow(
                        icon = Icons.Default.Edit,
                        title = "Editar perfil",
                        onClick = {
                            onClearProfileMessages()
                            activeDialog = ProfileDialogType.EDIT_PROFILE
                        }
                    )
                    OptionDivider()
                    ProfileOptionRow(
                        icon = Icons.Default.Info,
                        title = "Ajuda",
                        onClick = { activeDialog = ProfileDialogType.HELP }
                    )
                    OptionDivider()
                    ProfileOptionRow(
                        icon = Icons.Default.Star,
                        title = "Sobre a Seen",
                        onClick = { activeDialog = ProfileDialogType.ABOUT }
                    )
                    OptionDivider()
                    ProfileOptionRow(
                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                        title = "Terminar sessão",
                        isDestructive = true,
                        onClick = onLogout
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = SeenSurface,
                contentColor = SeenTextPrimary,
                actionColor = SeenAccent
            )
        }
    }

    when (activeDialog) {
        ProfileDialogType.EDIT_PROFILE -> {
            EditProfileDialog(
                currentName = user.name,
                currentEmail = user.email,
                isAuthenticated = isAuthenticated,
                profileState = profileState,
                onDismiss = {
                    if (!profileState.isSaving) {
                        onClearProfileMessages()
                        activeDialog = null
                    }
                },
                onSave = { newName ->
                    onUpdateName(newName) {
                        activeDialog = null
                    }
                }
            )
        }

        ProfileDialogType.HELP -> {
            HelpDialog(onDismiss = { activeDialog = null })
        }

        ProfileDialogType.ABOUT -> {
            AboutSeenDialog(onDismiss = { activeDialog = null })
        }

        null -> Unit
    }
}

/**
 * Diálogo para editar o nome do utilizador, mantendo o email visível apenas para leitura.
 */
@Composable
private fun EditProfileDialog(
    currentName: String,
    currentEmail: String,
    isAuthenticated: Boolean,
    profileState: ProfileUiState,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var nameInput by remember(currentName) { mutableStateOf(currentName) }
    var localError by remember { mutableStateOf<String?>(null) }

    val displayedError = localError ?: profileState.errorMessage

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SeenAccent,
        unfocusedBorderColor = SeenBorderSubtle,
        disabledBorderColor = SeenBorderSubtle.copy(alpha = 0.6f),
        focusedTextColor = SeenTextPrimary,
        unfocusedTextColor = SeenTextPrimary,
        disabledTextColor = SeenTextSecondary,
        focusedLabelColor = SeenAccent,
        unfocusedLabelColor = SeenTextSecondary,
        disabledLabelColor = SeenTextSecondary,
        cursorColor = SeenAccent
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SeenSurface,
        title = {
            Text(
                text = "Editar perfil",
                color = SeenTextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        localError = null
                    },
                    label = { Text("Nome") },
                    singleLine = true,
                    enabled = !profileState.isSaving,
                    isError = displayedError != null,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = if (isAuthenticated && currentEmail.isNotBlank()) {
                        currentEmail
                    } else {
                        "Sem conta autenticada"
                    },
                    onValueChange = {},
                    label = { Text("Email") },
                    singleLine = true,
                    enabled = false,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "O endereço de email não pode ser alterado nesta etapa.",
                    style = MaterialTheme.typography.labelMedium,
                    color = SeenTextSecondary
                )

                if (displayedError != null) {
                    Text(
                        text = displayedError,
                        color = SeenError,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = nameInput.trim()
                    if (trimmed.isEmpty()) {
                        localError = "O nome não pode estar vazio."
                    } else {
                        localError = null
                        onSave(trimmed)
                    }
                },
                enabled = !profileState.isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SeenPrimary,
                    contentColor = SeenTextPrimary
                )
            ) {
                if (profileState.isSaving) {
                    CircularProgressIndicator(
                        color = SeenTextPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text("Guardar")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !profileState.isSaving
            ) {
                Text("Cancelar", color = SeenTextSecondary)
            }
        }
    )
}

/**
 * Diálogo informativo com o guia rápido das funcionalidades da aplicação.
 */
@Composable
private fun HelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SeenSurface,
        title = {
            Text(
                text = "Ajuda",
                color = SeenTextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HelpTopicItem(
                    title = "Pesquisa de filmes e séries",
                    description = "No separador Pesquisa, escreve o título pretendido e filtra por Todos, Filmes ou Séries."
                )
                HelpTopicItem(
                    title = "Consulta dos detalhes",
                    description = "Toca em qualquer filme ou série para ver o poster, sinopse, género, duração, elenco, classificação IMDb e temporadas."
                )
                HelpTopicItem(
                    title = "Adição à watchlist",
                    description = "No ecrã de detalhes, adiciona o título à tua lista pessoal através das ações da watchlist."
                )
                HelpTopicItem(
                    title = "Estados de visualização",
                    description = "No separador Lista ou nos detalhes, alterna o estado entre Quero ver, A ver e Visto."
                )
                HelpTopicItem(
                    title = "Favoritos e avaliações",
                    description = "Marca os teus títulos favoritos e atribui uma avaliação pessoal de 1 a 5 estrelas."
                )
                HelpTopicItem(
                    title = "Consulta das estatísticas",
                    description = "No ecrã Início, acompanha o total de filmes vistos, séries vistas e tempo total de visualização."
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

@Composable
private fun HelpTopicItem(
    title: String,
    description: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = SeenAccent
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = SeenTextSecondary
        )
    }
}

/**
 * Diálogo informativo com os dados académicos e autoria da aplicação Seen.
 */
@Composable
private fun AboutSeenDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SeenSurface,
        title = {
            Text(
                text = "Sobre a Seen",
                color = SeenTextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SeenLogo(modifier = Modifier.size(44.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Seen",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SeenTextPrimary
                        )
                        Text(
                            text = "Aplicação móvel para gestão de uma watchlist de filmes e séries.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeenTextSecondary
                        )
                    }
                }

                HorizontalDivider(color = SeenBorderSubtle, thickness = 1.dp)

                AboutInfoRow(label = "Autores", value = "José Pedro Moreira e Ahmed Al-Majmaie")
                AboutInfoRow(label = "Unidade Curricular", value = "Programação para Dispositivos Móveis")
                AboutInfoRow(label = "Curso", value = "Engenharia Informática")
                AboutInfoRow(label = "Instituição", value = "Universidade Lusófona, Centro Universitário do Porto")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar", color = SeenAccent, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
private fun AboutInfoRow(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = SeenAccent
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = SeenTextPrimary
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
