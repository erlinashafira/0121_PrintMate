package com.example.printmate.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.printmate.ui.theme.Cyan
import com.example.printmate.ui.theme.Ink
import com.example.printmate.ui.theme.Magenta
import com.example.printmate.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val state = viewModel.uiState
    val colors = MaterialTheme.colorScheme

    LaunchedEffect(Unit) { viewModel.clearState() }

    Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            InkBar()
            Spacer(Modifier.height(16.dp))
            // Judul dengan efek cetak meleset (cyan dan magenta bergeser)
            Box {
                val title = "Print\nMate"
                val style = MaterialTheme.typography.displayLarge
                Text(title, style = style, color = Cyan, modifier = Modifier.offset((-3).dp, (-2).dp))
                Text(title, style = style, color = Magenta, modifier = Modifier.offset(3.dp, 2.dp))
                Text(title, style = style, color = Ink)
            }
            Spacer(Modifier.height(8.dp))
            Text("Masuk dulu, pesanan sudah menunggu.", color = colors.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))

            state.errorMessage?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = colors.errorContainer),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Text(error, color = colors.onErrorContainer, modifier = Modifier.padding(12.dp))
                }
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                isError = state.emailError != null,
                supportingText = { state.emailError?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Kata Sandi") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (showPassword) "Sembunyikan" else "Lihat"
                        )
                    }
                },
                isError = state.passwordError != null,
                supportingText = { state.passwordError?.let { Text(it) } },
                visualTransformation = if (showPassword) VisualTransformation.None
                else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { viewModel.login(email, password, onSuccess = onLoginSuccess) },
                enabled = !state.isLoading,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(if (state.isLoading) "Memproses..." else "Masuk")
            }
            TextButton(modifier = Modifier.align(Alignment.CenterHorizontally), onClick = onNavigateToRegister, enabled = !state.isLoading) {
                Text("Belum punya akun? Daftar di sini")
            }
        }
    }
}