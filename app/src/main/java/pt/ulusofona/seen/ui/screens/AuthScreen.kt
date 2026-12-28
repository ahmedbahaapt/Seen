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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.ulusofona.seen.data.DemoData
import pt.ulusofona.seen.ui.AuthUiState
import pt.ulusofona.seen.ui.components.SeenLogo
import pt.ulusofona.seen.ui.theme.SeenAccent
import pt.ulusofona.seen.ui.theme.SeenBackground
import pt.ulusofona.seen.ui.theme.SeenBorderSubtle
import pt.ulusofona.seen.ui.theme.SeenPrimary
import pt.ulusofona.seen.ui.theme.SeenSurface
import pt.ulusofona.seen.ui.theme.SeenTextPrimary
import pt.ulusofona.seen.ui.theme.SeenTextSecondary

private enum class AuthDialogMode {
    LOGIN,
    REGISTER
}

/**
 * Ecrã inicial de autenticação com suporte para Firebase Authentication
 * (Iniciar Sessão e Criar Conta) e entrada opcional em modo de demonstração.
 */
@Composable
fun AuthScreen(
    authState: AuthUiState,
    onLogin: (email: String, password: String) -> Unit,
    onRegister: (name: String, email: String, password: String) -> Unit,
    onClearError: () -> Unit,
    onEnterDemo: () -> Unit
) {
    var dialogMode by remember { mutableStateOf<AuthDialogMode?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SeenBackground)
    ) {
        // Mosaico decorativo de fundo inspirado no mockup de cartazes da Fase 1
        PosterBackdropMosaic(
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.32f)
        )

        // Gradiente escuro para garantir leitura confortável sobre o mosaico
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            SeenBackground.copy(alpha = 0.55f),
                            SeenBackground.copy(alpha = 0.85f),
                            SeenBackground
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = maxHeight)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Identidade central: logótipo, título e subtítulo do mockup
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SeenLogo(modifier = Modifier.size(84.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Seen",
                        color = SeenTextPrimary,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1).sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Os teus filmes e séries, num só lugar.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SeenTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

            // Ações principais de autenticação e entrada em modo demonstração
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        onClearError()
                        dialogMode = AuthDialogMode.LOGIN
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeenPrimary,
                        contentColor = SeenTextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = "Iniciar Sessão",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = {
                        onClearError()
                        dialogMode = AuthDialogMode.REGISTER
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SeenSurface,
                        contentColor = SeenTextPrimary
                    ),
                    border = BorderStroke(1.dp, SeenBorderSubtle),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = "Criar Conta",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                TextButton(
                    onClick = onEnterDemo
                ) {
                    Text(
                        text = "Entrar em modo demonstração",
                        color = SeenAccent,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                    )
                }
            }
        }
        }
    }

    dialogMode?.let { mode ->
        FirebaseAuthDialog(
            mode = mode,
            isLoading = authState.isLoading,
            errorMessage = authState.errorMessage,
            onDismiss = {
                if (!authState.isLoading) {
                    onClearError()
                    dialogMode = null
                }
            },
            onLogin = onLogin,
            onRegister = onRegister
        )
    }
}

@Composable
private fun PosterBackdropMosaic(modifier: Modifier = Modifier) {
    val paletteBlocks = remember {
        DemoData.demoMediaCatalog.map { Color(it.posterColorHex) }
    }
    Column(
        modifier = modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repeat(4) { rowIndex ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                repeat(3) { colIndex ->
                    val color = paletteBlocks[(rowIndex * 3 + colIndex) % paletteBlocks.size]
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(color, SeenSurface)
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun FirebaseAuthDialog(
    mode: AuthDialogMode,
    isLoading: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SeenAccent,
        unfocusedBorderColor = SeenBorderSubtle,
        focusedTextColor = SeenTextPrimary,
        unfocusedTextColor = SeenTextPrimary,
        focusedLabelColor = SeenAccent,
        unfocusedLabelColor = SeenTextSecondary,
        cursorColor = SeenAccent
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SeenSurface,
        title = {
            Text(
                text = if (mode == AuthDialogMode.LOGIN) "Iniciar Sessão" else "Criar Conta",
                color = SeenTextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (mode == AuthDialogMode.REGISTER) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome") },
                        singleLine = true,
                        enabled = !isLoading,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Palavra-passe") },
                    singleLine = true,
                    enabled = !isLoading,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (mode == AuthDialogMode.LOGIN) {
                        onLogin(email, password)
                    } else {
                        onRegister(name, email, password)
                    }
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SeenPrimary,
                    contentColor = SeenTextPrimary
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = SeenTextPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(if (mode == AuthDialogMode.LOGIN) "Entrar" else "Criar Conta")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) {
                Text("Cancelar", color = SeenTextSecondary)
            }
        }
    )
}