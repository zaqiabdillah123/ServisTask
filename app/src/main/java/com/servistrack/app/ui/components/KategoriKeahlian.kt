package com.servistrack.app.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.servistrack.app.ui.theme.Blue600

/** Daftar kategori yang dipakai bersama oleh registrasi dan edit profil teknisi. */
object KategoriKeahlian {
    val SEMUA = listOf(
        "Elektronik",
        "Smartphone",
        "Laptop & Komputer",
        "TV",
        "AC",
        "Kulkas",
        "Mesin Cuci",
        "Audio",
        "Konsol Game"
    )

    /** Rapikan input baru: buang koma/spasi berlebih dan jadikan Title Case. */
    fun normalisasi(nilai: String): String = nilai.replace(',', ' ').rapikanKapitalisasi()

    fun parse(nilai: String?): Set<String> =
        nilai?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.map { tersimpan ->
                SEMUA.firstOrNull { it.equals(tersimpan, ignoreCase = true) }
                    ?: tersimpan.rapikanKapitalisasi()
            }
            ?.distinctBy { it.lowercase() }
            ?.toSet()
            ?: emptySet()

    fun toggle(nilai: String?, kategori: String): String {
        val terpilih = parse(nilai)
        val ada = terpilih.firstOrNull { it.equals(kategori, ignoreCase = true) }
        return (if (ada != null) terpilih - ada else terpilih + kategori).joinToString(",")
    }

    /** Tambah kategori bebas; duplikat (tanpa beda huruf besar/kecil) diabaikan. */
    fun tambah(nilai: String?, kategoriBaru: String): String {
        val baru = normalisasi(kategoriBaru)
        if (baru.isEmpty()) return nilai.orEmpty()
        val terpilih = parse(nilai)
        if (terpilih.any { it.equals(baru, ignoreCase = true) }) return nilai.orEmpty()
        return encode(terpilih + baru)
    }

    fun encode(terpilih: Set<String>): String = terpilih.joinToString(",")
}

@Composable
fun KategoriKeahlianSelector(
    terpilih: Set<String>,
    onToggle: (String) -> Unit,
    onTambah: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Nilai lama di luar daftar tetap ditampilkan agar tidak hilang saat diedit.
    val opsi = KategoriKeahlian.SEMUA + terpilih.filterNot { lama ->
        KategoriKeahlian.SEMUA.any { it.equals(lama, ignoreCase = true) }
    }
    var teks by remember { mutableStateOf("") }
    var duplikat by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    var gulirKeAkhir by remember { mutableStateOf(false) }

    // Chip baru ditambahkan di ujung baris; geser agar langsung terlihat.
    LaunchedEffect(gulirKeAkhir, terpilih) {
        if (gulirKeAkhir) {
            withFrameNanos { }
            scrollState.animateScrollTo(scrollState.maxValue)
            gulirKeAkhir = false
        }
    }

    fun tambah() {
        val baru = KategoriKeahlian.normalisasi(teks)
        if (baru.isEmpty()) return
        if (terpilih.any { it.equals(baru, ignoreCase = true) }) {
            duplikat = true
            return
        }
        onTambah(baru)
        teks = ""
        duplikat = false
        gulirKeAkhir = true
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            opsi.forEach { kategori ->
                FilterChip(
                    selected = terpilih.any { it.equals(kategori, ignoreCase = true) },
                    onClick = { onToggle(kategori) },
                    label = { Text(kategori, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Blue600,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = teks,
                onValueChange = {
                    teks = it
                    duplikat = false
                },
                label = { Text("Kategori lainnya", style = MaterialTheme.typography.labelSmall) },
                placeholder = { Text("Contoh: CCTV", style = MaterialTheme.typography.labelSmall) },
                singleLine = true,
                isError = duplikat,
                supportingText = if (duplikat) {
                    { Text("Kategori sudah dipilih", style = MaterialTheme.typography.labelSmall) }
                } else null,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { tambah() }),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = { tambah() }, enabled = teks.isNotBlank()) {
                Text("Tambah", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
