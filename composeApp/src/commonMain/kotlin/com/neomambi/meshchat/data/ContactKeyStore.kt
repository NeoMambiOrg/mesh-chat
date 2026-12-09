// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.data

import com.neomambi.meshchat.storage.SettingKey
import com.neomambi.meshchat.storage.SettingStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable

/**
 * Catálogo persistente de claves públicas conocidas, mapeo
 * `peerIdHex → (noisePub, signingPub, nickname)`.
 *
 * Por qué existe (M13):
 *  - `PeerManager` solo persiste en memoria; al reiniciar la app o cuando
 *    el peer no ha emitido ANNOUNCE BLE todavía, no sabe sus claves.
 *  - `StoredConversation` no almacena claves del peer.
 *  - El relay direcciona por `fingerprint = SHA-256(signing_pub)[0:16]`.
 *    Si no tenemos la `signing_pub`, no podemos construir SEND.
 *
 * Este store recoge claves de TODAS las fuentes:
 *  - QR escaneado (`ContactShareUrl`)
 *  - ANNOUNCE recibido por BLE
 *  - QR de invite a grupo
 *  - Cualquier handshake Noise completado
 *
 * Persistencia: JSON en `SettingStorage` (no Room — evita migraciones).
 * El catálogo crece monotónicamente; en producción se puede añadir limpieza
 * por última-vez-visto si crece demasiado.
 */
class ContactKeyStore {

    @Serializable
    data class ContactKey(
        val peerIdHex: String,
        val noisePublicKeyHex: String?,
        val signingPublicKeyHex: String?,
        val nickname: String? = null,
        val updatedAtMs: Long = 0,
        /**
         * Timestamp en que el contacto se verificó cara-a-cara escaneando
         * físicamente su QR. `null` mientras sólo se conozca por anuncios
         * BLE/red (no verificado).
         */
        val verifiedAtMs: Long? = null,
    ) {
        val isVerified: Boolean get() = verifiedAtMs != null
    }

    private val _entries = MutableStateFlow(loadInitial())
    val entries: StateFlow<Map<String, ContactKey>> = _entries.asStateFlow()

    /**
     * Inserta o actualiza el contacto. Estrategia: merge — sólo sobrescribe
     * campos no-nulos. Así un announce BLE incompleto no borra una
     * signing_pub previamente intercambiada por QR.
     */
    fun upsert(
        peerIdHex: String,
        noisePublicKeyHex: String? = null,
        signingPublicKeyHex: String? = null,
        nickname: String? = null,
        nowMs: Long,
        /** Si `true`, marca al contacto como verificado en este momento. */
        verifiedNow: Boolean = false,
    ) {
        if (peerIdHex.isBlank()) return
        val current = _entries.value[peerIdHex]
        val merged = ContactKey(
            peerIdHex = peerIdHex,
            noisePublicKeyHex = noisePublicKeyHex ?: current?.noisePublicKeyHex,
            signingPublicKeyHex = signingPublicKeyHex ?: current?.signingPublicKeyHex,
            nickname = nickname?.takeIf { it.isNotBlank() } ?: current?.nickname,
            updatedAtMs = nowMs,
            // La verificación es monotónica — una vez verificado nunca se
            // desverifica con anuncios automáticos. Sólo un reset de
            // identidad o un delete-conversation explícito la quitaría.
            verifiedAtMs = when {
                verifiedNow -> nowMs
                else -> current?.verifiedAtMs
            },
        )
        if (merged == current) return
        _entries.value = _entries.value + (peerIdHex to merged)
        persist()
    }

    fun get(peerIdHex: String): ContactKey? = _entries.value[peerIdHex]

    fun isVerified(peerIdHex: String): Boolean = _entries.value[peerIdHex]?.isVerified == true

    /**
     * Re-indexa la entrada de [oldPeerIdHex] bajo [newPeerIdHex]. Usado por
     * [IdentityMigration] al pasar de PeerIDs derivados de la clave privada a
     * la derivación canónica sobre la pública.
     *
     * Preserva `verifiedAtMs`: el contacto se verificó cara a cara escaneando un
     * QR y ese hecho no depende de cómo indexemos la fila. Si ya existe una
     * entrada bajo [newPeerIdHex] se fusionan quedándose con la verificación
     * **más antigua** (el momento real del escaneo) y con los campos no nulos.
     *
     * @return `true` si hubo cambio.
     */
    fun rekey(oldPeerIdHex: String, newPeerIdHex: String): Boolean {
        if (oldPeerIdHex == newPeerIdHex || newPeerIdHex.isBlank()) return false
        val old = _entries.value[oldPeerIdHex] ?: return false
        val existing = _entries.value[newPeerIdHex]
        val merged = ContactKey(
            peerIdHex = newPeerIdHex,
            noisePublicKeyHex = existing?.noisePublicKeyHex ?: old.noisePublicKeyHex,
            signingPublicKeyHex = existing?.signingPublicKeyHex ?: old.signingPublicKeyHex,
            nickname = existing?.nickname ?: old.nickname,
            updatedAtMs = maxOf(existing?.updatedAtMs ?: 0L, old.updatedAtMs),
            verifiedAtMs = listOfNotNull(existing?.verifiedAtMs, old.verifiedAtMs).minOrNull(),
        )
        _entries.value = _entries.value - oldPeerIdHex + (newPeerIdHex to merged)
        persist()
        return true
    }

    /**
     * Olvida todos los contactos y sus verificaciones (reinicio de identidad).
     * Devuelve `true` si lo persistido quedó vacío.
     */
    fun clear(): Boolean {
        _entries.value = emptyMap()
        SettingStorage.removeData(SettingKey.CONTACT_KEYS)
        return loadInitial().isEmpty()
    }

    private fun persist() {
        SettingStorage.saveData(SettingKey.CONTACT_KEYS, _entries.value.values.toList())
    }

    private fun loadInitial(): Map<String, ContactKey> {
        val list: List<ContactKey>? = SettingStorage.getData(SettingKey.CONTACT_KEYS)
        return list?.associateBy { it.peerIdHex } ?: emptyMap()
    }
}
