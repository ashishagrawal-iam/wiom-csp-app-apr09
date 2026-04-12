package com.wiom.csp.core.data.session

/**
 * Provides CSP profile fields needed by repositories.
 * SessionManager implements this; tests provide a fake.
 */
interface CspProfileSource {
    val cspName: String?
    val roleLabel: String?
    val cspId: String?
}
