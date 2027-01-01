package com.jommalay.learning.services.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.jommalay.learning.R

enum class SoundEffect { RIGHT, WRONG, FINISHED }

/** Short sounds for right and wrong answers. They follow the media volume. */
class SoundEffects(context: Context) {

    private val pool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private val sounds = mapOf(
        SoundEffect.RIGHT to pool.load(context, R.raw.sound_right, 1),
        SoundEffect.WRONG to pool.load(context, R.raw.sound_wrong, 1),
        SoundEffect.FINISHED to pool.load(context, R.raw.sound_finished, 1),
    )

    fun play(effect: SoundEffect) {
        pool.play(sounds.getValue(effect), VOLUME, VOLUME, 1, 0, 1f)
    }

    private companion object {
        const val VOLUME = 0.6f
    }
}
