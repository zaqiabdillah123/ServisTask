package com.servistrack.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.servistrack.app.data.local.entity.TempatServis
import com.servistrack.app.ui.theme.*
import com.servistrack.app.ui.theme.ServisTrackTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjukanServisScreen(
    viewModel: AjukanServisViewModel,
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val loading by viewModel.loading.collectAsState(initial = false)
    val error by viewModel.error.collectAsState(initial = null)
    val success by viewModel.success.collectAsState(initial = false)

    val namaBarang = remember { mutableStateOf("") }
    val merek = remember { mutableStateOf("") }
    val model = remember { mutableStateOf("") }
    val kategori = remember { mutableStateOf("") }
    val deskripsiKerusakan = remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    // Navigate back on success
    LaunchedEffect(success) {
        if (success) {
            onSuccess()
        }
    }

    ServisTrackTheme {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Background,
            topBar = {
                TopAppBar(
                    title = { Text("Ajukan Servis Baru") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Navy900,
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBack,
                                contentDescription = "Kembali",
                                tint = Color.White
                            )
                        }
                    }
                )
            }
        ) { padding ->
            if (loading) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Blue600)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(
                        16.dp,
                        16.dp,
                        16.dp,
                        100.dp
                    ) // bottom padding for button
                ) {
                    // Info barang
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Surface)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    text = "Informasi Barang",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Ink
                                )
                                Spacer(Modifier.height(16.dp))

                                OutlinedTextField(
                                    value = namaBarang.value,
                                    onValueChange = {
                                        namaBarang.value = it; viewModel.setNamaBarang(it)
                                    },
                                    label = {
                                        Text(
                                            "Nama Barang *",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Spacer(Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = merek.value,
                                    onValueChange = { merek.value = it; viewModel.setMerek(it) },
                                    label = {
                                        Text(
                                            "Merek *",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Spacer(Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = model.value,
                                    onValueChange = { model.value = it; viewModel.setModel(it) },
                                    label = {
                                        Text(
                                            "Model *",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Spacer(Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = kategori.value,
                                    onValueChange = {
                                        kategori.value = it; viewModel.setKategori(it)
                                    },
                                    label = {
                                        Text(
                                            "Kategori * (contoh: Smartphone, Laptop, TV)",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }
                        }
                    }

                    // Deskripsi kerusakan
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Surface)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    text = "Deskripsi Kerusakan",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Ink
                                )
                                Spacer(Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = deskripsiKerusakan.value,
                                    onValueChange = {
                                        deskripsiKerusakan.value =
                                            it; viewModel.setDeskripsiKerusakan(it)
                                    },
                                    label = {
                                        Text(
                                            "Deskripsi kerusakan *",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth().height(120.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                    singleLine = false
                                )
                            }
                        }
                    }

                    // Error message
                    item {
                        val errorMessage = error
                        if (errorMessage != null) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = Danger,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Spacer to push button to bottom area
                    item {
                        Spacer(Modifier.height(20.dp))
                    }

                    // Submit button
                    item {
                        Button(
                            onClick = { coroutineScope.launch { viewModel.submit() } },
                            enabled = !loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Blue600,
                                contentColor = Color.White
                            )
                        ) {
                            if (loading) {
                                CircularProgressIndicator(color = Color.White)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text("Ajukan Servis", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    // Footer text
                    item {
                        Spacer(Modifier.height(24.dp))
                        Text(
                            text = "Kolom * wajib diisi. Data disimpan lokal di perangkat Anda.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}


