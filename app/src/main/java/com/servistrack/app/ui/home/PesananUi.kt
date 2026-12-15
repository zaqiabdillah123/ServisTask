package com.servistrack.app.ui.home

import androidx.compose.ui.graphics.Color
import com.servistrack.app.data.local.entity.PesananServis
import com.servistrack.app.data.local.entity.RiwayatStatus
import com.servistrack.app.data.local.relation.PesananDetail
import com.servistrack.app.domain.model.ServisStatus
import com.servistrack.app.ui.components.formatAlamatLengkap
import com.servistrack.app.ui.theme.Blue600
import com.servistrack.app.ui.theme.Danger
import com.servistrack.app.ui.theme.Success
import com.servistrack.app.ui.theme.Warning
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Label filter status di tab Pesanan. */
object FilterPesanan {
    const val SEMUA = "Semua"
    const val BERLANGSUNG = "Berlangsung"
    const val SELESAI = "Selesai"
    const val DIBATALKAN = "Dibatalkan"

    val SEMUA_FILTER = listOf(SEMUA, BERLANGSUNG, SELESAI, DIBATALKAN)
}

private val LOKAL_ID = Locale.forLanguageTag("id-ID")

fun ServisStatus.berlangsung(): Boolean = when (this) {
    ServisStatus.MENUNGGU,
    ServisStatus.DIPERIKSA,
    ServisStatus.MENUNGGU_PERSETUJUAN,
    ServisStatus.DISETUJUI,
    ServisStatus.DIPERBAIKI -> true

    else -> false
}

fun ServisStatus.labelPesanan(): String = when (this) {
    ServisStatus.MENUNGGU -> "Menunggu Konfirmasi"
    ServisStatus.DIPERIKSA,
    ServisStatus.DIPERBAIKI,
    ServisStatus.MENUNGGU_PERSETUJUAN,
    ServisStatus.DISETUJUI -> "Sedang Diperbaiki"

    ServisStatus.SELESAI -> "Selesai"
    ServisStatus.DIBATALKAN -> "Dibatalkan"
    ServisStatus.DITOLAK -> "Ditolak"
}

fun ServisStatus.warnaPesanan(): Color = when (this) {
    ServisStatus.MENUNGGU -> Color(0xFFD97706)
    ServisStatus.DIPERIKSA,
    ServisStatus.DIPERBAIKI,
    ServisStatus.MENUNGGU_PERSETUJUAN,
    ServisStatus.DISETUJUI -> Blue600

    ServisStatus.SELESAI -> Success
    ServisStatus.DIBATALKAN, ServisStatus.DITOLAK -> Danger
}

fun cocokFilterPesanan(status: ServisStatus, filter: String): Boolean = when (filter) {
    FilterPesanan.BERLANGSUNG -> status.berlangsung()
    FilterPesanan.SELESAI -> status == ServisStatus.SELESAI
    FilterPesanan.DIBATALKAN -> status == ServisStatus.DIBATALKAN || status == ServisStatus.DITOLAK
    else -> true
}

/** Format ID yang ditampilkan ke pelanggan, mis. #SRV-20261213-01. */
fun idPesanan(pesanan: PesananServis): String {
    val tanggal = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(pesanan.tanggalPengajuan))
    return "#SRV-$tanggal-${pesanan.id.toString().padStart(2, '0')}"
}

fun formatTanggal(millis: Long): String =
    millis.takeIf { it > 0 }?.let { SimpleDateFormat("dd MMM yyyy", LOKAL_ID).format(Date(it)) }
        ?: "-"

fun formatTanggalWaktu(millis: Long): String =
    millis.takeIf { it > 0 }
        ?.let { SimpleDateFormat("dd MMM yyyy, HH:mm", LOKAL_ID).format(Date(it)) } ?: "-"

fun formatJam(millis: Long): String =
    millis.takeIf { it > 0 }?.let { SimpleDateFormat("HH:mm", LOKAL_ID).format(Date(it)) } ?: "-"

fun formatRupiah(nilai: Long): String =
    "Rp " + NumberFormat.getNumberInstance(LOKAL_ID).format(nilai)

fun metodeLayanan(pesanan: PesananServis): String =
    pesanan.metodeLayanan.takeIf { it == "On-Site" || it == "Drop-Off" } ?: "Drop-Off"

fun jadwalBooking(pesanan: PesananServis): Long =
    pesanan.jadwalBooking ?: pesanan.tanggalPengajuan

/**
 * Nama teknisi diambil dari riwayat perubahan status oleh teknisi.
 * Selama pesanan belum ditangani, tampilkan nama tempat servis sebagai penyedia jasa.
 */
fun namaTeknisi(detail: PesananDetail): String {
    val olehTeknisi = setOf(
        ServisStatus.DIPERIKSA,
        ServisStatus.DIPERBAIKI,
        ServisStatus.MENUNGGU_PERSETUJUAN,
        ServisStatus.DISETUJUI,
        ServisStatus.SELESAI,
        ServisStatus.DITOLAK
    )
    return detail.riwayatStatus
        .filter { it.status in olehTeknisi }
        .maxByOrNull { it.waktuPerubahan }
        ?.diubahOleh
        ?.takeIf { it.isNotBlank() }
        ?: detail.tempatServis?.namaTempat ?: "Teknisi"
}

fun alamatPengerjaan(detail: PesananDetail): String {
    // 1. Prioritas: alamat yang tersimpan di pesanan (dari form booking)
    detail.pesanan.alamatPengerjaan.takeIf { it.isNotBlank() }?.let { return it }

    // 2. Fallback dinamis berdasarkan metode layanan
    return if (metodeLayanan(detail.pesanan) == "On-Site") {
        val pengguna = detail.pengguna
        val alamat = formatAlamatLengkap(
            pengguna?.alamatToko,
            pengguna?.kab,
            pengguna?.kec,
            pengguna?.provinsi
        )
        if (alamat == "Belum diisi") {
            // Jika profil pelanggan kosong, gunakan alamat teknisi sebagai fallback
            detail.tempatServis?.alamat?.ifBlank { "-" } ?: "-"
        } else alamat
    } else {
        // Drop-Off: alamat bengkel/teknisi
        detail.tempatServis?.alamat?.ifBlank { "-" } ?: "-"
    }
}

/**
 * Estimasi siap hanya berasal dari konfirmasi teknisi (atau waktu selesai aktual).
 * Tidak ada lagi estimasi otomatis saat pesanan baru dibuat.
 */
fun estimasiSelesai(pesanan: PesananServis): Long =
    pesanan.tanggalSelesai?.takeIf { it > 0 }
        ?: pesanan.estimasiSiap?.takeIf { it > 0 }
        ?: 0L

/** Teks Estimasi Siap untuk kartu daftar pesanan dan halaman rincian. */
fun estimasiSiapLabel(pesanan: PesananServis): String = when {
    pesanan.status == ServisStatus.MENUNGGU -> "Menunggu konfirmasi teknisi"
    (pesanan.tanggalSelesai ?: 0L) > 0 -> "Selesai"
    (pesanan.estimasiSiap ?: 0L) > 0 -> formatTanggalWaktu(pesanan.estimasiSiap!!)
    else -> "Menunggu konfirmasi teknisi"
}

fun sisaEstimasi(estimasi: Long, sekarang: Long = System.currentTimeMillis()): String {
    val sisa = estimasi - sekarang
    if (sisa <= 0) return "Menunggu pembaruan teknisi"
    val menit = sisa / 60_000
    val jam = sisa / 3_600_000
    val hari = (sisa + 86_399_999) / 86_400_000
    return when {
        jam >= 24 -> "± $hari hari lagi"
        jam >= 1 -> "± $jam jam lagi"
        else -> "± ${menit.coerceAtLeast(1)} menit lagi"
    }
}

data class TahapPesanan(
    val judul: String,
    val waktu: Long?,
    val selesai: Boolean
)

private fun List<RiwayatStatus>.waktuStatus(vararg status: ServisStatus): Long? =
    filter { it.status in status }.minOfOrNull { it.waktuPerubahan }

/** Empat tahap progres utama yang dilihat pelanggan. */
fun tahapPesanan(detail: PesananDetail): List<TahapPesanan> {
    val riwayat = detail.riwayatStatus
    val dibuat = riwayat.waktuStatus(ServisStatus.MENUNGGU) ?: detail.pesanan.tanggalPengajuan
    val dikonfirmasi = riwayat.waktuStatus(ServisStatus.DIPERIKSA)
    val dikerjakan = riwayat.waktuStatus(
        ServisStatus.DIPERBAIKI,
        ServisStatus.MENUNGGU_PERSETUJUAN,
        ServisStatus.DISETUJUI
    )
    val selesai = riwayat.waktuStatus(ServisStatus.SELESAI) ?: detail.pesanan.tanggalSelesai

    return listOf(
        TahapPesanan("Pesanan Dibuat", dibuat, true),
        TahapPesanan("Dikonfirmasi Teknisi", dikonfirmasi, dikonfirmasi != null),
        TahapPesanan("Sedang Dikerjakan", dikerjakan, dikerjakan != null),
        TahapPesanan("Selesai", selesai, selesai != null)
    )
}


