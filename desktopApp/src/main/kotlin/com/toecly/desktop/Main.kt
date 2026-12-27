package com.toecly.desktop

import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.toecly.core.ToeclyCore
import com.toecly.core.content.FolderContentSource
import com.toecly.ui.app.ToeclyApp
import java.awt.Dimension
import java.io.File
import java.io.RandomAccessFile
import javax.imageio.ImageIO
import kotlin.system.exitProcess

fun main() {
    val data = dataFolder().apply { mkdirs() }
    // A second window would write its own, older progress over the first one's.
    val lock = RandomAccessFile(data.resolve("toecly.lock"), "rw").channel
    if (lock.tryLock() == null) exitProcess(0)

    val assets = File(System.getProperty("compose.application.resources.dir"), "assets")
    val store = JsonFileStore(data.resolve("shared_preferences.json"))
    val core = ToeclyCore(FolderContentSource(assets), store)
    val platform = DesktopPlatform(assets.resolve("sounds"))
    // Also covers a Windows shutdown, which does not close the window first.
    Runtime.getRuntime().addShutdownHook(Thread(store::save))

    application {
        val state = rememberWindowState(size = DpSize(1280.dp, 800.dp), position = WindowPosition.Aligned(Alignment.Center))
        Window(::exitApplication, state, title = "Toecly") {
            remember {
                window.minimumSize = Dimension(480, 600)
                window.iconImage = ImageIO.read(JsonFileStore::class.java.getResource("/toecly.png"))
            }
            ToeclyApp(core, platform)
        }
    }
}

/** The folder of the Flutter app (1.x) on Windows, so an update keeps all the progress. */
private fun dataFolder(): File {
    val appData = System.getenv("APPDATA")
    return if (appData != null) File(appData, "Toecly/Toecly") else File(System.getProperty("user.home"), ".local/share/toecly")
}
