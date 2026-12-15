package com.servistrack.app

import com.servistrack.app.domain.model.ServisStatus
import com.servistrack.app.data.local.entity.PesananServis
import com.servistrack.app.ui.home.FilterPesanan
import com.servistrack.app.ui.home.cocokFilterPesanan
import com.servistrack.app.ui.home.estimasiSelesai
import com.servistrack.app.ui.home.idPesanan
import com.servistrack.app.ui.home.sisaEstimasi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class PesananUiTest {

    private fun pesanan(tanggalPengajuan: Long, status: ServisStatus = ServisStatus.MENUNGGU) =
        PesananServis(
            penggunaId = 1,
            tempatServisId = 1,
            barangId = 1,
            deskripsiKerusakan = "Layar retak",
            status = status,
            tanggalPengajuan = tanggalPengajuan
        )

    private fun tanggal13Des2026(): Long {
        val c = Calendar.getInstance()
        c.set(2026, Calendar.DECEMBER, 13, 10, 0, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    @Test
    fun idPesananMengikutiFormatSrv() {
        val p = pesanan(tanggal13Des2026()).copy(id = 1)
        assertEquals("#SRV-20261213-01", idPesanan(p))
    }

    @Test
    fun filterStatusBerlangsungDanDibatalkan() {
        val menunggu = pesanan(tanggal13Des2026())
        val selesai = pesanan(tanggal13Des2026(), ServisStatus.SELESAI)
        val batalkan = pesanan(tanggal13Des2026(), ServisStatus.DIBATALKAN)

        assertTrue(cocokFilterPesanan(menunggu.status, FilterPesanan.BERLANGSUNG))
        assertFalse(cocokFilterPesanan(menunggu.status, FilterPesanan.SELESAI))
        assertFalse(cocokFilterPesanan(menunggu.status, FilterPesanan.DIBATALKAN))
        assertFalse(cocokFilterPesanan(selesai.status, FilterPesanan.BERLANGSUNG))
        assertTrue(cocokFilterPesanan(selesai.status, FilterPesanan.SELESAI))
        assertTrue(cocokFilterPesanan(batalkan.status, FilterPesanan.DIBATALKAN))
    }

    @Test
    fun estimasiSelesaiDefaultTambah24JamSetelahJadwal() {
        val p = pesanan(tanggal13Des2026())
        val estimasi = estimasiSelesai(p)
        assertEquals(tanggal13Des2026() + 24 * 60 * 60 * 1000L, estimasi)
    }

    @Test
    fun sisaEstimasiJikaSelesai() {
        val sekarang = System.currentTimeMillis()
        val estimasi = sekarang + 3 * 60 * 60 * 1000L
        assertEquals("± 3 jam lagi", sisaEstimasi(estimasi, sekarang))
    }
}
