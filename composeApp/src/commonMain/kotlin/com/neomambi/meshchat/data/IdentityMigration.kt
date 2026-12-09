// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.data

import com.neomambi.meshchat.data.db.ChatDao
import com.neomambi.freedom.mesh.domain.PeerID
import com.neomambi.freedom.mesh.platform.Logger
import com.neomambi.meshchat.storage.SettingKey
import com.neomambi.meshchat.storage.SettingStorage
import com.neomambi.freedom.mesh.util.hexToByteArray

private const val LOG_TAG = "IdentityMigration"

/**
 * Re-indexa los datos locales cuando el PeerID pasa de derivarse de la clave
 * **privada** Noise a la derivación canónica sobre la **pública**
 * (`peerID = SHA-256(noiseStaticPublic)[0..7]`, ver [PeerID.fromNoisePublicKey]).
 *
 * Sin esta migración el cambio de derivación sería destructivo de facto: las
 * conversaciones y los contactos verificados están indexados por el PeerID viejo
 * del peer, así que al reanunciarse con el nuevo aparecerían como contactos
 * desconocidos y con el historial huérfano.
 *
 * **Cómo puede reconstruirse el ID nuevo.** Para cada contacto guardamos su
 * `noisePublicKeyHex` (venga del QR o de un ANNOUNCE previo). Con esa clave
 * pública podemos calcular exactamente el PeerID que ese peer va a usar tras
 * actualizar, y mover sus datos allí antes de que aparezca.
 *
 * **Límite conocido.** Un contacto del que nunca guardamos la clave pública
 * Noise no es migrable: no hay nada de donde derivar su ID nuevo. Esas filas se
 * quedan bajo el ID viejo y el peer aparecerá como conversación nueva cuando
 * reanuncie. Se registra el conteo en el log para que sea visible en soporte.
 *
 * Idempotente por dos vías: el flag [SettingKey.PEER_ID_DERIVATION_MIGRATED] y
 * el hecho de que re-indexar una fila ya correcta es un no-op.
 */
class IdentityMigration(
    private val contactKeyStore: ContactKeyStore,
    private val chatDao: ChatDao,
) {

    data class Result(
        val rekeyed: Int,
        val alreadyCanonical: Int,
        val unmigratable: Int,
    )

    /** Ejecuta la migración si no se hizo ya. Segura de llamar en cada arranque. */
    suspend fun runIfNeeded(): Result? {
        if (SettingStorage.getBoolean(SettingKey.PEER_ID_DERIVATION_MIGRATED)) return null
        val result = run()
        SettingStorage.saveBoolean(SettingKey.PEER_ID_DERIVATION_MIGRATED, true)
        return result
    }

    private suspend fun run(): Result {
        var rekeyed = 0
        var alreadyCanonical = 0
        var unmigratable = 0

        // Snapshot antes de mutar: `rekey` reescribe el mapa sobre el que
        // iteraríamos.
        for (entry in contactKeyStore.entries.value.values.toList()) {
            val noisePubHex = entry.noisePublicKeyHex
            if (noisePubHex == null) {
                unmigratable++
                continue
            }
            val derived = runCatching {
                PeerID.fromNoisePublicKey(noisePubHex.hexToByteArray()).toHex()
            }.getOrNull()
            if (derived == null) {
                Logger.warn(LOG_TAG, "clave Noise ilegible para ${entry.peerIdHex}; sin migrar")
                unmigratable++
                continue
            }
            if (derived == entry.peerIdHex) {
                alreadyCanonical++
                continue
            }
            // La conversación primero: si algo falla a mitad, el contacto sigue
            // bajo el ID viejo y el flag no se habrá escrito, así que el
            // siguiente arranque reintenta.
            runCatching { chatDao.rekeyConversation(entry.peerIdHex, derived) }
                .onFailure { Logger.warn(LOG_TAG, "rekey de conversación falló: ${it.message}") }
            contactKeyStore.rekey(entry.peerIdHex, derived)
            rekeyed++
        }

        Logger.info(
            LOG_TAG,
            "migración de derivación PeerID: rekeyed=$rekeyed " +
                "yaCanónicos=$alreadyCanonical sinClaveNoise=$unmigratable",
        )
        return Result(rekeyed, alreadyCanonical, unmigratable)
    }
}
