package com.servistrack.app.ui.components

import android.content.Context
import org.json.JSONObject

/**
 * Dataset wilayah administratif Indonesia (38 provinsi, 514 kabupaten/kota,
 * 7.285 kecamatan) dari assets/wilayah_indonesia.json. Dimuat sekali lalu di-cache.
 */
object WilayahData {
    private var cache: Map<String, Map<String, List<String>>>? = null

    fun load(context: Context): Map<String, Map<String, List<String>>> {
        cache?.let { return it }
        val teks = context.assets.open("wilayah_indonesia.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(teks)
        val hasil = linkedMapOf<String, Map<String, List<String>>>()
        root.keys().forEach { provinsi ->
            val kabObj = root.getJSONObject(provinsi)
            val kabupaten = linkedMapOf<String, List<String>>()
            kabObj.keys().forEach { kab ->
                val arr = kabObj.getJSONArray(kab)
                kabupaten[kab] = List(arr.length()) { arr.getString(it) }
            }
            hasil[provinsi] = kabupaten
        }
        cache = hasil
        return hasil
    }

    fun provinsi(data: Map<String, Map<String, List<String>>>): List<String> = data.keys.toList()

    fun kabupaten(data: Map<String, Map<String, List<String>>>, provinsi: String): List<String> =
        data[provinsi].orEmpty().keys.toList()

    fun kecamatan(
        data: Map<String, Map<String, List<String>>>,
        provinsi: String,
        kabupaten: String
    ): List<String> = data[provinsi]?.get(kabupaten).orEmpty()
}
