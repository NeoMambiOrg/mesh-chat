// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

@file:OptIn(ExperimentalForeignApi::class)

package com.neomambi.meshchat.platform

import com.neomambi.freedom.mesh.platform.FileSystemAccess

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSData
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.writeToURL
import platform.UIKit.UIGraphicsBeginImageContextWithOptions
import platform.UIKit.UIGraphicsEndImageContext
import platform.UIKit.UIGraphicsGetImageFromCurrentImageContext
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.darwin.NSUInteger
import platform.posix.memcpy
import kotlin.time.Duration

private class StubAudioRecorder : AudioRecorder {
    private val _recording = MutableStateFlow(false)
    override val isRecording: StateFlow<Boolean> = _recording.asStateFlow()
    override suspend fun startRecording(outputPath: String, maxDuration: Duration) { _recording.value = true }
    override suspend fun stopRecording(): AudioCapture? { _recording.value = false; return null }
    override suspend fun cancelRecording() { _recording.value = false }
}

private class StubAudioPlayer : AudioPlayer {
    private val _state = MutableStateFlow<AudioPlayerState>(AudioPlayerState.Idle)
    override val state: StateFlow<AudioPlayerState> = _state.asStateFlow()
    override suspend fun play(path: String) {}
    override suspend fun pause() {}
    override suspend fun resume() {}
    override suspend fun seek(positionMs: Long) {}
    override fun stop() { _state.value = AudioPlayerState.Idle }
}

private class IosImageScaler : ImageScaler {

    override fun scaleJpeg(input: ByteArray, maxEdgePx: Int, quality: Int): ByteArray {
        if (input.isEmpty()) return input
        val nsData = byteArrayToNSData(input) ?: return input
        val image = UIImage.imageWithData(nsData) ?: return input
        val (origW, origH) = image.size.useContents { width to height }
        if (origW <= 0.0 || origH <= 0.0) return input

        val maxEdge = maxEdgePx.toDouble()
        val ratio = minOf(maxEdge / origW, maxEdge / origH, 1.0)
        val newW = (origW * ratio).coerceAtLeast(1.0)
        val newH = (origH * ratio).coerceAtLeast(1.0)

        UIGraphicsBeginImageContextWithOptions(CGSizeMake(newW, newH), opaque = false, scale = 1.0)
        try {
            image.drawInRect(CGRectMake(0.0, 0.0, newW, newH))
            val scaled = UIGraphicsGetImageFromCurrentImageContext() ?: return input
            val jpegData = UIImageJPEGRepresentation(scaled, quality.coerceIn(1, 100) / 100.0) ?: return input
            return nsDataToByteArray(jpegData)
        } finally {
            UIGraphicsEndImageContext()
        }
    }
}

/** Helpers locales para conversiones; centralizamos para fácil reutilización. */
private fun byteArrayToNSData(input: ByteArray): NSData? {
    if (input.isEmpty()) return NSData()
    return input.usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = input.size.convert<NSUInteger>())
    }
}

private fun nsDataToByteArray(data: NSData): ByteArray {
    val length = data.length.toInt()
    if (length == 0) return ByteArray(0)
    val out = ByteArray(length)
    out.usePinned { pinned -> memcpy(pinned.addressOf(0), data.bytes, data.length) }
    return out
}

private class IosFileSystemAccess : FileSystemAccess {
    private fun firstPath(directory: ULong): String =
        (NSSearchPathForDirectoriesInDomains(directory, NSUserDomainMask, true).first() as String)

    override fun cacheDir(): String = firstPath(NSCachesDirectory)
    override fun documentsDir(): String = firstPath(NSDocumentDirectory)

    override fun read(path: String): ByteArray {
        val data = NSFileManager.defaultManager.contentsAtPath(path) ?: return ByteArray(0)
        val length = data.length.toInt()
        if (length == 0) return ByteArray(0)
        val out = ByteArray(length)
        out.usePinned { pinned ->
            memcpy(pinned.addressOf(0), data.bytes, data.length)
        }
        return out
    }

    override fun write(path: String, bytes: ByteArray) {
        // Asegura que el directorio padre existe.
        val lastSlash = path.lastIndexOf('/')
        if (lastSlash > 0) {
            val dir = path.substring(0, lastSlash)
            NSFileManager.defaultManager.createDirectoryAtPath(
                path = dir,
                withIntermediateDirectories = true,
                attributes = null,
                error = null,
            )
        }
        val data: NSData = if (bytes.isEmpty()) NSData() else bytes.usePinned { pinned ->
            NSData.create(bytes = pinned.addressOf(0), length = bytes.size.convert<NSUInteger>())
        }
        val url = NSURL.fileURLWithPath(path)
        data.writeToURL(url, true)
    }

    override fun delete(path: String) {
        NSFileManager.defaultManager.removeItemAtPath(path, null)
    }

    override fun exists(path: String): Boolean =
        NSFileManager.defaultManager.fileExistsAtPath(path)
}

actual class MediaFactory {
    actual fun audioRecorder(): AudioRecorder = IosAudioRecorder()
    actual fun audioPlayer(): AudioPlayer = IosAudioPlayer()
    actual fun imageScaler(): ImageScaler = IosImageScaler()
    actual fun fileSystem(): FileSystemAccess = IosFileSystemAccess()
}
