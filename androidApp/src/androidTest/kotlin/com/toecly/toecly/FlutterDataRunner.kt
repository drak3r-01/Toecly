package com.toecly.toecly

import android.content.Context
import android.os.Bundle
import androidx.core.content.edit
import androidx.test.runner.AndroidJUnitRunner

/**
 * Leaves the data of the Flutter version (1.x) on the device. A runner does it because nothing of the app runs earlier:
 * a system event can start the app, which then reads its settings, before the first test.
 */
class FlutterDataRunner : AndroidJUnitRunner() {
    override fun onCreate(arguments: Bundle?) {
        targetContext.getSharedPreferences("FlutterSharedPreferences", Context.MODE_PRIVATE).edit(commit = true) {
            clear()
            putString("flutter.language", "fr")
            putString("flutter.reminder", """{"version":1,"data":{"enabled":true,"minutes":1140}}""")
            putString("flutter.answer_stats", """{"version":1,"data":{"part5":[180,148],"part6":[90,64],"part7":[140,90]}}""")
        }
        super.onCreate(arguments)
    }
}
