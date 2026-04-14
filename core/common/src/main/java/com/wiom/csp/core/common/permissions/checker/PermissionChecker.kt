package com.wiom.csp.core.common.permissions.checker

import android.content.Context
import com.wiom.csp.core.common.permissions.PermissionResult

/**
 * Contract for checking and requesting a single permission type.
 * Implementations handle OS version gating and device-specific logic internally.
 */
interface PermissionChecker {
    /** Check current grant status without prompting the user. */
    fun check(context: Context): PermissionResult

    /**
     * The Android permission string(s) to request via the system launcher.
     * Returns null if this permission is not requestable via ActivityResultContracts
     * (e.g., battery optimization uses an Intent, overlay uses Settings).
     */
    fun runtimePermission(): String? = null

    /**
     * Whether this permission requires launching a system Settings screen
     * rather than showing the standard permission dialog.
     */
    val requiresSettingsIntent: Boolean get() = false
}
