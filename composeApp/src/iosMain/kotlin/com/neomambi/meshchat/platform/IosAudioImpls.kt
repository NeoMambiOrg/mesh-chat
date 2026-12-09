// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package com.neomambi.meshchat.platform

import com.neomambi.freedom.mesh.platform.Clock
import com.neomambi.freedom.mesh.platform.Logger

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioPlayerDelegateProtocol
import platform.AVFAudio.AVAudioQualityHigh
import platform.AVFAudio.AVAudioRecorder
import platform.AVFAudio.AVAudioRecorderDelegateProtocol
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayAndRecord
import platform.AVFAudio.AVEncoderAudioQualityKey
import platform.AVFAudio.AVFormatIDKey
import platform.AVFAudio.AVNumberOfChannelsKey
import platform.AVFAudio.AVSampleRateKey
import platform.AVFAudio.setActive
import platform.CoreAudioTypes.kAudioFormatMPEG4AAC
import platform.Foundation.NSError
import platform.Foundation.NSFileManager
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.darwin.NSObject
import kotlin.time.Duration

private const val TAG = "IosAudio"

/**
 * Implementación real iOS de [AudioRecorder] sobre `AVAudioRecorder`.
 *
 *  - Configura `AVAudioSession` con categoría `playAndRecord` para permitir
 *    grabación simultánea con BLE activo.
 *  - Output AAC 16 kHz mono (parámetros equivalentes al Android `MediaRecorder`).
 *  - Permiso de micrófono lo gestiona iOS automáticamente al primer uso —
 *    el callback de `AVAudioSession.requestRecordPermission` no se cablea
 *    en este nivel; falla con error de permisos si el usuario rechazó.
 */
class IosAudioRecorder : AudioRecorder {

    private val _isRecording = MutableStateFlow(false)
    override val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private var recorder: AVAudioRecorder? = null
    private var outputPath: String? = null
    private var startTimeMs: Long = 0L
    private val recorderDelegate = RecorderDelegate()

    override suspend fun startRecording(outputPath: String, maxDuration: Duration) {
        if (_isRecording.value) return
        try {
            // Crea el directorio padre antes de abrir AVAudioRecorder. Sin esto
            // el framework falla con `AudioFileObject.cpp:53 CreateDataFile failed`
            // y la grabación queda silenciosamente en estado inválido.
            ensureParentDir(outputPath)

            // Activar AVAudioSession en modo playAndRecord.
            val session = AVAudioSession.sharedInstance()
            session.setCategory(AVAudioSessionCategoryPlayAndRecord, error = null)
            session.setActive(true, error = null)

            // K/N auto-boxes Long/Double/Int en NSNumber al pasarlos por Map<Any?, *>.
            val settings: Map<Any?, *> = mapOf<Any?, Any>(
                AVFormatIDKey to kAudioFormatMPEG4AAC.toLong(),
                AVSampleRateKey to 16_000.0,
                AVNumberOfChannelsKey to 1L,
                AVEncoderAudioQualityKey to AVAudioQualityHigh.toLong(),
            )
            val url = NSURL.fileURLWithPath(outputPath)
            val rec = AVAudioRecorder(uRL = url, settings = settings, error = null)
            rec.delegate = recorderDelegate
            rec.prepareToRecord()
            rec.recordForDuration(maxDuration.inWholeMilliseconds / 1000.0)
            recorder = rec
            this.outputPath = outputPath
            this.startTimeMs = Clock.nowMillis()
            _isRecording.value = true
        } catch (e: Throwable) {
            Logger.error(TAG, "startRecording failed", e)
            stopInternal(deleteFile = true)
        }
    }

    private fun ensureParentDir(path: String) {
        val lastSlash = path.lastIndexOf('/')
        if (lastSlash <= 0) return
        val parent = path.substring(0, lastSlash)
        NSFileManager.defaultManager.createDirectoryAtPath(
            parent,
            withIntermediateDirectories = true,
            attributes = null,
            error = null,
        )
    }

    override suspend fun stopRecording(): AudioCapture? {
        val rec = recorder
        val path = outputPath
        if (rec == null || path == null) return null
        return try {
            rec.stop()
            val nowMs = Clock.nowMillis()
            val durationMs = (nowMs - startTimeMs).coerceAtLeast(0L)
            val attrs = NSFileManager.defaultManager.attributesOfItemAtPath(path, null)
            val size = (attrs?.get("NSFileSize") as? NSNumber)?.longLongValue ?: 0L
            AudioCapture(
                path = path,
                durationMs = durationMs,
                sizeBytes = size,
                mimeType = "audio/mp4",
                waveform = ByteArray(120),
            )
        } catch (e: Throwable) {
            Logger.warn(TAG, "stopRecording threw ${e.message}")
            null
        } finally {
            recorder = null
            outputPath = null
            _isRecording.value = false
        }
    }

    override suspend fun cancelRecording() {
        recorder?.stop()
        outputPath?.let { NSFileManager.defaultManager.removeItemAtPath(it, null) }
        stopInternal(deleteFile = true)
    }

    private fun stopInternal(deleteFile: Boolean) {
        recorder = null
        if (deleteFile) outputPath?.let { NSFileManager.defaultManager.removeItemAtPath(it, null) }
        outputPath = null
        _isRecording.value = false
    }

    private inner class RecorderDelegate : NSObject(), AVAudioRecorderDelegateProtocol {
        @ObjCSignatureOverride
        override fun audioRecorderDidFinishRecording(recorder: AVAudioRecorder, successfully: Boolean) {
            _isRecording.value = false
        }

        @ObjCSignatureOverride
        override fun audioRecorderEncodeErrorDidOccur(recorder: AVAudioRecorder, error: NSError?) {
            Logger.warn(TAG, "audioRecorderEncodeError: ${error?.localizedDescription}")
            _isRecording.value = false
        }
    }
}

/**
 * Implementación real iOS de [AudioPlayer] sobre `AVAudioPlayer`.
 */
class IosAudioPlayer : AudioPlayer {

    private val _state = MutableStateFlow<AudioPlayerState>(AudioPlayerState.Idle)
    override val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    private var player: AVAudioPlayer? = null
    private val playerDelegate = PlayerDelegate()

    override suspend fun play(path: String) {
        stop()
        try {
            val session = AVAudioSession.sharedInstance()
            session.setCategory(AVAudioSessionCategoryPlayAndRecord, error = null)
            session.setActive(true, error = null)
            val url = NSURL.fileURLWithPath(path)
            val p = AVAudioPlayer(contentsOfURL = url, error = null)
            p.delegate = playerDelegate
            p.prepareToPlay()
            p.play()
            player = p
            val durationMs = (p.duration * 1000.0).toLong()
            _state.value = AudioPlayerState.Playing(positionMs = 0L, durationMs = durationMs)
        } catch (e: Throwable) {
            Logger.error(TAG, "play failed", e)
            _state.value = AudioPlayerState.Idle
        }
    }

    override suspend fun pause() {
        val p = player ?: return
        p.pause()
        val cur = _state.value
        if (cur is AudioPlayerState.Playing) {
            _state.value = AudioPlayerState.Paused(
                positionMs = (p.currentTime * 1000.0).toLong(),
                durationMs = cur.durationMs,
            )
        }
    }

    override suspend fun resume() {
        val p = player ?: return
        val cur = _state.value as? AudioPlayerState.Paused ?: return
        p.play()
        _state.value = AudioPlayerState.Playing(
            positionMs = (p.currentTime * 1000.0).toLong(),
            durationMs = cur.durationMs,
        )
    }

    override suspend fun seek(positionMs: Long) {
        player?.let { it.setCurrentTime(positionMs / 1000.0) }
    }

    override fun stop() {
        val p = player
        player = null
        p?.stop()
        _state.value = AudioPlayerState.Idle
    }

    private inner class PlayerDelegate : NSObject(), AVAudioPlayerDelegateProtocol {
        @ObjCSignatureOverride
        override fun audioPlayerDidFinishPlaying(player: AVAudioPlayer, successfully: Boolean) {
            _state.value = AudioPlayerState.Idle
        }

        @ObjCSignatureOverride
        override fun audioPlayerDecodeErrorDidOccur(player: AVAudioPlayer, error: NSError?) {
            Logger.warn(TAG, "audioPlayerDecodeError: ${error?.localizedDescription}")
            _state.value = AudioPlayerState.Idle
        }
    }
}
