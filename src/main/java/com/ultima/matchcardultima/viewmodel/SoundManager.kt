package com.ultima.matchcardultima.viewmodel

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.ultima.matchcardultima.R

enum class SoundEffect {
    FLIP,
    MATCH,
    MISS,
    HATRIC,
    COMPLETE,
    PURCHASE,
    SHIELD,
    VIEW,
    HINT
}

class SoundManager(context: Context) {

    private val appContext = context.applicationContext

    private var sfxEnabled: Boolean = true
    private var musicEnabled: Boolean = true
    private var allowMusicInCurrentContext: Boolean = true
    private var isInBackground: Boolean = false

    private val soundPool: SoundPool
    private val soundMap = mutableMapOf<SoundEffect, Int>()
    private var loadedSounds = 0
    private var isSoundPoolReady = false

    private var musicPlayer: MediaPlayer? = null

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()

        soundPool.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) {
                loadedSounds++
                if (loadedSounds >= soundMap.size) {
                    isSoundPoolReady = true
                }
            }
        }

        registerSound(SoundEffect.FLIP, R.raw.sfx_flip)
        registerSound(SoundEffect.MATCH, R.raw.sfx_match)
        registerSound(SoundEffect.MISS, R.raw.sfx_miss)
        registerSound(SoundEffect.HATRIC, R.raw.sfx_hatric)
        registerSound(SoundEffect.COMPLETE, R.raw.sfx_complete)
        registerSound(SoundEffect.PURCHASE, R.raw.sfx_purchase)
        registerSound(SoundEffect.SHIELD, R.raw.sfx_shield)
        registerSound(SoundEffect.VIEW, R.raw.sfx_view)
        registerSound(SoundEffect.HINT, R.raw.sfx_hint)
    }

    private fun registerSound(effect: SoundEffect, resId: Int) {
        soundMap[effect] = soundPool.load(appContext, resId, 1)
    }

    fun updateSettings(soundEffectsOn: Boolean, backgroundMusicOn: Boolean) {
        sfxEnabled = soundEffectsOn
        musicEnabled = backgroundMusicOn
        syncMusicPlayback()
    }

    fun setGameplayMusicActive(inGameplay: Boolean) {
        allowMusicInCurrentContext = !inGameplay
        syncMusicPlayback()
    }

    fun onAppBackground() {
        isInBackground = true
        pauseMusic()
    }

    fun onAppForeground() {
        isInBackground = false
        syncMusicPlayback()
    }

    private fun syncMusicPlayback() {
        if (isInBackground || !musicEnabled || !allowMusicInCurrentContext) {
            pauseMusic()
        } else {
            startOrResumeMusic()
        }
    }

    fun playSfx(effect: SoundEffect) {
        if (isInBackground || !sfxEnabled || !isSoundPoolReady) return
        val soundId = soundMap[effect] ?: return
        soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
    }

    fun startOrResumeMusic() {
        if (isInBackground || !musicEnabled || !allowMusicInCurrentContext) return

        if (musicPlayer == null) {
            musicPlayer = MediaPlayer.create(appContext, R.raw.bgm_ultima)?.apply {
                isLooping = true
                setVolume(0.45f, 0.45f)
            }
        }

        musicPlayer?.let { player ->
            if (!player.isPlaying) {
                player.start()
            }
        }
    }

    fun pauseMusic() {
        musicPlayer?.let { player ->
            try {
                if (player.isPlaying) {
                    player.pause()
                }
            } catch (_: IllegalStateException) {
                // Ignore if already paused or released
            }
        }
    }

    fun release() {
        isInBackground = true
        try {
            musicPlayer?.stop()
        } catch (_: IllegalStateException) {
            // Ignore
        }
        musicPlayer?.release()
        musicPlayer = null
        soundPool.release()
    }
}