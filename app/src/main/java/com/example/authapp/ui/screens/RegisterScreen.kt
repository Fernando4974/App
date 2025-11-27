package com.example.authapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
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
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    val context = LocalContext.current
    val tokenManager = TokenManager(context)

    val authState = viewModel.authState.value
    val uiState = viewModel.registerUiState.value

    // Manejo de efectos secundarios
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
                    "¡Cuenta creada exitosamente!",
                    Toast.LENGTH_SHORT
                ).show()
                viewModel.resetAuthState()
                onRegisterSuccess()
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
                text = "Crear Cuenta",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Regístrate para comenzar",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Campo de Username
            CustomTextField(
                value = uiState.username,
                onValueChange = { viewModel.updateRegisterUsername(it) },
                label = "Nombre de usuario",
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Username Icon"
                    )
                },
                errorMessage = uiState.usernameError,
                keyboardType = KeyboardType.Text
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Campo de Email
            CustomTextField(
                value = uiState.email,
                onValueChange = { viewModel.updateRegisterEmail(it) },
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
                onValueChange = { viewModel.updateRegisterPassword(it) },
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
                onPasswordVisibilityToggle = { viewModel.toggleRegisterPasswordVisibility() },
                errorMessage = uiState.passwordError,
                keyboardType = KeyboardType.Password
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Botón de Registro con CustomButton
            CustomButton(
                text = "Registrarse",
                onClick = { viewModel.register() },
                modifier = Modifier.fillMaxWidth(),
                isLoading = authState is AuthState.Loading,
                icon = Icons.Default.PersonAdd,
                enabled = authState !is AuthState.Loading
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Link a Login con CustomTextButton
            CustomTextButton(
                text = "¿Ya tienes cuenta? Inicia sesión",
                onClick = onNavigateToLogin,
                isLoading = false
            )
        }
    }
}
