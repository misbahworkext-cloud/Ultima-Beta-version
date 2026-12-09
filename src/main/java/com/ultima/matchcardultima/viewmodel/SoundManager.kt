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
    HINT,
    LOSE
}

object SoundManager {

    private var initialized = false
    private lateinit var appContext: Context

    private var sfxEnabled: Boolean = true
    private var musicEnabled: Boolean = true
    private var allowMusicInCurrentContext: Boolean = true
    private var isInBackground: Boolean = false
    private var sfxVolume: Float = 1f
    private var musicVolume: Float = 0.45f

    private var soundPool: SoundPool? = null
    private val soundMap = mutableMapOf<SoundEffect, Int>()
    private var loadedSounds = 0
    private var isSoundPoolReady = false
    private var musicPlayer: MediaPlayer? = null

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        appContext = context.applicationContext

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val pool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()

        pool.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) {
                loadedSounds++
                if (loadedSounds >= soundMap.size) {
                    isSoundPoolReady = true
                }
            }
        }

        soundPool = pool
        registerSound(SoundEffect.FLIP, R.raw.sfx_flip)
        registerSound(SoundEffect.MATCH, R.raw.sfx_match)
        registerSound(SoundEffect.MISS, R.raw.sfx_miss)
        registerSound(SoundEffect.HATRIC, R.raw.sfx_hatric)
        registerSound(SoundEffect.COMPLETE, R.raw.sfx_complete)
        registerSound(SoundEffect.PURCHASE, R.raw.sfx_purchase)
        registerSound(SoundEffect.SHIELD, R.raw.sfx_shield)
        registerSound(SoundEffect.VIEW, R.raw.sfx_view)
        registerSound(SoundEffect.HINT, R.raw.sfx_hint)
        registerSound(SoundEffect.LOSE, R.raw.sfx_miss)
    }

    private fun registerSound(effect: SoundEffect, resId: Int) {
        val id = soundPool?.load(appContext, resId, 1)
        if (id != null) {
            soundMap[effect] = id
        }
    }

    fun updateSettings(soundEffectsOn: Boolean, backgroundMusicOn: Boolean) {
        sfxEnabled = soundEffectsOn
        musicEnabled = backgroundMusicOn
        syncMusicPlayback()
    }

    fun updateVolumes(newSfxVolume: Float, newMusicVolume: Float) {
        sfxVolume = newSfxVolume.coerceIn(0f, 1f)
        musicVolume = newMusicVolume.coerceIn(0f, 1f)
        musicPlayer?.setVolume(musicVolume, musicVolume)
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
        soundPool?.play(soundId, sfxVolume, sfxVolume, 1, 0, 1f)
    }

    fun startOrResumeMusic() {
        if (isInBackground || !musicEnabled || !allowMusicInCurrentContext) return

        if (musicPlayer == null) {
            musicPlayer = MediaPlayer.create(appContext, R.raw.bgm_ultima)?.apply {
                isLooping = true
                setVolume(musicVolume, musicVolume)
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
            }
        }
    }

    fun release() {
        isInBackground = true
        try {
            musicPlayer?.stop()
        } catch (_: IllegalStateException) {
        }
        musicPlayer?.release()
        musicPlayer = null
        soundPool?.release()
        soundPool = null
        soundMap.clear()
        loadedSounds = 0
        isSoundPoolReady = false
        initialized = false
    }
}
