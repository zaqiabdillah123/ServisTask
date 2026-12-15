package com.servistrack.app.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.servistrack.app.ui.theme.Blue600

/**
 * Pilih beberapa provinsi sebagai area jangkauan. Nilai lama berupa teks bebas
 * tetap ditampilkan sebagai chip dan bisa dihapus.
 */
@Composable
fun AreaJangkauanSelector(
    nilai: String,
    onUbah: (String) -> Unit,
    provinsiTerpilih: String,
    onProvinsiChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val area = WilayahIndonesia.areaJangkauan(nilai)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (area.isEmpty()) {
            Text(
                "Pilih provinsi untuk menambah area layanan.",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8)
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                area.forEach { wilayah ->
                    FilterChip(
                        selected = true,
                        onClick = {
                            onUbah(area.filterNot { it.equals(wilayah, ignoreCase = true) }
                                .joinToString(","))
                        },
                        label = { Text(wilayah, style = MaterialTheme.typography.labelSmall) },
                        trailingIcon = {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Hapus $wilayah",
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Blue600,
                            selectedLabelColor = Color.White,
                            selectedTrailingIconColor = Color.White
                        )
                    )
                }
            }
        }

        SearchableDropdown(
            label = "Provinsi Area",
            value = provinsiTerpilih,
            options = WilayahIndonesia.PROVINSI,
            onSelect = onProvinsiChange
        )
        OutlinedButton(
            onClick = {
                onUbah((area + provinsiTerpilih).distinctBy { it.lowercase() }.joinToString(","))
                onProvinsiChange("")
            },
            enabled = provinsiTerpilih.isNotBlank() && area.none {
                it.equals(
                    provinsiTerpilih,
                    ignoreCase = true
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Tambah Area", style = MaterialTheme.typography.labelMedium)
        }
    }
}
