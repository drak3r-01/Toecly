package com.toecly.desktop

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class JsonFileStoreTest {
    private val folder = createTempDirectory().toFile()
    private val file = File(folder, "Toecly/shared_preferences.json")

    @AfterTest
    fun clean() {
        folder.deleteRecursively()
    }

    private fun writeFile(text: String) {
        file.parentFile.mkdirs()
        file.writeText(text)
    }

    @Test
    fun `reads what the Flutter app saved and keeps what it does not know`() {
        writeFile("""{"flutter.daily_goal":"20","flutter.theme_mode":"dark","other":3}""")
        val store = JsonFileStore(file)
        assertEquals("20", store.read("daily_goal"))
        store.write("daily_goal", "30")
        assertTrue(store.save())
        assertEquals("""{"flutter.daily_goal":"30","flutter.theme_mode":"dark","other":3}""", file.readText())
    }

    @Test
    fun `saves by itself soon after a change`() {
        JsonFileStore(file).write("language", "fr")
        repeat(100) { if (!file.exists()) Thread.sleep(50) }
        assertEquals("fr", JsonFileStore(file).read("language"))
    }

    @Test
    fun `an unreadable file is set aside, not lost`() {
        writeFile("{\"flutter.daily")
        val store = JsonFileStore(file)
        assertNull(store.read("daily_goal"))
        store.write("daily_goal", "10")
        store.save()
        assertEquals("{\"flutter.daily", file.resolveSibling("shared_preferences.json.unreadable").readText())
    }
}
