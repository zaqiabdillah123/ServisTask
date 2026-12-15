package com.servistrack.app

import com.servistrack.app.ui.components.KategoriKeahlian
import org.junit.Assert.assertEquals
import org.junit.Test

class KategoriKeahlianTest {
    @Test
    fun inputBaruDirapikanDanTitleCase() {
        assertEquals("Cctv Indoor", KategoriKeahlian.normalisasi("  cctv   indoor "))
        assertEquals("CCTV Alarm", KategoriKeahlian.normalisasi("CCTV, Alarm"))
    }

    @Test
    fun kategoriBaruDitambahkan() {
        assertEquals(
            "Elektronik,Cctv",
            KategoriKeahlian.tambah("Elektronik", "  cctv ")
        )
    }

    @Test
    fun duplikatTanpaBedaHurufDiabaikan() {
        assertEquals(
            "Elektronik,TV",
            KategoriKeahlian.tambah("Elektronik,TV", " tv ")
        )
    }

    @Test
    fun nilaiLamaDiLuarDaftarTetapDipertahankan() {
        assertEquals(
            setOf("Elektronik", "Cctv"),
            KategoriKeahlian.parse("elektronik, cctv")
        )
        assertEquals("TV", KategoriKeahlian.toggle("Cctv,TV", "cctv"))
    }
}
