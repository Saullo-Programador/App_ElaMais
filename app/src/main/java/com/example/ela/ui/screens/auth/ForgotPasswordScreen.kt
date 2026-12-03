package com.example.ela.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.example.ela.R
import com.example.ela.ui.navigation.Screen
import com.example.ela.ui.components.ButtonComponent
import com.example.ela.ui.components.InputComponent
import com.example.ela.ui.theme.ElaTheme

@Composable
fun ForgotPasswordScreen(
    navController: NavController,
    viewModel: AuthViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            // No Firebase Auth reset password traditionally returns "Success" via state,
            // but we can use a custom state or just a toast in the UI.
        }
    }

    ForgotPasswordContent(
        uiState = uiState,
        onResetPassword = { email -> viewModel.resetPassword(email) },
        onBack = {
            // Limpa o estado de sucesso do reset para que a tela de login não
            // redirecione automaticamente ao voltar.
            viewModel.clearAuthState()

            if (!navController.popBackStack()) {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.ForgotPassword.route) { inclusive = true }
                }
            }
        }
    )
}

@Composable
fun ForgotPasswordContent(
    uiState: AuthUiState,
    onResetPassword: (String) -> Unit,
    onBack: () -> Unit
) {
    var email by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .padding(24.dp,),
    ) {

        // Conteúdo centralizado
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Branding Icon
            Image(
                painter = painterResource(R.drawable.logo_ela_mais),
                contentDescription = "Logo",
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Title
            Text(
                text = "Recuperar Senha",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Insira seu e-mail para receber um link de redefinição de senha.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 32.dp, top = 8.dp)
            )

            // Email Input
            InputComponent(
                value = email,
                onValueChange = { email = it },
                label = "E-mail",
                placeholder = "exemplo@email.com",
                leadingIcon = Icons.Default.Email,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Reset Button
            ButtonComponent(
                text = "Enviar Link de Recuperação",
                loading = uiState is AuthUiState.Loading,
                onClick = {
                    onResetPassword(email)
                }
            )

            if (uiState is AuthUiState.Error) {
                Text(
                    text = uiState.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 16.dp),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }

            if (uiState is AuthUiState.Success) {
                Text(
                    text = "Verifique seu e-mail para redefinir a senha!",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 16.dp),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Botão voltar fixado no topo esquerdo, acima do conteúdo rolável.
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 10.dp)
                .zIndex(1f)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ForgotPasswordPreview() {
    ElaTheme {
        ForgotPasswordContent(
            uiState = AuthUiState.Idle,
            onResetPassword = { },
            onBack = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ForgotPasswordPreviewDark() {
    ElaTheme(
        darkTheme = true
    ) {
        ForgotPasswordContent(
            uiState = AuthUiState.Idle,
            onResetPassword = { },
            onBack = { }
        )
    }
}
