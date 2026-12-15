package com.servistrack.app.data.local.database

import androidx.room.TypeConverter
import com.servistrack.app.domain.model.MetodePembayaran
import com.servistrack.app.domain.model.Role
import com.servistrack.app.domain.model.ServisStatus
import com.servistrack.app.domain.model.StatusPembayaran

class Converters {
    @TypeConverter
    fun roleToString(value: Role): String = value.name

    @TypeConverter
    fun stringToRole(value: String): Role = Role.valueOf(value)

    @TypeConverter
    fun statusToString(value: ServisStatus): String = value.name

    @TypeConverter
    fun stringToStatus(value: String): ServisStatus = ServisStatus.valueOf(value)

    @TypeConverter
    fun metodeToString(value: MetodePembayaran): String = value.name

    @TypeConverter
    fun stringToMetode(value: String): MetodePembayaran = MetodePembayaran.valueOf(value)

    @TypeConverter
    fun statusPembayaranToString(value: StatusPembayaran): String = value.name

    @TypeConverter
    fun stringToStatusPembayaran(value: String): StatusPembayaran = StatusPembayaran.valueOf(value)
}
