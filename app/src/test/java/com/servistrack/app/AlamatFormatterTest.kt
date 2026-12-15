package com.servistrack.app

import com.servistrack.app.ui.components.formatAlamatLengkap
import org.junit.Assert.assertEquals
import org.junit.Test

class AlamatFormatterTest {
    @Test
    fun kotaYangSudahAdaTidakDiulang() {
        assertEquals(
            "Jl. Sudirman No. 97, Kota Bogor",
            formatAlamatLengkap("Jl. Sudirman No. 97, Kota Bogor", "Kota Bogor")
        )
    }

    @Test
    fun kotaDitambahkanJikaBelumAda() {
        assertEquals(
            "Jl. Sudirman No. 97, Kota Bogor",
            formatAlamatLengkap("Jl. Sudirman No. 97", "Kota Bogor")
        )
    }

    @Test
    fun prefiksKabDiabaikanSaatMengecekDuplikasi() {
        assertEquals(
            "Jl. Raya No. 1, Bogor",
            formatAlamatLengkap("Jl. Raya No. 1, Bogor", "Kab. Bogor")
        )
    }

    @Test
    fun kecamatanJugaTidakDiulang() {
        assertEquals(
            "Jl. Raya No. 1, Bogor",
            formatAlamatLengkap("Jl. Raya No. 1, Bogor", null, "Kec. Bogor")
        )
    }

    @Test
    fun provinsiDitambahkanSetelahKecamatan() {
        assertEquals(
            "Jl. Sudirman No. 97, Kota Bogor, Jawa Barat",
            formatAlamatLengkap("Jl. Sudirman No. 97", "Kota Bogor", null, "Jawa Barat")
        )
    }

    @Test
    fun provinsiTidakDiulang() {
        assertEquals(
            "Jl. Asia Afrika, Bandung, Jawa Barat",
            formatAlamatLengkap("Jl. Asia Afrika, Bandung, Jawa Barat", "Kota Bandung", null, "Jawa Barat")
        )
    }

    @Test
    fun prefiksAdministrasiDanDkiDiabaikan() {
        assertEquals(
            "Jl. Thamrin, Jakarta Pusat",
            formatAlamatLengkap(
                "Jl. Thamrin, Jakarta Pusat",
                "Kota Administrasi Jakarta Pusat",
                null,
                "DKI Jakarta"
            )
        )
    }
}
