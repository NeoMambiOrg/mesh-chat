// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.chat

import com.neomambi.meshchat.ui.icons.IconTone
import com.neomambi.meshchat.ui.icons.NmIcons
import com.neomambi.meshchat.ui.icons.Chat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.neomambi.meshchat.ui.components.EmptyState
import com.neomambi.meshchat.ui.components.PeerAvatar

/** Datos UI-ready para una conversación en la lista. */
data class ChatListItemUiModel(
    val conversationId: String,
    val title: String,
    val lastMessage: String,
    val timestampLabel: String,
    val unreadCount: Int,
    val avatarSeed: String,
    val isOnline: Boolean = false,
    val hasQueuedOutbox: Boolean = false,
    val isVerified: Boolean = false,
)

@Composable
fun ChatListScreen(
    chats: List<ChatListItemUiModel>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onChatClicked: (String) -> Unit = {},
    /** Conversación abierta al lado (tablet, plegable): se marca en la lista. */
    selectedId: String? = null,
) {
    if (chats.isEmpty()) {
        Box(modifier = modifier.padding(contentPadding)) {
            EmptyState(
                title = "Aún no hay conversaciones",
                description = "Cuando estés cerca de otra persona con la app, " +
                    "podrás iniciar una conversación cifrada de extremo a extremo. " +
                    "Funciona sin internet.",
                accentIcon = NmIcons.Chat,
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
    ) {
        items(chats, key = { it.conversationId }) { chat ->
            ChatRow(
                chat = chat,
                selected = chat.conversationId == selectedId,
                onClick = { onChatClicked(chat.conversationId) },
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                thickness = 0.5.dp,
                modifier = Modifier.padding(start = 80.dp),
            )
        }
    }
}

@Composable
private fun ChatRow(chat: ChatListItemUiModel, selected: Boolean, onClick: () -> Unit) {
    androidx.compose.material3.ListItem(
        modifier = Modifier
            .then(
                if (selected) Modifier.background(IconTone.Green.container())
                else Modifier,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        colors = androidx.compose.material3.ListItemDefaults.colors(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
        ),
        leadingContent = {
            Box(contentAlignment = Alignment.BottomEnd) {
                PeerAvatar(
                    seed = chat.avatarSeed,
                    label = chat.title,
                    size = 56.dp,
                    verified = chat.isVerified,
                )
                if (chat.isOnline) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(2.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF34C759)),
                        )
                    }
                }
            }
        },
        headlineContent = {
            Text(
                text = chat.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        supportingContent = {
            val text = when {
                chat.hasQueuedOutbox -> "⏳ ${chat.lastMessage}"
                else -> chat.lastMessage
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (chat.hasQueuedOutbox) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        },
        trailingContent = {
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = androidx.compose.ui.Alignment.End,
            ) {
                Text(
                    text = chat.timestampLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (chat.unreadCount > 0)
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (chat.unreadCount > 0) {
                    androidx.compose.foundation.layout.Spacer(Modifier.padding(2.dp))
                    UnreadBadge(count = chat.unreadCount)
                }
            }
        },
    )
}

@Composable
private fun UnreadBadge(count: Int) {
    androidx.compose.material3.Badge(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Text(text = if (count > 99) "99+" else count.toString())
    }
}
