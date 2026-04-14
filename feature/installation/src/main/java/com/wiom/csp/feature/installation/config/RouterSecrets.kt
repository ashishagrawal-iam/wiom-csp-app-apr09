package com.wiom.csp.feature.installation.config

/**
 * SSH endpoint constants and credentials for Wiom router verification (Step 5b).
 *
 * Mirrors [Endpoints.HOSTNAME / PORT / PRIVATEKEYFORGXROUTER / PRIVATEKEYFORTPROUTER]
 * from the Flutter `task_repository_client` package.
 *
 * IMPORTANT: The private key PEM strings are PLACEHOLDERS. Replace them with the
 * real PEM keys from the secure key store before connecting to production routers.
 * Never commit real private keys to version control.
 *
 * WiFi:
 *   Router WiFi networks are open (no password). The SSID is determined at runtime
 *   from the validateMac API response (BSSID) and the WiFi scan results.
 *   [STA_DEFAULT_PASSWORD] = "" (open) — mirrors AppConstants.STA_DEFAULT_PASSWORD.
 *
 * SSH device types (from [com.wiom.csp.core.model.installation.DeviceType]):
 *   GX (type 2) → private key PEM + passphrase "smortsecurity", user "wiom"
 *   SY (type 1) → password auth, user "wiom", password "wiom@SY2023*"
 *   TP (type 0) → private key PEM + passphrase "avengers", user "root"
 */
object RouterSecrets {

    // ── SSH endpoint ──────────────────────────────────────────────────────────
    // Default router local IP (standard for GX/SY/TP-Link Wiom routers).
    // Mirrors Endpoints.HOSTNAME in task_repository_client.
    // TODO: Confirm with backend once the real hostname is known.
    const val SSH_HOST = "192.168.1.1"
    const val SSH_PORT = 22

    // ── WiFi open-network credentials ────────────────────────────────────────
    /** Open network — no passphrase. Mirrors AppConstants.STA_DEFAULT_PASSWORD. */
    const val STA_DEFAULT_PASSWORD = ""

    // ── GX router ─────────────────────────────────────────────────────────────
    const val GX_SSH_USER = "wiom"
    const val GX_SSH_PASSPHRASE = "smortsecurity"

    /**
     * PEM private key for GX routers.
     * TODO: Replace with real key from Endpoints.PRIVATEKEYFORGXROUTER (task_repository_client).
     */
    const val GX_PRIVATE_KEY_PEM = """-----BEGIN RSA PRIVATE KEY-----
PLACEHOLDER_GX_PRIVATE_KEY_REPLACE_BEFORE_PRODUCTION
-----END RSA PRIVATE KEY-----"""

    // ── SY router ─────────────────────────────────────────────────────────────
    const val SY_SSH_USER = "wiom"
    const val SY_SSH_PASSWORD = "wiom@SY2023*"

    // ── TP-Link router ────────────────────────────────────────────────────────
    const val TP_SSH_USER = "root"
    const val TP_SSH_PASSPHRASE = "avengers"

    /**
     * PEM private key for TP-Link routers.
     * TODO: Replace with real key from Endpoints.PRIVATEKEYFORTPROUTER (task_repository_client).
     */
    const val TP_PRIVATE_KEY_PEM = """-----BEGIN RSA PRIVATE KEY-----
PLACEHOLDER_TP_PRIVATE_KEY_REPLACE_BEFORE_PRODUCTION
-----END RSA PRIVATE KEY-----"""
}
