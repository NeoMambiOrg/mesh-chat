// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.chat

/**
 * Borradores del composer por conversación, en memoria mientras viva el
 * proceso.
 *
 * El texto a medio escribir vivía en un `remember` de [ChatScreen]: salir del
 * chat para mirar la lista de peers, o abrir otra conversación, lo borraba sin
 * avisar. No se persiste a disco a propósito: un borrador puede ser tan
 * sensible como un mensaje enviado y la app no deja rastro innecesario.
 */
object ComposerDrafts {
    private val drafts = HashMap<String, String>()

    fun get(conversationId: String): String = drafts[conversationId].orEmpty()

    fun set(conversationId: String, text: String) {
        if (text.isEmpty()) drafts.remove(conversationId) else drafts[conversationId] = text
    }

    /** Para el reset de identidad: los borradores no sobreviven al cambio. */
    fun clear() = drafts.clear()
}
