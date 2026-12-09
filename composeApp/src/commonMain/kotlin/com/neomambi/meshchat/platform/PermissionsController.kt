// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.platform

import kotlinx.coroutines.flow.StateFlow

enum class PermissionStatus { GRANTED, DENIED, NOT_DETERMINED, RESTRICTED }
enum class PermissionGroup { BLUETOOTH, MICROPHONE, NOTIFICATIONS, CAMERA, LOCATION }

data class PermissionResult(
    val status: PermissionStatus,
    val rationaleNeeded: Boolean = false,
)

interface PermissionsController {
    val statuses: StateFlow<Map<PermissionGroup, PermissionStatus>>

    fun statusOf(group: PermissionGroup): PermissionStatus
    suspend fun request(group: PermissionGroup): PermissionResult
    suspend fun requestAll(groups: Set<PermissionGroup>): Map<PermissionGroup, PermissionResult>
    fun openSettings()
}

expect class PermissionsControllerFactory() {
    fun create(): PermissionsController
}
