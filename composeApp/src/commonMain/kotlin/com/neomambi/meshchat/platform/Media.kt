// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.platform

import com.neomambi.freedom.mesh.platform.FileSystemAccess

import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration

data class AudioCapture(
    val path: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val mimeType: String,
    val waveform: ByteArray,
)

interface AudioRecorder {
    val isRecording: StateFlow<Boolean>
    suspend fun startRecording(outputPath: String, maxDuration: Duration = MAX_DURATION_DEFAULT)
    suspend fun stopRecording(): AudioCapture?
    suspend fun cancelRecording()

    companion object {
        val MAX_DURATION_DEFAULT: Duration = kotlin.time.Duration.parse("PT2M")
    }
}

sealed class AudioPlayerState {
    data object Idle : AudioPlayerState()
    data class Playing(val positionMs: Long, val durationMs: Long) : AudioPlayerState()
    data class Paused(val positionMs: Long, val durationMs: Long) : AudioPlayerState()
}

interface AudioPlayer {
    val state: StateFlow<AudioPlayerState>
    suspend fun play(path: String)
    suspend fun pause()
    suspend fun resume()
    suspend fun seek(positionMs: Long)
    fun stop()
}

interface ImageScaler {
    fun scaleJpeg(input: ByteArray, maxEdgePx: Int = 512, quality: Int = 75): ByteArray
}

expect class MediaFactory() {
    fun audioRecorder(): AudioRecorder
    fun audioPlayer(): AudioPlayer
    fun imageScaler(): ImageScaler
    fun fileSystem(): FileSystemAccess
}
