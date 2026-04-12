package com.wiom.csp.core.data.repository

import java.io.File

/**
 * Data contract for the installation module.
 *
 * Each method returns [Result] so the ViewModel can handle success/failure
 * uniformly without try/catch at the call site.
 *
 * Upload and closeStep are intentionally separate operations:
 * - [uploadDocument] is fire-and-forget (called immediately on photo capture).
 * - [closeStep] is the authoritative submit that moves the task to the next state.
 *   The backend resolves the S3 key written during upload; the key is passed as
 *   part of [extraData].
 */
interface InstallationRepository {

    /**
     * Uploads a captured photo to the installation document endpoint.
     *
     * @param file         The captured image file (written by the system camera).
     * @param documentType One of [com.wiom.csp.core.model.installation.InstallationDocumentType].
     * @param customerMobile Customer phone number — used as the S3 key prefix.
     * @return [Result.success] with the resolved S3 key (`"<mobile>/<documentType>"`)
     *         on success, or [Result.failure] on network / server error.
     */
    suspend fun uploadDocument(
        file: File,
        documentType: String,
        customerMobile: String,
    ): Result<String>

    /**
     * Closes (completes) a single installation step on the backend.
     *
     * @param taskId    The installation task ID.
     * @param stepType  One of [com.wiom.csp.core.model.installation.InstallationStepType].
     * @param extraData Step-specific payload (image keys, config values, etc.).
     * @return [Result.success] on status == 0, [Result.failure] with a descriptive
     *         exception otherwise (step-mismatch, server error, network failure).
     */
    suspend fun closeStep(
        taskId: String,
        stepType: String,
        extraData: Map<String, String>,
    ): Result<Unit>
}
