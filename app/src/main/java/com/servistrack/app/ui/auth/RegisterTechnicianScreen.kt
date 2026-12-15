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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.ui.unit.sp
import com.servistrack.app.ui.components.AreaJangkauanSelector
import com.servistrack.app.ui.components.AvatarFoto
import com.servistrack.app.ui.components.FotoProfil
import com.servistrack.app.ui.components.KategoriKeahlian
import com.servistrack.app.ui.components.KategoriKeahlianSelector
import com.servistrack.app.ui.components.SearchableDropdown
import com.servistrack.app.ui.components.WilayahData
import com.servistrack.app.ui.components.WilayahIndonesia
import com.servistrack.app.ui.theme.*
import com.servistrack.app.ui.theme.ServisTrackTheme

@Composable
fun RegisterTechnicianScreen(
    onRegister: (
        nama: String,
        email: String,
        nomorTelepon: String,
        nomorWhatsApp: String,
        password: String,
        alamatToko: String,
        provinsi: String,
        kab: String,
        kec: String,
        kategoriKeahlian: String,
        pengalamanKerja: String,
        sertifikatKeahlian: String,
        areaJangkauan: String,
        deskripsiToko: String,
        fotoProfil: String?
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
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var alamatToko by remember { mutableStateOf("") }
    var provinsi by remember { mutableStateOf("") }
    var kab by remember { mutableStateOf("") }
    var kec by remember { mutableStateOf("") }
    var kategoriKeahlian by remember { mutableStateOf("") }
    var pengalamanKerja by remember { mutableStateOf("") }
    var sertifikatKeahlian by remember { mutableStateOf("") }
    var areaJangkauan by remember { mutableStateOf("") }
    var provinsiArea by remember { mutableStateOf("") }
    var deskripsiToko by remember { mutableStateOf("") }
    var fotoProfil by remember { mutableStateOf<String?>(null) }
    var errorValidasi by remember { mutableStateOf<String?>(null) }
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
                    text = "Daftar Akun Teknisi",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Buat akun untuk menerima order servis elektronik",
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
                        // Foto Profil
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

                        // Informasi Akun
                        Text(
                            "Informasi Akun",
                            style = MaterialTheme.typography.titleMedium,
                            color = Navy900
                        )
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
                                    "Nomor WhatsApp",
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
                        Divider(color = Color(0xFFE2E8F0))
                        Spacer(Modifier.height(24.dp))

                        // Informasi Toko
                        Text(
                            "Informasi Toko",
                            style = MaterialTheme.typography.titleMedium,
                            color = Navy900
                        )
                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = alamatToko,
                            onValueChange = { alamatToko = it },
                            label = {
                                Text(
                                    "Alamat Toko",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Home,
                                    contentDescription = null,
                                    tint = Blue600
                                )
                            },
                            supportingText = {
                                Text(
                                    "Nama jalan, nomor, RT/RW, kelurahan (tanpa kota/kabupaten)",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))
                        SearchableDropdown(
                            label = "Provinsi",
                            value = provinsi,
                            options = WilayahIndonesia.PROVINSI,
                            onSelect = { provinsi = it; kab = ""; kec = "" },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))
                        SearchableDropdown(
                            label = "Kabupaten/Kota",
                            value = kab,
                            options = WilayahData.kabupaten(wilayah, provinsi),
                            onSelect = { kab = it; kec = "" },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = provinsi.isNotBlank(),
                            placeholder = if (provinsi.isBlank()) "Pilih provinsi dulu" else "Pilih kabupaten/kota"
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = kec,
                            onValueChange = { kec = it },
                            label = {
                                Text(
                                    "Kecamatan",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = deskripsiToko,
                            onValueChange = { deskripsiToko = it },
                            label = {
                                Text(
                                    "Deskripsi Toko",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = null,
                                    tint = Blue600
                                )
                            },
                            minLines = 3,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(24.dp))
                        Divider(color = Color(0xFFE2E8F0))
                        Spacer(Modifier.height(24.dp))

                        // Keahlian & Layanan
                        Text(
                            "Keahlian & Layanan",
                            style = MaterialTheme.typography.titleMedium,
                            color = Navy900
                        )
                        Spacer(Modifier.height(16.dp))

                        Text(
                            "Kategori Keahlian (pilih satu atau lebih)",
                            style = MaterialTheme.typography.labelMedium,
                            color = Navy900
                        )
                        Spacer(Modifier.height(8.dp))
                        KategoriKeahlianSelector(
                            terpilih = KategoriKeahlian.parse(kategoriKeahlian),
                            onToggle = {
                                kategoriKeahlian = KategoriKeahlian.toggle(kategoriKeahlian, it)
                            },
                            onTambah = {
                                kategoriKeahlian = KategoriKeahlian.tambah(kategoriKeahlian, it)
                            }
                        )
                        if (KategoriKeahlian.parse(kategoriKeahlian).isEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Pilih minimal 1 kategori",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFDC2626)
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = pengalamanKerja,
                            onValueChange = { pengalamanKerja = it },
                            label = {
                                Text(
                                    "Pengalaman Kerja (contoh: 5 Tahun)",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = sertifikatKeahlian,
                            onValueChange = { sertifikatKeahlian = it },
                            label = {
                                Text(
                                    "Sertifikat Keahlian",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Area Jangkauan Layanan",
                            style = MaterialTheme.typography.labelMedium,
                            color = Navy900
                        )
                        Spacer(Modifier.height(8.dp))
                        AreaJangkauanSelector(
                            nilai = areaJangkauan,
                            onUbah = { areaJangkauan = it },
                            provinsiTerpilih = provinsiArea,
                            onProvinsiChange = { provinsiArea = it }
                        )

                        Spacer(Modifier.height(24.dp))

                        errorValidasi?.let {
                            Text(
                                it,
                                color = Color(0xFFDC2626),
                                style = MaterialTheme.typography.labelSmall
                            )
                            Spacer(Modifier.height(8.dp))
                        }

                        Button(
                            onClick = {
                                val areaFinal =
                                    (WilayahIndonesia.areaJangkauan(areaJangkauan) + provinsiArea)
                                        .filter { it.isNotBlank() }
                                        .distinctBy { it.lowercase() }
                                        .joinToString(",")
                                val kurang = buildList {
                                    if (nama.isBlank()) add("Nama Lengkap")
                                    if (email.isBlank()) add("Email")
                                    else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim())
                                            .matches()
                                    ) add("Email (format salah)")
                                    if (nomorTelepon.isBlank()) add("Nomor Telepon")
                                    if (nomorWhatsApp.isBlank()) add("Nomor WhatsApp")
                                    else if (!nomorWhatsApp.all(Char::isDigit) || nomorWhatsApp.length !in 10..15) add(
                                        "Nomor WhatsApp (10-15 digit angka)"
                                    )
                                    if (password.isBlank()) add("Kata Sandi")
                                    else if (password.length < 6) add("Kata Sandi (min. 6 karakter)")
                                    if (password != confirmPassword) add("Konfirmasi Kata Sandi")
                                    if (alamatToko.isBlank()) add("Alamat Toko")
                                    if (provinsi.isBlank()) add("Provinsi")
                                    if (KategoriKeahlian.parse(kategoriKeahlian)
                                            .isEmpty()
                                    ) add("Kategori Keahlian")
                                    if (areaFinal.isBlank()) add("Area Jangkauan (Provinsi)")
                                }
                                if (kurang.isNotEmpty()) {
                                    errorValidasi = "Lengkapi: ${kurang.joinToString()}"
                                } else {
                                    errorValidasi = null
                                    focusManager.clearFocus()
                                    onRegister(
                                        nama, email, nomorTelepon, nomorWhatsApp,
                                        password, alamatToko, provinsi, kab, kec,
                                        kategoriKeahlian, pengalamanKerja,
                                        sertifikatKeahlian, areaFinal, deskripsiToko, fotoProfil
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Blue600,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Daftar", style = MaterialTheme.typography.labelLarge)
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