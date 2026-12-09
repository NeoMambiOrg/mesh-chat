// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

@file:Suppress("KotlinNoActualForExpect") // RoomDatabaseConstructor es generado por KSP

package com.neomambi.meshchat.data.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

@Database(
    entities = [
        ConversationEntity::class,
        MessageEntity::class,
        MeshStatsEntity::class,
    ],
    version = 5,
    exportSchema = true,
    autoMigrations = [
        // v1 → v2: añade `last_attempt_ms` a `messages` con default 0.
        androidx.room.AutoMigration(from = 1, to = 2),
        // v2 → v3: añade tabla `mesh_stats` (singleton id=1).
        androidx.room.AutoMigration(from = 2, to = 3),
        // v3 → v4: añadió tablas de grupo (luego removidas en v5).
        androidx.room.AutoMigration(from = 3, to = 4),
        // v4 → v5: feature de grupos eliminada. La transición desde una BD v4
        // (con tablas de grupo) se gestiona vía `fallbackToDestructiveMigration`
        // en `DatabaseFactory.buildAppDatabase`: limpia la BD y empieza fresh.
        // No usamos `@DeleteTable` en autoMigrations porque `@DeleteTable.Entries`
        // no es soportado en commonMain KMP y la app es dev — el reinstall +
        // wipe destructivo es aceptable.
    ],
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun statsDao(): StatsDao
}

/**
 * Stub `expect` que Room KMP "implementa" automáticamente vía KSP — esto le
 * permite a Room construir la BD en non-Android targets sin necesidad de
 * reflection (iOS no la soporta). Cada target tiene un `*_Impl` generado.
 */
@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
