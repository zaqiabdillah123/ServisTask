package com.servistrack.app.ui.home

import android.content.Context
import android.content.Intent
import android.net.Uri

/** Buka chat WhatsApp dengan normalisasi nomor Indonesia (08xx / +62 / 62). */
fun openWhatsApp(context: Context, phoneNumber: String) {
    val digit = phoneNumber.filter { it.isDigit() }
    if (digit.isBlank()) return
    val nomor = when {
        digit.startsWith("62") -> digit
        digit.startsWith("0") -> "62" + digit.drop(1)
        else -> "62$digit"
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$nomor"))
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        // WhatsApp tidak terpasang
    }
}
