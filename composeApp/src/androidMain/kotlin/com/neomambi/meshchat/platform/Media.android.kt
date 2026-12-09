// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.platform

import com.neomambi.freedom.mesh.platform.FileSystemAccess
import com.neomambi.freedom.mesh.platform.Logger

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Duration

private const val TAG = "AndroidMedia"

private class AndroidAudioRecorder(private val context: Context) : AudioRecorder {

    private val _isRecording = MutableStateFlow(false)
    override val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private var recorder: MediaRecorder? = null
    private var outputPath: String? = null
    private var startTimeMs: Long = 0L

    override suspend fun startRecording(outputPath: String, maxDuration: Duration) {
        if (_isRecording.value) {
            Logger.warn(TAG, "startRecording: already recording")
            return
        }
        ensureParentDir(outputPath)
        try {
            recorder = newRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(SAMPLE_RATE_HZ)
                setAudioChannels(1)
                setAudioEncodingBitRate(BIT_RATE_BPS)
                setMaxDuration(maxDuration.inWholeMilliseconds.toInt())
                setOutputFile(outputPath)
                prepare()
                start()
            }
            this.outputPath = outputPath
            this.startTimeMs = System.currentTimeMillis()
            _isRecording.value = true
        } catch (e: Throwable) {
            Logger.error(TAG, "startRecording failed", e)
            runCatching { recorder?.release() }
            recorder = null
            this.outputPath = null
            _isRecording.value = false
        }
    }

    override suspend fun stopRecording(): AudioCapture? {
        val r = recorder
        val path = outputPath
        if (r == null || path == null) return null
        return try {
            r.stop()
            r.release()
            val durationMs = (System.currentTimeMillis() - startTimeMs).coerceAtLeast(0L)
            val file = File(path)
            val size = if (file.exists()) file.length() else 0L
            AudioCapture(
                path = path,
                durationMs = durationMs,
                sizeBytes = size,
                mimeType = "audio/mp4",
                // M8.x.future: extraer waveform real con MediaExtractor + decoder PCM.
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
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        outputPath?.let { runCatching { File(it).delete() } }
        recorder = null
        outputPath = null
        _isRecording.value = false
    }

    private fun newRecorder(): MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()

    private fun ensureParentDir(path: String) {
        val file = File(path)
        file.parentFile?.let { if (!it.exists()) it.mkdirs() }
    }

    companion object {
        private const val SAMPLE_RATE_HZ = 16_000
        private const val BIT_RATE_BPS = 24_000
    }
}

private class AndroidAudioPlayer : AudioPlayer {

    private val _state = MutableStateFlow<AudioPlayerState>(AudioPlayerState.Idle)
    override val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    private var player: MediaPlayer? = null

    override suspend fun play(path: String) {
        stop()
        try {
            val mp = MediaPlayer().apply {
                setDataSource(path)
                setOnCompletionListener {
                    _state.value = AudioPlayerState.Idle
                }
                setOnErrorListener { _, what, extra ->
                    Logger.warn(TAG, "MediaPlayer error what=$what extra=$extra")
                    _state.value = AudioPlayerState.Idle
                    true
                }
                prepare()
                start()
            }
            player = mp
            _state.value = AudioPlayerState.Playing(
                positionMs = 0L,
                durationMs = mp.duration.toLong().coerceAtLeast(0L),
            )
        } catch (e: Throwable) {
            Logger.error(TAG, "play failed", e)
            stop()
        }
    }

    override suspend fun pause() {
        val mp = player ?: return
        runCatching { mp.pause() }
        val cur = _state.value
        if (cur is AudioPlayerState.Playing) {
            _state.value = AudioPlayerState.Paused(
                positionMs = mp.currentPosition.toLong(),
                durationMs = cur.durationMs,
            )
        }
    }

    override suspend fun resume() {
        val mp = player ?: return
        val cur = _state.value as? AudioPlayerState.Paused ?: return
        runCatching { mp.start() }
        _state.value = AudioPlayerState.Playing(
            positionMs = mp.currentPosition.toLong(),
            durationMs = cur.durationMs,
        )
    }

    override suspend fun seek(positionMs: Long) {
        player?.let { runCatching { it.seekTo(positionMs.toInt()) } }
    }

    override fun stop() {
        val mp = player
        player = null
        if (mp != null) {
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.release() }
        }
        _state.value = AudioPlayerState.Idle
    }
}

private class AndroidImageScaler : ImageScaler {

    override fun scaleJpeg(input: ByteArray, maxEdgePx: Int, quality: Int): ByteArray {
        if (input.isEmpty()) return input
        return try {
            // Paso 1: leer sólo dimensiones para calcular inSampleSize óptimo.
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(input, 0, input.size, boundsOpts)
            val origW = boundsOpts.outWidth
            val origH = boundsOpts.outHeight
            if (origW <= 0 || origH <= 0) return input

            var sample = 1
            while ((origW / sample > maxEdgePx * 2) || (origH / sample > maxEdgePx * 2)) sample *= 2

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = BitmapFactory.decodeByteArray(input, 0, input.size, decodeOpts) ?: return input

            // Paso 2: escala precisa al maxEdge manteniendo aspect ratio.
            val scaled = if (decoded.width > maxEdgePx || decoded.height > maxEdgePx) {
                val ratio = maxEdgePx.toFloat() / maxOf(decoded.width, decoded.height)
                val newW = (decoded.width * ratio).toInt().coerceAtLeast(1)
                val newH = (decoded.height * ratio).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, newW, newH, true).also {
                    if (it != decoded) decoded.recycle()
                }
            } else decoded

            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(1, 100), out)
            scaled.recycle()
            out.toByteArray()
        } catch (e: Throwable) {
            Logger.warn(TAG, "scaleJpeg failed: ${e.message}")
            input
        }
    }
}

private class AndroidFileSystemAccess(private val context: Context) : FileSystemAccess {
    override fun cacheDir(): String = context.cacheDir.absolutePath
    override fun documentsDir(): String = context.filesDir.absolutePath
    override fun read(path: String): ByteArray = File(path).readBytes()
    override fun write(path: String, bytes: ByteArray) {
        val file = File(path)
        file.parentFile?.let { if (!it.exists()) it.mkdirs() }
        file.writeBytes(bytes)
    }
    override fun delete(path: String) { File(path).delete() }
    override fun exists(path: String): Boolean = File(path).exists()
}

actual class MediaFactory {
    actual fun audioRecorder(): AudioRecorder = AndroidAudioRecorder(AndroidContextHolder.context)
    actual fun audioPlayer(): AudioPlayer = AndroidAudioPlayer()
    actual fun imageScaler(): ImageScaler = AndroidImageScaler()
    actual fun fileSystem(): FileSystemAccess = AndroidFileSystemAccess(AndroidContextHolder.context)
}
