package com.servistrack.app.ui.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.servistrack.app.ui.components.AvatarFoto
import com.servistrack.app.ui.components.FotoProfil
import com.servistrack.app.ui.components.SearchableDropdown
import com.servistrack.app.ui.components.WilayahData
import com.servistrack.app.ui.theme.*
import com.servistrack.app.ui.theme.ServisTrackTheme

@Composable
fun RegisterCustomerScreen(
    onRegister: (
        nama: String,
        email: String,
        nomorTelepon: String,
        nomorWhatsApp: String,
        alamat: String,
        provinsi: String,
        kab: String,
        kec: String,
        password: String,
        fotoProfil: String?,
        onFinished: () -> Unit
    ) -> Unit,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var nomorTelepon by remember { mutableStateOf("") }
    var nomorWhatsApp by remember { mutableStateOf("") }
    var alamat by remember { mutableStateOf("") }
    var provinsi by remember { mutableStateOf("") }
    var kab by remember { mutableStateOf("") }
    var kec by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var fotoProfil by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val wilayah = remember { WilayahData.load(context) }
    val pickFoto =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let { fotoProfil = FotoProfil.simpan(context, it) }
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
                    text = "Daftar Akun Pelanggan",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Buat akun untuk pemesanan servis elektronik",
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
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AvatarFoto(
                                path = fotoProfil,
                                nama = nama,
                                size = 88.dp,
                                shape = RoundedCornerShape(24.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            TextButton(onClick = {
                                pickFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }) {
                                Text(if (fotoProfil == null) "Pilih Foto" else "Ganti Foto")
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = nama,
                            onValueChange = { nama = it },
                            label = {
                                Text(
                                    "Nama Lengkap",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Blue600
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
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
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = nomorTelepon,
                            onValueChange = { nomorTelepon = it },
                            label = {
                                Text(
                                    "Nomor Telepon",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Phone,
                                    contentDescription = null,
                                    tint = Blue600
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = nomorWhatsApp,
                            onValueChange = { nomorWhatsApp = it },
                            label = {
                                Text(
                                    "Nomor WhatsApp (opsional)",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Phone,
                                    contentDescription = null,
                                    tint = Blue600
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))
                        SearchableDropdown(
                            label = "Provinsi",
                            value = provinsi,
                            options = WilayahData.provinsi(wilayah),
                            onSelect = { provinsi = it; kab = ""; kec = "" }
                        )
                        Spacer(Modifier.height(16.dp))
                        SearchableDropdown(
                            label = "Kabupaten/Kota",
                            value = kab,
                            options = WilayahData.kabupaten(wilayah, provinsi),
                            onSelect = { kab = it; kec = "" },
                            enabled = provinsi.isNotBlank(),
                            placeholder = if (provinsi.isBlank()) "Pilih provinsi dulu" else "Pilih kabupaten/kota"
                        )
                        Spacer(Modifier.height(16.dp))
                        SearchableDropdown(
                            label = "Kecamatan",
                            value = kec,
                            options = WilayahData.kecamatan(wilayah, provinsi, kab),
                            onSelect = { kec = it },
                            enabled = kab.isNotBlank(),
                            placeholder = if (kab.isBlank()) "Pilih kabupaten/kota dulu" else "Pilih atau ketik kecamatan",
                            allowCustom = true
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = alamat,
                            onValueChange = { alamat = it },
                            label = {
                                Text(
                                    "Alamat Lengkap / Jalan",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            supportingText = {
                                Text(
                                    "Nama jalan, nomor, RT/RW, patokan",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Home,
                                    contentDescription = null,
                                    tint = Blue600
                                )
                            },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = {
                                Text(
                                    "Kata Sandi",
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
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = {
                                Text(
                                    "Konfirmasi Kata Sandi",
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
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(24.dp))

                        errorMessage?.let {
                            Text(
                                it,
                                color = Color(0xFFB3261E),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                val error = when {
                                    nama.isBlank() -> "Nama lengkap wajib diisi"
                                    !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim())
                                        .matches() -> "Format email tidak valid"

                                    nomorTelepon.filter(Char::isDigit).length !in 10..15 -> "Nomor telepon harus 10-15 digit angka"
                                    nomorWhatsApp.isNotBlank() && (nomorWhatsApp.any { !it.isDigit() } || nomorWhatsApp.length !in 10..15) -> "Nomor WhatsApp harus 10-15 digit angka"
                                    provinsi.isBlank() -> "Provinsi wajib dipilih"
                                    kab.isBlank() -> "Kabupaten/Kota wajib dipilih"
                                    kec.isBlank() -> "Kecamatan wajib diisi"
                                    alamat.isBlank() -> "Alamat wajib diisi"
                                    password.length < 6 -> "Kata sandi minimal 6 karakter"
                                    password != confirmPassword -> "Konfirmasi kata sandi tidak cocok"
                                    else -> null
                                }
                                if (error != null) errorMessage = error else {
                                    errorMessage = null
                                    isLoading = true
                                    onRegister(
                                        nama.trim(),
                                        email.trim(),
                                        nomorTelepon.trim(),
                                        nomorWhatsApp.trim(),
                                        alamat.trim(),
                                        provinsi.trim(),
                                        kab.trim(),
                                        kec.trim(),
                                        password,
                                        fotoProfil
                                    ) { isLoading = false }
                                }
                            },
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Blue600,
                                contentColor = Color.White
                            )
                        ) {
                            if (isLoading) CircularProgressIndicator(
                                Modifier.size(20.dp),
                                color = Color.White
                            )
                            else Text("Daftar", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
                TextButton(
                    onClick = onBackToLogin,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        "Sudah punya akun? Masuk",
                        style = MaterialTheme.typography.labelMedium.copy(color = Color.White)
                    )
                }
            }
        }
    }
}
