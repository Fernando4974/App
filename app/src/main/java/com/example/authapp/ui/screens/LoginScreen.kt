package com.example.authapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.authapp.ui.components.CustomButton
import com.example.authapp.ui.components.CustomTextField
import com.example.authapp.ui.components.CustomTextButton
import com.example.authapp.utils.TokenManager
import com.example.authapp.viewmodel.AuthState
import com.example.authapp.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val tokenManager = TokenManager(context)

    val authState = viewModel.authState.value
    val uiState = viewModel.loginUiState.value

    // Manejo de efectos secundarios (navegación y mensajes)
    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                tokenManager.saveToken(authState.token)
                tokenManager.saveUserData(
                    authState.user.id,
                    authState.user.username,
                    authState.user.email
                )
                Toast.makeText(
                    context,
                    "¡Bienvenido ${authState.user.username}!",
                    Toast.LENGTH_SHORT
                ).show()
                viewModel.resetAuthState()
                onLoginSuccess()
            }
            is AuthState.Error -> {
                Toast.makeText(
                    context,
                    authState.message,
                    Toast.LENGTH_LONG
                ).show()
                viewModel.resetAuthState()
            }
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Título
            Text(
                text = "Bienvenido",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Inicia sesión para continuar",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Campo de Email
            CustomTextField(
                value = uiState.email,
                onValueChange = { viewModel.updateLoginEmail(it) },
                label = "Email",
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Email Icon"
                    )
                },
                errorMessage = uiState.emailError,
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Campo de Contraseña
            CustomTextField(
                value = uiState.password,
                onValueChange = { viewModel.updateLoginPassword(it) },
                label = "Contraseña",
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Password Icon"
                    )
                },
                isPassword = true,
                isPasswordVisible = uiState.isPasswordVisible,
                onPasswordVisibilityToggle = { viewModel.toggleLoginPasswordVisibility() },
                errorMessage = uiState.passwordError,
                keyboardType = KeyboardType.Password
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Botón de Login con CustomButton
            CustomButton(
                text = "Iniciar Sesión",
                onClick = { viewModel.login() },
                modifier = Modifier.fillMaxWidth(),
                isLoading = authState is AuthState.Loading,
                icon = Icons.Default.Login,
                enabled = authState !is AuthState.Loading
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Link a Registro con CustomTextButton
            CustomTextButton(
                text = "¿No tienes cuenta? Regístrate",
                onClick = onNavigateToRegister,
                isLoading = false
            )
        }
    }
}
