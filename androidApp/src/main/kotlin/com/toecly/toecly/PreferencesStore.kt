package com.toecly.toecly

import android.content.Context
import androidx.core.content.edit
import com.toecly.core.storage.LocalStore

/** The preferences file and keys of the Flutter app (1.x), so an update keeps all the progress. */
class PreferencesStore(context: Context) : LocalStore {
    private val preferences = context.getSharedPreferences("FlutterSharedPreferences", Context.MODE_PRIVATE)

    override fun read(key: String): String? = preferences.all["flutter.$key"] as? String

    override fun write(key: String, value: String) = preferences.edit { putString("flutter.$key", value) }
}
