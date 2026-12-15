package com.servistrack.app.data

import at.favre.lib.crypto.bcrypt.BCrypt
import com.servistrack.app.data.local.database.ServisTrackDatabase
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.data.repository.LayananServisRepository
import com.servistrack.app.domain.model.Role

/**
 * Akun demo bawaan: 3 teknisi (Dhiny, Rehan, Fabil) dan 1 pelanggan (user).
 * Dibuat sekali saat aplikasi pertama dijalankan, dilewati jika email sudah terdaftar.
 * Semua akun memakai kata sandi "123123".
 */
object AkunDefault {

    private const val PASSWORD = "123123"

    private data class Teknisi(
        val nama: String,
        val email: String,
        val telepon: String,
        val alamat: String,
        val kecamatan: String,
        val kategori: String,
        val pengalaman: String,
        val sertifikat: String,
        val deskripsi: String
    )

    private val daftarTeknisi = listOf(
        Teknisi(
            nama = "Dhiny anandhya rasti",
            email = "dhiny@gmail.com",
            telepon = "082174428061",
            alamat = "JL Simpang tigo sungai emas Saruaso",
            kecamatan = "Tanjung emas",
            kategori = "Smartphone",
            pengalaman = "2",
            sertifikat = "Sertifakt GDOC",
            deskripsi = "Melayani perbaiki berbagai merek smartphone Laptop berbagai series"
        ),
        Teknisi(
            nama = "Rehan Alfarizi",
            email = "rehan@gmail.com",
            telepon = "08123123123123",
            alamat = "JL jend sudirman 08",
            kecamatan = "Lima kaum",
            kategori = "Elektronik,AC,Kulkas,Mesin Cuci,Audio",
            pengalaman = "3",
            sertifikat = "-",
            deskripsi = "Menyediakan layanan perbaikan elektronik ac kipas dll"
        ),
        Teknisi(
            nama = "Fabil Ghani",
            email = "fabil@gmail.com",
            telepon = "08123123123",
            alamat = "jl jend budi otomo no 80",
            kecamatan = "Rambatan",
            kategori = "Wifi,Meneyawan Router",
            pengalaman = "1",
            sertifikat = "Cisco Sertifikat",
            deskripsi = "Menyediakan pemasangan Wifi Cepat 10000mps"
        )
    )

    suspend fun seed(db: ServisTrackDatabase) {
        val penggunaDao = db.penggunaDao()
        val now = System.currentTimeMillis()
        val passwordHash = BCrypt.withDefaults().hashToString(12, PASSWORD.toCharArray())
        val layananRepo = LayananServisRepository(db.layananServisDao())

        daftarTeknisi.forEach { teknisi ->
            if (penggunaDao.countByEmail(teknisi.email) > 0) return@forEach
            val id = penggunaDao.insert(
                Pengguna(
                    nama = teknisi.nama,
                    email = teknisi.email,
                    passwordHash = passwordHash,
                    nomorTelepon = teknisi.telepon,
                    nomorWhatsApp = teknisi.telepon,
                    role = Role.ADMIN,
                    createdAt = now,
                    kategoriKeahlian = teknisi.kategori,
                    pengalamanKerja = teknisi.pengalaman,
                    sertifikatKeahlian = teknisi.sertifikat,
                    areaJangkauan = "Sumatera Barat",
                    alamatToko = teknisi.alamat,
                    provinsi = "Sumatera Barat",
                    kab = "Kabupaten Tanah Datar",
                    kec = teknisi.kecamatan,
                    deskripsiToko = teknisi.deskripsi
                )
            )
            layananRepo.sinkronDariKategori(id, teknisi.kategori)
        }

        if (penggunaDao.countByEmail("user@gmail.com") == 0) {
            penggunaDao.insert(
                Pengguna(
                    nama = "user",
                    email = "user@gmail.com",
                    passwordHash = passwordHash,
                    nomorTelepon = "082174428061",
                    role = Role.PELANGGAN,
                    createdAt = now,
                    alamatToko = "JL Jend Sudirman no 97",
                    kab = "Tanah datar",
                    kec = "Lima kaum"
                )
            )
        }
    }
}
