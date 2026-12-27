package com.toecly.toecly

import android.content.res.AssetManager
import android.media.AudioAttributes
import android.media.SoundPool

/** The two short sounds played after an answer. They follow the ringer volume, so silent mode mutes them. */
class AnswerSounds(assets: AssetManager) {
    private val pool = SoundPool.Builder()
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).build())
        .build()
    private val right = assets.openFd("sounds/correct.wav").use { pool.load(it, 1) }
    private val wrong = assets.openFd("sounds/wrong.wav").use { pool.load(it, 1) }

    fun play(isRight: Boolean) {
        pool.play(if (isRight) right else wrong, 1f, 1f, 1, 0, 1f)
    }

    fun release() = pool.release()
}
