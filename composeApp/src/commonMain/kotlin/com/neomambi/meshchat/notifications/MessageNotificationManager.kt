// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.notifications

import com.mmk.kmpnotifier.local.LocalNotifications
import com.neomambi.meshchat.platform.AppLifecycleState
import com.neomambi.meshchat.platform.BackgroundLifecycle
import com.neomambi.freedom.mesh.platform.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Agrega mensajes privados recibidos por sender y muestra UNA sola
 * notificación local (id [NOTIFICATION_ID]) con el resumen — al estilo de
 * apps de mensajería:
 *  - 1 sender, 1 msj  → "Tienes un mensaje de Juan".
 *  - 1 sender, N msjs → "Tienes 3 mensajes de Juan".
 *  - N senders       → "Mensajes nuevos: 1 de Juan · 2 de Pepe".
 *
 * Reglas de disparo:
 *  - Sólo notifica cuando la app está en BACKGROUND.
 *  - Si el usuario tiene abierto el chat con ese sender ([setActiveChat]),
 *    no se cuenta — el mensaje ya se ve en vivo.
 *  - El contenido del mensaje NUNCA viaja en el body de la notificación;
 *    sólo el nick del sender. Privacidad: la pantalla de bloqueo no muestra
 *    qué te escribieron.
 *
 * Tap en la notificación:
 *  - 1 sender solo → payload con `peerIdHex`; el listener global empuja a
 *    [navigateRequests], y la UI navega al chat.
 *  - N senders → sin payload; la app simplemente vuelve al foreground.
 */
class MessageNotificationManager(
    private val backgroundLifecycle: BackgroundLifecycle,
    private val scope: CoroutineScope,
) {

    private val mutex = Mutex()
    private val pendingBySender = mutableMapOf<String, PendingSender>()

    private val _navigateRequests = MutableSharedFlow<String>(extraBufferCapacity = 4)
    /** Cada emisión es un peerIdHex que pide abrir su conversación. */
    val navigateRequests: SharedFlow<String> = _navigateRequests.asSharedFlow()

    private val _activeChat = MutableStateFlow<String?>(null)
    val activeChat: StateFlow<String?> = _activeChat.asStateFlow()

    init {
        // Al volver a foreground, limpiamos la notificación agregada — el
        // usuario ya está viendo la app, los mensajes están en la lista.
        scope.launch {
            backgroundLifecycle.state.collect { state ->
                if (state == AppLifecycleState.FOREGROUND) clearAll()
            }
        }
    }

    /**
     * Setea el peer cuya conversación tiene el usuario abierta. Cuando un
     * mensaje llega de ESE peer, no lo contamos. También limpia cualquier
     * conteo previo para él (al abrir el chat, ya los está viendo).
     */
    fun setActiveChat(peerIdHex: String?) {
        _activeChat.value = peerIdHex
        if (peerIdHex != null) {
            scope.launch { clearForSender(peerIdHex) }
        }
    }

    fun onMessageReceived(peerIdHex: String, displayName: String?) {
        // Foreground → no notification. La UI maneja el aviso vía unreadCount.
        if (backgroundLifecycle.state.value == AppLifecycleState.FOREGROUND) return
        // Chat abierto con ese peer → tampoco.
        if (_activeChat.value == peerIdHex) return

        scope.launch {
            mutex.withLock {
                val current = pendingBySender[peerIdHex]
                pendingBySender[peerIdHex] = PendingSender(
                    // Si recibimos un nombre fresco, lo preferimos sobre el viejo.
                    name = displayName?.takeIf { it.isNotBlank() } ?: current?.name,
                    count = (current?.count ?: 0) + 1,
                )
                refreshNotification()
            }
        }
    }

    suspend fun clearForSender(peerIdHex: String) {
        mutex.withLock {
            if (pendingBySender.remove(peerIdHex) != null) refreshNotification()
        }
    }

    suspend fun clearAll() {
        mutex.withLock {
            if (pendingBySender.isEmpty()) return
            pendingBySender.clear()
            runCatching { LocalNotifications.notifier.remove(NOTIFICATION_ID) }
        }
    }

    /** Llamado por el listener global cuando el usuario toca la notificación. */
    fun onNotificationTapped(payload: Map<String, Any?>) {
        val peer = payload[PAYLOAD_PEER_ID] as? String ?: return
        _navigateRequests.tryEmit(peer)
    }

    private fun refreshNotification() {
        if (pendingBySender.isEmpty()) {
            runCatching { LocalNotifications.notifier.remove(NOTIFICATION_ID) }
            return
        }
        val (title, body) = buildText()
        // Payload: sólo si hay UN sender, para deep-link directo.
        val payload: Map<String, String> = if (pendingBySender.size == 1) {
            mapOf(PAYLOAD_PEER_ID to pendingBySender.keys.first())
        } else {
            emptyMap()
        }
        runCatching {
            LocalNotifications.notifier.notify(
                id = NOTIFICATION_ID,
                title = title,
                body = body,
                payloadData = payload,
            )
        }.onFailure { Logger.warn(TAG, "notify failed: ${it.message}") }
    }

    private fun buildText(): Pair<String, String> {
        val entries = pendingBySender.values.toList()
        if (entries.size == 1) {
            val s = entries.first()
            val name = s.name ?: ANONIMO
            val body = if (s.count == 1) {
                "Tienes un mensaje de $name"
            } else {
                "Tienes ${spell(s.count)} mensajes de $name"
            }
            return TITLE to body
        }
        // Múltiples senders. Ordenamos por nombre para estabilidad visual.
        val sorted = pendingBySender.entries
            .map { (_, v) -> v }
            .sortedBy { it.name ?: ANONIMO }
        val parts = sorted.joinToString(" · ") { s ->
            val name = s.name ?: ANONIMO
            if (s.count == 1) "1 de $name" else "${spell(s.count)} de $name"
        }
        return TITLE to "Mensajes nuevos: $parts"
    }

    /** "uno"/"dos"/"tres" hasta 5; arriba de eso, el número. Cosmético. */
    private fun spell(n: Int): String = when (n) {
        1 -> "un"
        2 -> "dos"
        3 -> "tres"
        4 -> "cuatro"
        5 -> "cinco"
        else -> n.toString()
    }

    private data class PendingSender(val name: String?, val count: Int)

    companion object {
        const val NOTIFICATION_ID: Int = 1001
        const val PAYLOAD_PEER_ID: String = "peerIdHex"
        private const val TITLE = "Neo Mambí"
        private const val ANONIMO = "alguien"
        private const val TAG = "MsgNotifications"
    }
}
