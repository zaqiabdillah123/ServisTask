package com.servistrack.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

/**
 * Foto profil disimpan sebagai file di filesDir/profile_images, bukan URI mentah,
 * supaya tetap bisa dibuka setelah aplikasi dijalankan ulang.
 */
object FotoProfil {
    private fun folder(context: Context): File =
        File(context.filesDir, "profile_images").apply { mkdirs() }

    fun simpan(context: Context, uri: Uri): String? = try {
        val tujuan = File(folder(context), "foto_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            tujuan.outputStream().use { output -> input.copyTo(output) }
        }
        if (tujuan.exists() && tujuan.length() > 0) tujuan.absolutePath else null
    } catch (_: Exception) {
        null
    }

    fun hapus(path: String?) {
        try {
            path?.let { File(it).takeIf(File::exists)?.delete() }
        } catch (_: Exception) {
        }
    }

    fun bitmap(path: String?): Bitmap? = try {
        val file = path?.let { File(it) }
        if (file != null && file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
    } catch (_: Exception) {
        null
    }
}

fun inisialNama(nama: String?): String =
    nama.orEmpty().trim().split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

/** Avatar foto profil dengan fallback ikon/inisial bila file tidak ada. */
@Composable
fun AvatarFoto(
    path: String?,
    nama: String?,
    size: Dp = 48.dp,
    shape: Shape = CircleShape,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(path) { FotoProfil.bitmap(path) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = nama,
            contentScale = ContentScale.Crop,
            modifier = modifier.size(size).clip(shape)
        )
    } else {
        Box(
            modifier = modifier.size(size).background(Color(0xFFE2E8F0), shape),
            contentAlignment = Alignment.Center
        ) {
            if (nama.isNullOrBlank()) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF64748B))
            } else {
                Text(
                    inisialNama(nama),
                    color = Color(0xFF475569),
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value / 2.6f).sp
                )
            }
        }
    }
}
