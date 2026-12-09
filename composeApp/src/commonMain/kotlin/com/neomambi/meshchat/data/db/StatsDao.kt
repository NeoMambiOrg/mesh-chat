// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.data.db

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StatsDao {

    @Query("SELECT * FROM mesh_stats WHERE id = 1 LIMIT 1")
    fun observeStats(): Flow<MeshStatsEntity?>

    @Query("SELECT * FROM mesh_stats WHERE id = 1 LIMIT 1")
    suspend fun getStats(): MeshStatsEntity?

    /** Inserta la fila singleton si no existe. Idempotente. */
    @Query(
        "INSERT OR IGNORE INTO mesh_stats (id, session_started_at_ms) " +
            "VALUES (1, :nowMs)",
    )
    suspend fun initIfMissing(nowMs: Long)

    @Query("UPDATE mesh_stats SET packets_relayed = packets_relayed + :delta WHERE id = 1")
    suspend fun bumpPacketsRelayed(delta: Long)

    @Query("UPDATE mesh_stats SET bytes_relayed = bytes_relayed + :delta WHERE id = 1")
    suspend fun bumpBytesRelayed(delta: Long)

    @Query("UPDATE mesh_stats SET packets_received = packets_received + :delta WHERE id = 1")
    suspend fun bumpPacketsReceived(delta: Long)

    @Query("UPDATE mesh_stats SET bytes_received = bytes_received + :delta WHERE id = 1")
    suspend fun bumpBytesReceived(delta: Long)

    @Query("UPDATE mesh_stats SET packets_sent = packets_sent + :delta WHERE id = 1")
    suspend fun bumpPacketsSent(delta: Long)

    @Query("UPDATE mesh_stats SET bytes_sent = bytes_sent + :delta WHERE id = 1")
    suspend fun bumpBytesSent(delta: Long)

    @Query("UPDATE mesh_stats SET messages_decrypted = messages_decrypted + 1 WHERE id = 1")
    suspend fun bumpMessageDecrypted()

    @Query("UPDATE mesh_stats SET peers_seen_lifetime = peers_seen_lifetime + 1 WHERE id = 1")
    suspend fun bumpPeerSeen()

    @Query(
        "UPDATE mesh_stats SET packets_relayed=0, bytes_relayed=0, packets_received=0, " +
            "bytes_received=0, packets_sent=0, bytes_sent=0, messages_decrypted=0, " +
            "peers_seen_lifetime=0, session_started_at_ms=:nowMs WHERE id = 1",
    )
    suspend fun reset(nowMs: Long)
}
