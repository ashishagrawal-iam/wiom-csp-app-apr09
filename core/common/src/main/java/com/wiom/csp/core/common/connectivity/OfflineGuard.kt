package com.wiom.csp.core.common.connectivity

import com.wiom.csp.core.common.labels.WiomLabels
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single check point for write actions. ViewModels call this before executing
 * any action that writes data or has side effects.
 *
 * Usage:
 * ```
 * fun onWithdraw() {
 *     if (!offlineGuard.checkOrToast()) return
 *     // proceed with action
 * }
 * ```
 *
 * When offline, emits a toast message via the shared toast channel.
 * Any screen that observes `toastEvents` will show the message.
 */
@Singleton
class OfflineGuard @Inject constructor(
    private val connectivity: ConnectivityObserver,
) {
    private val _toastEvents = Channel<String>(Channel.BUFFERED)

    /**
     * Flow of toast messages. UI layer collects this and shows toasts.
     */
    val toastEvents: Flow<String> = _toastEvents.receiveAsFlow()

    /**
     * Check if online. If not, emit offline toast and return false.
     * ViewModels should return early if this returns false.
     */
    fun checkOrToast(): Boolean {
        if (connectivity.isOnline.value) return true
        _toastEvents.trySend(WiomLabels.get("toast.offline.blocked"))
        return false
    }

    /**
     * Read current online state without triggering toast.
     */
    val isOnline: Boolean get() = connectivity.isOnline.value
}
