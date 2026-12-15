package com.servistrack.app.ui.auth

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.TextButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.servistrack.app.ui.theme.*
import com.servistrack.app.ui.theme.ServisTrackTheme

@Composable
fun LoginScreen(
    navController: NavController,
    onRegister: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onFacebookLogin: () -> Unit,
    viewModel: AuthViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoggingIn by remember { mutableStateOf(false) }
    val loginResult by viewModel.loginResult.collectAsState()

    // Navigate on login success
    LaunchedEffect(loginResult) {
        val result = loginResult
        if (result is AuthViewModel.LoginResult.Success) {
            isLoggingIn = false
            val user = (result as AuthViewModel.LoginResult.Success).user
            val targetRole = when (user.role) {
                com.servistrack.app.domain.model.Role.PELANGGAN -> "pelanggan"
                com.servistrack.app.domain.model.Role.ADMIN -> "teknisi"
            }
            navController.navigate("home/$targetRole/${user.id}") {
                popUpTo("splash") { inclusive = true }
            }
        } else if (result is AuthViewModel.LoginResult.Error) {
            isLoggingIn = false
        }
    }

    ServisTrackTheme {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Navy900
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "Masuk ke ServisTrack",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Layanan servis elektronik lokal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(Modifier.height(32.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        // Email field
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it; if (loginResult != null) viewModel.clearResult()
                            },
                            label = { Text("Email", style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Email,
                                    contentDescription = null,
                                    tint = Blue600
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(16.dp))
                        // Password field
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it; if (loginResult != null) viewModel.clearResult()
                            },
                            label = {
                                Text(
                                    "Password",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Blue600
                                )
                            },
                            trailingIcon = {
                                TextButton(
                                    onClick = { passwordVisible = !passwordVisible },
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Text(
                                        text = if (passwordVisible) "Sembunyikan" else "Tampilkan",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Blue600
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))

                        // Error message
                        val result = loginResult
                        val errorMessage =
                            if (result is AuthViewModel.LoginResult.Error) result.message else null
                        if (errorMessage != null) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = Danger,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(12.dp))
                        }

                        Spacer(Modifier.height(8.dp))

                        // Login button
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                isLoggingIn = true
                                viewModel.login(email, password)
                            },
                            enabled = email.isNotBlank() && password.isNotBlank() && !isLoggingIn,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (email.isNotBlank() && password.isNotBlank()) Blue600 else Surface.copy(
                                    alpha = 0.5f
                                ),
                                contentColor = Color.White
                            )
                        ) {
                            if (isLoggingIn) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Masuk", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))

                // Divider with "atau"
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    HorizontalDivider(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 16.dp),
                        color = Color.White.copy(alpha = 0.3f)
                    )
                    Text(
                        "atau",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                    HorizontalDivider(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp),
                        color = Color.White.copy(alpha = 0.3f)
                    )
                }
                Spacer(Modifier.height(16.dp))

                // Google Login Button - REAL IMPLEMENTATION
                OutlinedButton(
                    onClick = onGoogleSignIn,
                    enabled = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Navy900,
                        containerColor = Surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Google "G" logo
                        Box(
                            modifier = Modifier.size(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        Color.White.copy(alpha = 0.9f),
                                        RoundedCornerShape(4.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "G",
                                    color = Blue600,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Masuk dengan Google",
                            style = MaterialTheme.typography.labelLarge,
                            color = Navy900,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))

                // Facebook Login Button - REAL IMPLEMENTATION
                OutlinedButton(
                    onClick = onFacebookLogin,
                    enabled = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Navy900,
                        containerColor = Surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Facebook "f" logo
                        Box(
                            modifier = Modifier.size(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color.White, RoundedCornerShape(4.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "f",
                                    color = Color(0xFF1877F2),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Masuk dengan Facebook",
                            style = MaterialTheme.typography.labelLarge,
                            color = Navy900,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = onRegister,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Navy900
                    )
                ) {
                    Text(
                        "Daftar Akun Baru",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { navController.navigate("home/pelanggan/0") }) {
                    Text("Masuk sebagai Guest", color = Color.White)
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Data tetap disimpan di perangkat Anda. Tidak ada server eksternal.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
