package com.servistrack.app

import com.servistrack.app.ui.components.WilayahIndonesia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WilayahIndonesiaTest {
    @Test
    fun datasetLengkap() {
        assertEquals(38, WilayahIndonesia.PROVINSI.size)
        assertEquals(514, WilayahIndonesia.KABUPATEN.values.sumOf { it.size })
    }

    @Test
    fun provinsiPemekaranPunyaKabupaten() {
        listOf("Papua Selatan", "Papua Tengah", "Papua Pegunungan", "Papua Barat Daya").forEach {
            assertEquals(true, WilayahIndonesia.daftarKabupaten(it).isNotEmpty())
        }
    }

    @Test
    fun provinsiLamaDideteksiDariKabupaten() {
        assertEquals("Jawa Barat", WilayahIndonesia.provinsiDariKabupaten("Kota Bogor"))
        assertEquals("Jawa Barat", WilayahIndonesia.provinsiDariKabupaten("Bogor"))
        assertEquals("DKI Jakarta", WilayahIndonesia.provinsiDariKabupaten("Jakarta Selatan"))
    }

    @Test
    fun namaAmbiguTidakDipaksa() {
        assertNull(WilayahIndonesia.provinsiDariKabupaten("Banjar"))
        assertEquals("Jawa Barat", WilayahIndonesia.provinsiDariKabupaten("Kota Banjar"))
        assertEquals("Kalimantan Selatan", WilayahIndonesia.provinsiDariKabupaten("Kabupaten Banjar"))
    }

    @Test
    fun areaLamaDiparseTanpaDuplikat() {
        assertEquals(
            listOf("Kota Bogor", "Kota Depok"),
            WilayahIndonesia.areaJangkauan(" Kota Bogor, , kota depok ")
        )
    }
}
