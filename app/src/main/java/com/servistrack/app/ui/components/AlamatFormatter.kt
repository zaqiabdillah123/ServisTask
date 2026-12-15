package com.servistrack.app.ui.components

private val PREFIKS_WILAYAH =
    Regex(
        "^(?:(?:kota|kabupaten|kab\\.?|kecamatan|kec\\.?|administrasi|dki|di)\\s+)+",
        RegexOption.IGNORE_CASE
    )
private val PREFIKS_KECAMATAN =
    Regex("^(?:kecamatan|kec\\.?)\\s+", RegexOption.IGNORE_CASE)

fun String.rapikanKapitalisasi(): String =
    trim().split(Regex("\\s+")).joinToString(" ") { kata ->
        kata.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }

/**
 * Format alamat seragam: jalan, Kec. [kecamatan], [kabupaten/kota], [provinsi].
 * Bagian kosong dilewati dan nama wilayah yang sudah tertulis di jalan tidak diulang.
 */
fun formatAlamatLengkap(
    alamat: String?,
    kabupatenKota: String?,
    kecamatan: String? = null,
    provinsi: String? = null,
    fallback: String = "Belum diisi"
): String {
    val bagian = mutableListOf<String>()
    alamat?.trim()?.takeIf { it.isNotEmpty() }?.let { bagian += it.rapikanKapitalisasi() }

    fun tambah(wilayah: String?, awalan: String = "") {
        val teks = wilayah?.trim().orEmpty()
        if (teks.isEmpty()) return
        val inti = teks.replace(PREFIKS_WILAYAH, "").trim()
        if (inti.isEmpty()) return
        val sudahAda = bagian.any {
            Regex("(?i)\\b${Regex.escape(inti)}\\b").containsMatchIn(it)
        }
        if (sudahAda) return
        val rapih = teks.rapikanKapitalisasi()
        bagian += if (awalan.isNotEmpty() && !PREFIKS_KECAMATAN.containsMatchIn(rapih)) {
            awalan + rapih
        } else {
            rapih
        }
    }

    tambah(kecamatan, awalan = "Kec. ")
    tambah(kabupatenKota)
    tambah(provinsi)

    return bagian.joinToString(", ").ifEmpty { fallback }
}
