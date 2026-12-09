// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.data.db

import androidx.room.Room
import androidx.room.RoomDatabase
import com.neomambi.meshchat.platform.AndroidContextHolder
import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.CoroutineContext

actual fun roomDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    val ctx = AndroidContextHolder.context.applicationContext
    val dbFile = ctx.getDatabasePath(DB_NAME)
    return Room.databaseBuilder<AppDatabase>(
        context = ctx,
        name = dbFile.absolutePath,
    )
}

actual val ioDispatcher: CoroutineContext = Dispatchers.IO

private const val DB_NAME = "neomambi-chat.db"
