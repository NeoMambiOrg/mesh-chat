// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.neomambi.meshchat.data.db

import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.CoroutineContext
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask

actual fun roomDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    // Carpeta Documents: persistente entre lanzamientos y backup-able via
    // iCloud (a diferencia de Caches/, que iOS puede purgar).
    val documents: NSURL = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    ) ?: error("Cannot resolve Documents directory")
    val dbPath = documents.path?.let { "$it/$DB_NAME" }
        ?: error("Documents URL has no path")
    return Room.databaseBuilder<AppDatabase>(name = dbPath)
}

actual val ioDispatcher: CoroutineContext = Dispatchers.Default

private const val DB_NAME = "neomambi-chat.db"
