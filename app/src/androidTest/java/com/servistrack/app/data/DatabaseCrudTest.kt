package com.servistrack.app.data

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.servistrack.app.data.local.database.ServisTrackDatabase
import com.servistrack.app.data.local.entity.Barang
import com.servistrack.app.data.local.entity.Pembayaran
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.data.local.entity.TempatServis
import com.servistrack.app.data.repository.PesananRepository
import com.servistrack.app.domain.model.MetodePembayaran
import com.servistrack.app.domain.model.Role
import com.servistrack.app.domain.model.ServisStatus
import com.servistrack.app.domain.model.StatusPembayaran
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseCrudTest {

    private lateinit var database: ServisTrackDatabase
    private lateinit var pesananRepository: PesananRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ServisTrackDatabase::class.java
        ).build()
        pesananRepository = PesananRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun pengguna(email: String = "budi@example.com") = Pengguna(
        nama = "Budi Santoso",
        email = email,
        passwordHash = "hash-uji",
        nomorTelepon = "081234567890",
        role = Role.PELANGGAN,
        createdAt = 1_700_000_000_000
    )

    private fun tempatServis() = TempatServis(
        namaTempat = "Servis Center Melati",
        alamat = "Jl. Melati No. 12",
        deskripsi = "Servis smartphone",
        nomorTelepon = "021-5550123"
    )

    private fun barang() = Barang(
        namaBarang = "Ponsel",
        merek = "Samsung",
        model = "Galaxy A52",
        kategori = "Smartphone"
    )

    private suspend fun simpanPengguna(): Pengguna {
        val dao = database.penggunaDao()
        val id = dao.insert(pengguna())
        return dao.findById(id)!!
    }

    private suspend fun buatPesanan(pengguna: Pengguna): Long {
        val tempatId = database.tempatServisDao().insert(tempatServis())
        return pesananRepository.buatPengajuan(
            pengguna = pengguna,
            tempatServisId = tempatId,
            barang = barang(),
            deskripsiKerusakan = "Layar retak dan sentuhan tidak responsif",
            fotoPath = null
        )
    }

    @Test
    fun penggunaCrudBerjalan() = runBlocking {
        val dao = database.penggunaDao()
        val id = dao.insert(pengguna())

        assertEquals(1, dao.countByEmail("budi@example.com"))
        assertEquals("Budi Santoso", dao.findByEmail("budi@example.com")!!.nama)

        dao.update(dao.findById(id)!!.copy(nama = "Budi Santoso Putra"))
        assertEquals("Budi Santoso Putra", dao.findById(id)!!.nama)

        assertEquals(1, dao.delete(dao.findById(id)!!))
        assertNull(dao.findById(id))
    }

    @Test
    fun emailGandaDitolakIndeksUnik() {
        runBlocking { database.penggunaDao().insert(pengguna()) }
        assertThrows(SQLiteConstraintException::class.java) {
            runBlocking { database.penggunaDao().insert(pengguna()) }
        }
    }

    @Test
    fun pengajuanServisMenyimpanBarangDanRiwayatDalamSatuTransaksi() = runBlocking {
        val pengguna = simpanPengguna()
        val pesananId = buatPesanan(pengguna)

        val detail = pesananRepository.detail(pesananId)!!
        assertEquals(ServisStatus.MENUNGGU, detail.pesanan.status)
        assertEquals("Budi Santoso", detail.pengguna.nama)
        assertEquals("Servis Center Melati", detail.tempatServis.namaTempat)
        assertEquals("Galaxy A52", detail.barang.model)
        assertEquals(1, detail.riwayatStatus.size)
        assertEquals(ServisStatus.MENUNGGU, detail.riwayatStatus.first().status)
        assertNull(detail.pesanan.estimasiBiaya)
    }

    @Test
    fun deskripsiKerusakanKosongDitolak() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                val pengguna = simpanPengguna()
                val tempatId = database.tempatServisDao().insert(tempatServis())
                pesananRepository.buatPengajuan(
                    pengguna = pengguna,
                    tempatServisId = tempatId,
                    barang = barang(),
                    deskripsiKerusakan = "   ",
                    fotoPath = null
                )
            }
        }
    }

    @Test
    fun perubahanStatusTercatatDanSelesaiMengisiTanggalSelesai() = runBlocking {
        val pengguna = simpanPengguna()
        val pesananId = buatPesanan(pengguna)

        assertTrue(
            pesananRepository.ubahStatus(
                pesananId = pesananId,
                statusBaru = ServisStatus.DIPERIKSA,
                keterangan = "Barang diterima teknisi",
                diubahOleh = "Teknisi Andi"
            )
        )
        assertTrue(
            pesananRepository.ubahStatus(
                pesananId = pesananId,
                statusBaru = ServisStatus.SELESAI,
                keterangan = "Perbaikan selesai",
                diubahOleh = "Teknisi Andi"
            )
        )

        val detail = pesananRepository.detail(pesananId)!!
        assertEquals(ServisStatus.SELESAI, detail.pesanan.status)
        assertNotNull(detail.pesanan.tanggalSelesai)
        assertEquals(3, detail.riwayatStatus.size)
        assertEquals(
            listOf(ServisStatus.MENUNGGU, ServisStatus.DIPERIKSA, ServisStatus.SELESAI),
            detail.riwayatStatus.sortedBy { it.id }.map { it.status }
        )
    }

    @Test
    fun perubahanStatusPesananTidakAdaMengembalikanFalse() = runBlocking {
        assertFalse(
            pesananRepository.ubahStatus(
                pesananId = 999,
                statusBaru = ServisStatus.DIPERIKSA,
                keterangan = "Tidak ada",
                diubahOleh = "Admin"
            )
        )
    }

    @Test
    fun pembayaranCrudBerjalan() = runBlocking {
        val pengguna = simpanPengguna()
        val pesananId = buatPesanan(pengguna)
        val dao = database.pembayaranDao()

        val id = dao.insert(
            Pembayaran(
                pesananId = pesananId,
                jumlah = 350_000,
                metodePembayaran = MetodePembayaran.TUNAI
            )
        )
        val pembayaran = dao.findByPesanan(pesananId)!!
        assertEquals(350_000, pembayaran.jumlah)
        assertEquals(MetodePembayaran.TUNAI, pembayaran.metodePembayaran)

        dao.update(pembayaran.copy(statusPembayaran = StatusPembayaran.LUNAS))
        assertEquals(
            StatusPembayaran.LUNAS,
            dao.findByPesanan(pesananId)!!.statusPembayaran
        )
        assertTrue(id > 0)
    }

    @Test
    fun penggunaDenganPesananTidakBisaDihapus(): Unit = runBlocking {
        val pengguna = simpanPengguna()
        buatPesanan(pengguna)

        assertThrows(SQLiteConstraintException::class.java) {
            runBlocking { database.penggunaDao().delete(pengguna) }
        }
    }

    @Test
    fun riwayatStatusIkutTerhapusSaatPesananDihapus() = runBlocking {
        val pengguna = simpanPengguna()
        val pesananId = buatPesanan(pengguna)
        val pesanan = database.pesananServisDao().findById(pesananId)!!

        database.pesananServisDao().delete(pesanan)

        assertEquals(0, database.riwayatStatusDao().findByPesanan(pesananId).size)
    }
}
