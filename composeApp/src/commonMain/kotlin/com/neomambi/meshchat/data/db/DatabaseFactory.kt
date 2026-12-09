// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.data.db

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlin.coroutines.CoroutineContext

/**
 * Punto único de creación de la base de datos. Cada plataforma provee un
 * `RoomDatabase.Builder` con la ruta correcta (Context.getDatabasePath en
 * Android, NSHomeDirectory en iOS); aquí se cierra el builder con el driver
 * común (BundledSQLite — la implementación que viaja con la app y no depende
 * del SQLite del sistema, evitando diferencias de versión cross-platform).
 */
expect fun roomDatabaseBuilder(): RoomDatabase.Builder<AppDatabase>

/**
 * Dispatcher para queries Room. En Android `Dispatchers.IO` está disponible
 * y es el ideal (thread pool elástico para I/O bloqueante). En Kotlin/Native
 * (iOS) `Dispatchers.IO` es `internal`, así que usamos `Dispatchers.Default`
 * — coste muy similar para SQLite via FFI.
 */
expect val ioDispatcher: CoroutineContext

fun buildAppDatabase(): AppDatabase =
    roomDatabaseBuilder()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(ioDispatcher)
        // Si el schema diverge (p.ej. la app instalada estaba en v4 con tablas
        // de grupo y este build es v5 sin ellas), la BD se descarta y se
        // recrea. Para una app dev sin migración formal es aceptable.
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
