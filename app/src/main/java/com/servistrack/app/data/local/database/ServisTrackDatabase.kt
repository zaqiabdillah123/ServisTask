package com.servistrack.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.migration.Migration
import com.servistrack.app.data.local.dao.BarangDao
import com.servistrack.app.data.local.dao.AlamatDao
import com.servistrack.app.data.local.dao.ChatDao
import com.servistrack.app.data.local.dao.LayananServisDao
import com.servistrack.app.data.local.dao.PembayaranDao
import com.servistrack.app.data.local.dao.PenggunaDao
import com.servistrack.app.data.local.dao.PesananServisDao
import com.servistrack.app.data.local.dao.RiwayatStatusDao
import com.servistrack.app.data.local.dao.TempatServisDao
import com.servistrack.app.data.local.dao.UlasanDao
import com.servistrack.app.data.local.entity.Alamat
import com.servistrack.app.data.local.entity.Barang
import com.servistrack.app.data.local.entity.ChatMessageEntity
import com.servistrack.app.data.local.entity.LayananServis
import com.servistrack.app.data.local.entity.Pembayaran
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.data.local.entity.PesananServis
import com.servistrack.app.data.local.entity.RiwayatStatus
import com.servistrack.app.data.local.entity.TempatServis
import com.servistrack.app.data.local.entity.Ulasan

@Database(
    entities = [
        Pengguna::class,
        TempatServis::class,
        Barang::class,
        PesananServis::class,
        RiwayatStatus::class,
        Pembayaran::class,
        LayananServis::class,
        Alamat::class,
        Ulasan::class,
        ChatMessageEntity::class
    ],
    version = 13,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class ServisTrackDatabase : RoomDatabase() {
    abstract fun penggunaDao(): PenggunaDao
    abstract fun tempatServisDao(): TempatServisDao
    abstract fun barangDao(): BarangDao
    abstract fun pesananServisDao(): PesananServisDao
    abstract fun riwayatStatusDao(): RiwayatStatusDao
    abstract fun pembayaranDao(): PembayaranDao
    abstract fun layananServisDao(): LayananServisDao
    abstract fun alamatDao(): AlamatDao
    abstract fun ulasanDao(): UlasanDao
    abstract fun chatDao(): ChatDao


    companion object {
        private const val DATABASE_NAME = "servistrack.db"

        @Volatile
        private var instance: ServisTrackDatabase? = null

        fun getInstance(context: Context): ServisTrackDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context.applicationContext).also { instance = it }
            }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pengguna ADD COLUMN aktif INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pengguna ADD COLUMN kab TEXT")
                db.execSQL("ALTER TABLE pengguna ADD COLUMN kec TEXT")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pengguna ADD COLUMN deskripsiToko TEXT")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS layanan_servis (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        teknisiId INTEGER NOT NULL,
                        namaLayanan TEXT NOT NULL,
                        deskripsi TEXT,
                        hargaEstimasi INTEGER NOT NULL DEFAULT 0,
                        aktif INTEGER NOT NULL DEFAULT 1,
                        createdAt INTEGER NOT NULL DEFAULT (strftime('%s', 'now') * 1000)
                    )
                """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_layanan_servis_teknisiId ON layanan_servis (teknisiId)")
            }
        }

        // Fix migration for users who already ran v4 with wrong schema
        // Always recreate layanan_servis table to match Room entity exactly
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS layanan_servis")
                db.execSQL(
                    """
                    CREATE TABLE layanan_servis (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        teknisiId INTEGER NOT NULL,
                        namaLayanan TEXT NOT NULL,
                        deskripsi TEXT,
                        hargaEstimasi INTEGER NOT NULL DEFAULT 0,
                        aktif INTEGER NOT NULL DEFAULT 1,
                        createdAt INTEGER NOT NULL
                    )
                """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_layanan_servis_teknisiId ON layanan_servis (teknisiId)")
            }
        }

        // v6: profil pelanggan lengkap (username, preferensi) + multi alamat
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pengguna ADD COLUMN namaPanggilan TEXT")
                db.execSQL("ALTER TABLE pengguna ADD COLUMN emailTerverifikasi INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE pengguna ADD COLUMN bahasa TEXT NOT NULL DEFAULT 'id'")
                db.execSQL("ALTER TABLE pengguna ADD COLUMN modeKoneksi TEXT NOT NULL DEFAULT 'lokal'")
                db.execSQL("ALTER TABLE pengguna ADD COLUMN notifikasiPush INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE pengguna ADD COLUMN notifikasiWhatsApp INTEGER NOT NULL DEFAULT 1")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS alamat (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        penggunaId INTEGER NOT NULL,
                        label TEXT NOT NULL,
                        jalan TEXT NOT NULL,
                        provinsi TEXT,
                        kota TEXT,
                        kecamatan TEXT,
                        kodePos TEXT,
                        latitude REAL,
                        longitude REAL,
                        catatan TEXT,
                        utama INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_alamat_penggunaId ON alamat (penggunaId)")
            }
        }

        // v7: provinsi domisili teknisi
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pengguna ADD COLUMN provinsi TEXT")
            }
        }

        // v8: metode layanan & jadwal booking pesanan
        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pesanan_servis ADD COLUMN metodeLayanan TEXT NOT NULL DEFAULT 'Drop-Off'")
                db.execSQL("ALTER TABLE pesanan_servis ADD COLUMN jadwalBooking INTEGER")
            }
        }

        // v9: alamat yang dipilih saat booking, supaya daftar dan detail memakai snapshot transaksi.
        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pesanan_servis ADD COLUMN alamatPengerjaan TEXT NOT NULL DEFAULT ''")
            }
        }

        // v10: estimasi siap dari teknisi, teknisi penanggung jawab, dan ulasan pelanggan.
        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pesanan_servis ADD COLUMN estimasiSiap INTEGER")
                db.execSQL("ALTER TABLE pesanan_servis ADD COLUMN teknisiId INTEGER")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_pesanan_servis_teknisiId ON pesanan_servis (teknisiId)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS ulasan (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        pesananId INTEGER NOT NULL,
                        teknisiId INTEGER NOT NULL,
                        pelangganId INTEGER NOT NULL,
                        rating INTEGER NOT NULL,
                        komentar TEXT,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(pesananId) REFERENCES pesanan_servis(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_ulasan_pesananId ON ulasan (pesananId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_ulasan_teknisiId ON ulasan (teknisiId)")
            }
        }

        // v11: chat internal pelanggan <-> teknisi.
        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS chat_messages (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        conversationId TEXT NOT NULL,
                        senderId INTEGER NOT NULL,
                        receiverId INTEGER NOT NULL,
                        senderRole TEXT NOT NULL,
                        messageText TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        isRead INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_chat_messages_conversationId ON chat_messages (conversationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_chat_messages_senderId ON chat_messages (senderId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_chat_messages_receiverId ON chat_messages (receiverId)")
            }
        }

        // v12: metode layanan pada tiap layanan servis teknisi.
        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE layanan_servis ADD COLUMN metodeLayanan TEXT NOT NULL DEFAULT 'On-Site & Drop-Off'")
            }
        }

        // v13: status online teknisi tersimpan di Room.
        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pengguna ADD COLUMN online INTEGER NOT NULL DEFAULT 1")
            }
        }

        private fun build(context: Context): ServisTrackDatabase =
            Room.databaseBuilder(context, ServisTrackDatabase::class.java, DATABASE_NAME)
                .addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5,
                    MIGRATION_5_6,
                    MIGRATION_6_7,
                    MIGRATION_7_8,
                    MIGRATION_8_9,
                    MIGRATION_9_10,
                    MIGRATION_10_11,
                    MIGRATION_11_12,
                    MIGRATION_12_13
                )
                // Jaring pengaman untuk skema yang tidak punya jalur migrasi; migrasi resmi di atas tetap dipakai lebih dulu.
                .fallbackToDestructiveMigration()
                .build()
    }
}
