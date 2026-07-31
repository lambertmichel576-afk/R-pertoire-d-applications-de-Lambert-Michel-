package com.example.photogallery

import android.content.Context
import android.net.Uri

// كلاس بسيط يخزّن قائمة روابط الصور محلياً باستخدام SharedPreferences
// حتى تبقى الصور موجودة حتى بعد إغلاق التطبيق وإعادة فتحه
class PhotoPrefsHelper(context: Context) {

    private val prefs = context.getSharedPreferences("photo_gallery_prefs", Context.MODE_PRIVATE)
    private val KEY_PHOTOS = "saved_photo_uris"

    fun savePhotos(uris: List<Uri>) {
        val joined = uris.joinToString(separator = "||") { it.toString() }
        prefs.edit().putString(KEY_PHOTOS, joined).apply()
    }

    fun loadPhotos(): List<Uri> {
        val saved = prefs.getString(KEY_PHOTOS, "") ?: ""
        if (saved.isEmpty()) return emptyList()
        return saved.split("||").filter { it.isNotBlank() }.map { Uri.parse(it) }
    }
}
