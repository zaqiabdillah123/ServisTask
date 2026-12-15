package com.servistrack.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.servistrack.app.data.local.entity.RiwayatStatus
import com.servistrack.app.data.local.entity.Pembayaran
import com.servistrack.app.data.local.entity.PesananServis
import com.servistrack.app.data.local.relation.PesananDetail
import com.servistrack.app.domain.model.MetodePembayaran
import com.servistrack.app.domain.model.ServisStatus
import com.servistrack.app.domain.model.StatusPembayaran
import com.servistrack.app.ui.theme.*
import com.servistrack.app.ui.theme.ServisTrackTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PesananDetailScreen(
    detail: PesananDetail,
    riwayatStatus: List<RiwayatStatus>,
    onBack: () -> Unit,
    onBatalkan: (() -> Unit)? = null,
    onPesanLagi: (() -> Unit)? = null,
    onHubungiTeknisi: (() -> Unit)? = null,
    onKirimRating: ((Int) -> Unit)? = null,
    onKirimKomentar: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val pesanan = detail.pesanan
    val statusColor = pesanan.status.warnaPesanan()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val showCancelDialog = remember { mutableStateOf(false) }
    val showKomentarDialog = remember { mutableStateOf(false) }
    val showNilaiDialog = remember { mutableStateOf(false) }

    // Defensive: merge riwayat dari argumen dan relation, gunakan list kosong jika null
    val mergedRiwayat = (riwayatStatus.ifEmpty { detail.riwayatStatus }).orEmpty()
    val safeDetail = detail.copy(riwayatStatus = mergedRiwayat)
    val tahapan = tahapPesanan(safeDetail)
    val estimasi = estimasiSelesai(pesanan)
    val selesai = pesanan.status == ServisStatus.SELESAI || (pesanan.tanggalSelesai ?: 0L) > 0
    val menungguKonfirmasi = pesanan.status == ServisStatus.MENUNGGU || estimasi <= 0L
    val pembayaran = detail.pembayaran
    val alamatPengerjaanText = alamatPengerjaan(safeDetail)
    val namaTeknisiText = namaTeknisi(safeDetail)
    val barang = detail.barang
    val tempatServis = detail.tempatServis
    val pengguna = detail.pengguna

    ServisTrackTheme {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Background,
            bottomBar = {
                if (selesai && (onKirimRating != null || onKirimKomentar != null)) {
                    Surface(shadowElevation = 8.dp, color = Surface) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showKomentarDialog.value = true },
                                enabled = onKirimKomentar != null,
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Komentar", fontWeight = FontWeight.Bold) }
                            Button(
                                onClick = { showNilaiDialog.value = true },
                                enabled = onKirimRating != null,
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Blue600,
                                    contentColor = Color.White
                                )
                            ) { Text("Nilai", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            },
            topBar = {
                TopAppBar(
                    title = { Text("Detail Pesanan") },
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                SnackbarHost(hostState = snackbarHostState)
                Spacer(Modifier.height(8.dp))

                // ===== Status header =====
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.1f))
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Status Saat Ini",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = statusColor
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = idPesanan(pesanan),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Navy900
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = pesanan.status.labelPesanan(),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = statusColor
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(statusColor, RoundedCornerShape(100.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = "Status",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))

                // ===== Stepper progres =====
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = "Progres Pengerjaan",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Ink
                        )
                        Spacer(Modifier.height(16.dp))

                        tahapan.withIndex().forEach { (index, tahap) ->
                            val isLast = index == tahapan.lastIndex
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .background(
                                            if (tahap.selesai) Success else Color(0xFFE2E8F0),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (tahap.selesai) Color.White else Ink
                                    )
                                }
                                Spacer(Modifier.width(10.dp))

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = tahap.judul,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (tahap.selesai) Ink else Color(0xFF64748B)
                                        )
                                    )
                                    tahap.waktu?.let {
                                        Text(
                                            text = formatTanggalWaktu(it),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                }

                                if (!isLast) {
                                    Spacer(Modifier.width(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(40.dp)
                                            .background(Outline)
                                    )
                                }
                            }
                            if (!isLast) Spacer(Modifier.height(16.dp))
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))

                // ===== Estimasi selesai =====
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Estimasi Siap",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF64748B)
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (menungguKonfirmasi) "Menunggu konfirmasi teknisi" else "${
                                        formatTanggalWaktu(
                                            estimasi
                                        )
                                    } WIB",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selesai) Success else Color(0xFFD97706)
                                )
                            }
                            Column(
                                modifier = Modifier.wrapContentWidth(),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = when {
                                        selesai -> "Selesai"
                                        menungguKonfirmasi -> "Menunggu teknisi"
                                        else -> sisaEstimasi(estimasi)
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selesai) Success else Color(0xFFD97706)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))

                // ===== Nama pemilik / pelanggan =====
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = "Nama Pemilik",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Ink
                        )
                        Spacer(Modifier.height(12.dp))
                        InfoRow(label = "Nama", value = pengguna.nama.ifBlank { "-" })
                        InfoRow(
                            label = "Nomor HP",
                            value = pengguna.nomorTelepon.ifBlank { pengguna.nomorWhatsApp ?: "-" }
                        )
                        if (metodeLayanan(pesanan) == "On-Site") {
                            InfoRow(label = "Alamat", value = alamatPengerjaanText)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))

                // ===== Detail pesanan & perangkat =====
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = "Detail Pesanan",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Ink
                        )
                        Spacer(Modifier.height(16.dp))
                        InfoRow(label = "ID Pesanan", value = idPesanan(pesanan))
                        InfoRow(
                            label = "Tanggal Booking",
                            value = formatTanggal(pesanan.tanggalPengajuan)
                        )
                        InfoRow(
                            label = "Jadwal",
                            value = "${formatTanggal(jadwalBooking(pesanan))}, ${
                                formatJam(
                                    jadwalBooking(pesanan)
                                )
                            }"
                        )
                        InfoRow(label = "Metode Layanan", value = metodeLayanan(pesanan))
                        InfoRow(label = "Alamat Pengerjaan", value = alamatPengerjaanText)
                        Spacer(Modifier.height(8.dp))
                        Divider(color = Outline)
                        Spacer(Modifier.height(8.dp))
                        InfoRow(label = "Perangkat", value = barang.namaBarang)
                        barang.merek.takeIf { it.isNotBlank() }?.let {
                            InfoRow(label = "Merek", value = it)
                        }
                        barang.model.takeIf { it.isNotBlank() }?.let {
                            InfoRow(label = "Model", value = it)
                        }
                        InfoRow(label = "Kategori", value = barang.kategori ?: "-")
                        InfoRow(label = "Keluhan", value = pesanan.deskripsiKerusakan)
                    }
                }
                Spacer(Modifier.height(16.dp))

                // ===== Biaya & pembayaran =====
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = "Biaya & Pembayaran",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Ink
                        )
                        Spacer(Modifier.height(16.dp))
                        pesanan.estimasiBiaya.takeIf { it != null && it > 0 }?.let {
                            InfoRow(label = "Estimasi Biaya", value = formatRupiah(it))
                        }
                        InfoRow(
                            label = "Rincian Biaya",
                            value = "Estimasi jasa + sparepart sesuai perbaikan"
                        )
                        pembayaran?.let { bayar ->
                            InfoRow(
                                label = "Metode Pembayaran",
                                value = when (bayar.metodePembayaran) {
                                    MetodePembayaran.TUNAI -> "Tunai"
                                    MetodePembayaran.TRANSFER -> "Transfer Bank"
                                    MetodePembayaran.QRIS -> "QRIS"
                                }
                            )
                        }
                        val lunas = pembayaran?.statusPembayaran == StatusPembayaran.LUNAS
                        InfoRow(
                            label = "Status Pembayaran",
                            value = if (lunas) "Lunas" else "Belum Dibayar",
                            valueColor = if (lunas) Success else Warning
                        )
                        if (pesanan.catatanTeknisi?.isNotBlank() == true) {
                            InfoRow(label = "Catatan Teknisi", value = pesanan.catatanTeknisi)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))

                // ===== Tombol aksi =====
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = "Aksi",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Ink
                        )
                        Spacer(Modifier.height(12.dp))

                        if (pesanan.status == ServisStatus.MENUNGGU && onBatalkan != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { showCancelDialog.value = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = Danger
                                    )
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = null,
                                            tint = Danger,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            "Batalkan Pesanan",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Danger
                                            )
                                        )
                                    }
                                }
                                if (onHubungiTeknisi != null) {
                                    Button(
                                        onClick = onHubungiTeknisi,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Blue600,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.Chat,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                "Hubungi Teknisi (Chat)",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (selesai) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (onPesanLagi != null) {
                                    Button(
                                        modifier = Modifier.weight(1f),
                                        onClick = onPesanLagi,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.Transparent,
                                            contentColor = Blue600
                                        )
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.Repeat,
                                                contentDescription = null,
                                                tint = Blue600,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                "Pesan Lagi",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = Blue600
                                                )
                                            )
                                        }
                                    }
                                }
                                if (onHubungiTeknisi != null) {
                                    Button(
                                        modifier = Modifier.weight(1f),
                                        onClick = onHubungiTeknisi,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFEFF6FF),
                                            contentColor = Blue600
                                        )
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.Chat,
                                                contentDescription = null,
                                                tint = Blue600,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                "Hubungi Teknisi (Chat)",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = Blue600
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))

                // ===== Riwayat status =====
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = "Riwayat Status",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Ink
                        )
                        Spacer(Modifier.height(16.dp))
                        if (riwayatStatus.isEmpty()) {
                            Text(
                                text = "Belum ada riwayat status",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Muted
                            )
                        } else {
                            StatusTimeline(riwayatStatus = riwayatStatus)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            // Dialog komentar & nilai terpisah
            if (showKomentarDialog.value) {
                KomentarDialog(
                    onKirim = { komentar ->
                        onKirimKomentar?.invoke(komentar)
                        showKomentarDialog.value = false
                    },
                    onDismiss = { showKomentarDialog.value = false }
                )
            }
            if (showNilaiDialog.value) {
                NilaiDialog(
                    onKirim = { rating ->
                        onKirimRating?.invoke(rating)
                        showNilaiDialog.value = false
                    },
                    onDismiss = { showNilaiDialog.value = false }
                )
            }

            // Dialog konfirmasi pembatalan
            if (showCancelDialog.value) {
                AlertDialog(
                    onDismissRequest = { showCancelDialog.value = false },
                    title = {
                        Text(
                            "Batalkan Pesanan?",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    text = {
                        Text(
                            "Pesanan ${idPesanan(pesanan)} akan dibatalkan dan tidak dapat diulangi.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            showCancelDialog.value = false
                            onBatalkan?.invoke()
                        }) {
                            Text(
                                "Batalkan",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Danger
                                )
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCancelDialog.value = false }) {
                            Text("Tutup")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun KomentarDialog(
    onKirim: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var komentar by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tulis Komentar") },
        text = {
            OutlinedTextField(
                value = komentar,
                onValueChange = { komentar = it },
                label = { Text("Komentar") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onKirim(komentar) },
                enabled = komentar.isNotBlank()
            ) { Text("Kirim") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Tutup") } }
    )
}

@Composable
private fun NilaiDialog(
    onKirim: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var rating by remember { mutableStateOf(5) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Beri Nilai") },
        text = {
            Row {
                (1..5).forEach { bintang ->
                    IconButton(onClick = { rating = bintang }) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Bintang $bintang",
                            tint = if (bintang <= rating) Color(0xFFF59E0B) else Color(0xFFE2E8F0),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onKirim(rating) }) { Text("Kirim") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Tutup") } }
    )
}

@Composable
fun InfoRow(
    label: String,
    value: String,
    valueColor: Color = Ink
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Muted
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun StatusTimeline(riwayatStatus: List<RiwayatStatus>) {
    // Detail screen already scrolls as one Column. A nested LazyColumn here causes
    // an infinite-height measurement crash when opening a pesanan.
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        riwayatStatus.forEachIndexed { index, riwayat ->
            StatusTimelineItem(
                riwayat = riwayat,
                statusColor = riwayat.status.warnaPesanan(),
                isFirst = index == 0,
                isLast = index == riwayatStatus.lastIndex
            )
        }
    }
}

@Composable
fun StatusTimelineItem(
    riwayat: RiwayatStatus,
    statusColor: Color,
    isFirst: Boolean,
    isLast: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(top = if (isFirst) 0.dp else 8.dp)
                .padding(bottom = if (isLast) 0.dp else 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isFirst) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(16.dp)
                        .background(Outline)
                )
            }
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(statusColor, RoundedCornerShape(8.dp))
                    .border(3.dp, Surface, RoundedCornerShape(8.dp))
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(16.dp)
                        .background(Outline)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = if (isFirst) 0.dp else 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = riwayat.status.labelPesanan(),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Ink
                )
                Text(
                    text = formatTanggalWaktu(riwayat.waktuPerubahan),
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Oleh: ${riwayat.diubahOleh}",
                style = MaterialTheme.typography.bodySmall,
                color = Muted
            )
            if (riwayat.keterangan.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = riwayat.keterangan,
                    style = MaterialTheme.typography.bodySmall,
                    color = Ink
                )
            }
        }
    }
}
