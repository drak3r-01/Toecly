package com.toecly.toecly

import android.app.Application
import com.toecly.core.ToeclyCore

class ToeclyApplication : Application() {
    /** One instance for the screens and the reminder, so both see the same progress. */
    val core by lazy { ToeclyCore(AssetContentSource(assets), PreferencesStore(this)) }
}
