package com.toecly.desktop

import com.toecly.ui.platform.Platform
import java.io.File
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.LineEvent
import kotlin.concurrent.thread

class DesktopPlatform(private val sounds: File) : Platform {
    // Written in the packaged program by jpackage.
    override val versionName: String = System.getProperty("jpackage.app-version") ?: "dev"
    override val hasKeyboard = true

    // shortcut: no daily reminder, until Windows notifications work without an installed app.
    override val reminders = null

    override fun playAnswerSound(right: Boolean) {
        val file = sounds.resolve(if (right) "correct.wav" else "wrong.wav")
        // Opening an audio line can take a while, and fails on a computer without any output.
        thread(isDaemon = true) { val _ = runCatching { play(file) } }
    }

    private fun play(file: File) {
        val clip: Clip = AudioSystem.getClip()
        clip.addLineListener { if (it.type == LineEvent.Type.STOP) clip.close() }
        AudioSystem.getAudioInputStream(file).use(clip::open)
        clip.start()
    }
}
