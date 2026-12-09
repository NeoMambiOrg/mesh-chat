// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat

/** Internet relay operated by Neo Mambí for Mesh Chat users who opt in. */
internal const val RELAY_HOST = "relay.chat.neomambi.com"

/**
 * Secure-storage namespace that holds the identity keys. It must never change:
 * a different value would make existing installations lose their identity.
 */
internal expect val SECURE_STORAGE_NAMESPACE: String
