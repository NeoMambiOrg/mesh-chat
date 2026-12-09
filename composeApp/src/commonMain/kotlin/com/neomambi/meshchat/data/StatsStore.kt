// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.data

import com.neomambi.meshchat.data.db.MeshStatsEntity
import com.neomambi.meshchat.data.db.StatsDao
import com.neomambi.meshchat.data.db.ioDispatcher
import com.neomambi.freedom.mesh.platform.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Facade sincrónica sobre [StatsDao]. Los bumps se lanzan en el scope I/O
 * para no bloquear el caller (MeshService, MessageIngestor). El snapshot
 * reactivo se expone vía [stats] para que `StatsScreen` lo observe.
 *
 * Filosofía: si una escritura concurrente se pierde por un crash justo
 * después de bumpear, no es crítico — son contadores estadísticos, no
 * dinero. No usamos transacciones por bump para mantener O(1).
 */
class StatsStore(
    private val dao: StatsDao,
    private val scope: CoroutineScope = CoroutineScope(ioDispatcher),
) {

    val stats: StateFlow<MeshStatsEntity?> = dao.observeStats()
        .stateIn(scope, SharingStarted.Eagerly, null)

    init {
        scope.launch { dao.initIfMissing(Clock.nowMillis()) }
    }

    fun onPacketRelayed(byteCount: Int) {
        scope.launch {
            dao.bumpPacketsRelayed(1)
            dao.bumpBytesRelayed(byteCount.toLong())
        }
    }

    fun onPacketReceived(byteCount: Int) {
        scope.launch {
            dao.bumpPacketsReceived(1)
            dao.bumpBytesReceived(byteCount.toLong())
        }
    }

    fun onPacketSent(byteCount: Int) {
        scope.launch {
            dao.bumpPacketsSent(1)
            dao.bumpBytesSent(byteCount.toLong())
        }
    }

    fun onMessageDecrypted() {
        scope.launch { dao.bumpMessageDecrypted() }
    }

    fun onPeerSeen() {
        scope.launch { dao.bumpPeerSeen() }
    }

    /** Devuelve el snapshot actual de forma síncrona (bloquea brevemente). */
    fun snapshot(): MeshStatsEntity = runBlocking {
        dao.getStats() ?: MeshStatsEntity(sessionStartedAtMs = Clock.nowMillis())
    }

    fun reset() {
        scope.launch { dao.reset(Clock.nowMillis()) }
    }
}
