// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat

import com.neomambi.meshchat.data.DeliveryStatus
import com.neomambi.meshchat.data.StoredMessage
import com.neomambi.freedom.mesh.domain.PeerID
import com.neomambi.freedom.mesh.core.PeerManager
import com.neomambi.meshchat.storage.SettingKey
import com.neomambi.meshchat.storage.SettingStorage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.todayIn
import kotlin.time.Clock as KClock

/**
 * Datos de demostración para las capturas de tienda. Sólo se activa en builds de depuración
 * (Android: extra `screenshot` del intent; iOS: argumento `-screenshotMode` y `screen=`).
 */
object ScreenshotMode {
    var enabled = false
    var screen = "chats"
    val martaId: PeerID get() = pid(2)

    private fun pid(n: Int) = PeerID(ByteArray(8) { i -> ((n * 37 + i * 11 + 0x41) and 0xFF).toByte() })

    fun seed(c: AppContainer) {
        SettingStorage.saveBoolean(SettingKey.ONBOARDING_DISMISSED, true)
        c.identityManager.setNickname("Ana")
        val tz = TimeZone.currentSystemDefault()
        val base = KClock.System.todayIn(tz).atStartOfDayIn(tz).toEpochMilliseconds() + (9 * 60 + 41) * 60_000L
        fun at(min: Int) = base - min * 60_000L

        // (n, nombre, directo, verificado)
        val peers = listOf(
            Triple(1, "Anónimo", true) to false,
            Triple(2, "Marta", true) to true,
            Triple(3, "Luis", true) to true,
            Triple(4, "Vecina 12", false) to false,
            Triple(5, "Carlos", false) to true,
            Triple(6, "Anónima", true) to false,
        )
        val now = com.neomambi.freedom.mesh.platform.Clock.nowMillis()
        c.peerManager.debugSeed(peers.map { (p, _) ->
            PeerManager.KnownPeer(
                peerId = pid(p.first), nickname = p.second,
                noisePublicKey = ByteArray(32) { (p.first + it).toByte() },
                signingPublicKey = ByteArray(32) { (p.first * 3 + it).toByte() },
                firstSeenMs = now, lastSeenMs = now,
                directLinkId = if (p.third) "link-${p.first}" else null,
                authenticatedAtMs = now,
            )
        })
        val mayra = pid(7)
        c.scope.launch {
            delay(1500)
            peers.filter { it.second }.forEach { (p, _) ->
                c.contactKeyStore.upsert(pid(p.first).toHex(), nickname = p.second, nowMs = now, verifiedNow = true)
            }
            c.contactKeyStore.upsert(mayra.toHex(), nickname = "Tía Mayra", nowMs = now, verifiedNow = true)

            suspend fun msg(peer: PeerID, name: String, id: String, out: Boolean, text: String, min: Int, status: DeliveryStatus = DeliveryStatus.READ) {
                delay(150)
                c.chatStore.upsertMessage(peer.toHex(), name, StoredMessage(
                    id = id, isOutgoing = out, senderName = if (out) "Yo" else name,
                    senderPeerIdHex = if (out) "" else peer.toHex(), content = text,
                    timestampMs = at(min) + id.last().digitToIntOrNull().let { (it ?: 0) * 1000L }, isEncrypted = true, deliveryStatus = status,
                ))
            }

            val marta = pid(2)
            msg(marta, "Marta", "m1", false, "Ya estoy en la esquina del parque.", 3)
            msg(marta, "Marta", "m2", true, "Perfecto. Entra por la calle lateral.", 3)
            msg(marta, "Marta", "m3", false, "Luis viene conmigo y Ana está a 1 salto.", 2)
            msg(marta, "Marta", "m4", true, "Bien. Si ves a Carlos, dile que estamos dentro.", 2)
            msg(marta, "Marta", "m5", false, "Recibido. Todo claro.", 1)
            msg(marta, "Marta", "m6", true, "Nos vemos en 5 min. Mantén el chat abierto.", 1)
            msg(marta, "Marta", "m7", false, "Listo. La conexión sigue estable.", 0)
            delay(400)
            msg(pid(1), "Anónimo", "a1", false, "Vamos por la entrada lateral.", 6)
            msg(pid(5), "Carlos", "c1", false, "Te veo en 10 min.", 13)
            msg(mayra, "Tía Mayra", "t1", false, "¿Todo bien por allá?", 17)
            msg(pid(3), "Luis", "l1", false, "La ruta está libre.", 20)
            msg(pid(4), "Vecina 12", "v1", false, "Estoy conectada.", 23)
            msg(pid(6), "Anónima", "n1", false, "Seguimos en contacto.", 26)
            delay(600)
            c.chatStore.markRead(marta.toHex())
            c.chatStore.markRead(pid(3).toHex())
            c.chatStore.markRead(pid(4).toHex())
            c.chatStore.markRead(mayra.toHex())
        }
        c.foregroundService.start()
    }
}
