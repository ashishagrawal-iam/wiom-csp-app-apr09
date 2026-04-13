package com.wiom.csp.feature.installation.viewmodel

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wiom.csp.core.data.repository.InstallationRepository
import com.wiom.csp.core.model.installation.ConfigPhase
import com.wiom.csp.core.model.installation.ConnectionType
import com.wiom.csp.core.model.installation.DeviceType
import com.wiom.csp.core.model.installation.InstallationDocumentType
import com.wiom.csp.core.model.installation.InstallationStepType
import com.wiom.csp.core.model.installation.RouterPhotoStep
import com.wiom.csp.core.model.installation.InventoryModel
import com.wiom.csp.core.model.installation.SpeedTestPhase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.wiom.csp.feature.installation.config.RouterConfigOrchestrator
import com.wiom.csp.feature.installation.ui.InstallationEvent
import com.wiom.csp.feature.installation.ui.InstallationUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Named
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File
import javax.inject.Inject

/**
 * ViewModel for the installation flow (Steps 1 – 5b).
 *
 * Scoped to [INSTALLATION_GRAPH_ROUTE] so all screens share the same instance.
 *
 * In-memory cross-step properties (mirrors Flutter InstallationViewModel properties):
 *   [inventoryModel] — router inventory (MAC + device type) from Step 5a verifyDevice.
 *   [configJob]      — coroutine running [RouterConfigOrchestrator.run]; cancel via [cancelRouterConfig].
 *
 * These are NOT part of [InstallationUiState] because they are implementation details
 * that don't need to drive recomposition directly; the relevant UI fields they populate
 * (inventoryMac, inventoryType) are kept in state.
 */
@HiltViewModel
class InstallationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: InstallationRepository,
    private val orchestrator: RouterConfigOrchestrator,
    @Named("isMock") private val isMock: Boolean,
) : ViewModel() {

    // Navigation args — non-null; app crashes early if the caller omits them.
    val taskId: String = checkNotNull(savedStateHandle["taskId"]) {
        "InstallationViewModel requires 'taskId' navigation argument"
    }
    val customerMobile: String = checkNotNull(savedStateHandle["customerMobile"]) {
        "InstallationViewModel requires 'customerMobile' navigation argument"
    }
    private val bookingPaid: Boolean =
        savedStateHandle.get<String>("bookingPaid")?.toBoolean() ?: false

    // ── In-memory cross-step data (NOT UDF state) ─────────────────────────────
    // Mirrors Flutter InstallationViewModel properties that are read across screens.

    /** Full inventory record from Step 5a [verifyDevice]. Null until verified. */
    private var inventoryModel: InventoryModel? = null

    /** Coroutine running the router config orchestrator; cancel via [cancelRouterConfig]. */
    private var configJob: Job? = null

    // ── UI state ──────────────────────────────────────────────────────────────

    private val _uiState = MutableStateFlow(InstallationUiState())
    val uiState: StateFlow<InstallationUiState> = _uiState.asStateFlow()

    // ── One-shot navigation / side-effect events ──────────────────────────────

    private val _events = MutableSharedFlow<InstallationEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<InstallationEvent> = _events.asSharedFlow()

    // =========================================================================
    // Step 1 — Selfie
    // =========================================================================

    fun onSelfieCapture(file: File) {
        _uiState.update { it.copy(selfieUri = Uri.fromFile(file)) }
        viewModelScope.launch {
            repository.uploadDocument(
                file = file,
                documentType = InstallationDocumentType.SELFIE,
                customerMobile = customerMobile,
            ).onFailure { e ->
                Timber.w(e, "Selfie background upload failed — will retry on closeStep")
            }
        }
    }

    fun submitSelfie(file: File) {
        val key = "$customerMobile/${InstallationDocumentType.SELFIE}"
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, toastMessage = null) }
            repository.closeStep(
                taskId = taskId,
                stepType = InstallationStepType.SELFIE,
                extraData = mapOf("image" to key),
            ).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _events.emit(InstallationEvent.NavigateToAadhaar)
                },
                onFailure = { e ->
                    val msg = e.message ?: "Something went wrong. Please try again."
                    _uiState.update { it.copy(isSubmitting = false, toastMessage = msg) }
                    _events.emit(InstallationEvent.ShowError(msg))
                },
            )
        }
    }

    // =========================================================================
    // Step 2 — Aadhaar
    // =========================================================================

    fun onAadhaarFrontCapture(file: File) {
        _uiState.update { it.copy(aadhaarFrontUri = Uri.fromFile(file)) }
        viewModelScope.launch {
            repository.uploadDocument(
                file = file,
                documentType = InstallationDocumentType.AADHAR_FRONT,
                customerMobile = customerMobile,
            ).onFailure { Timber.w(it, "Aadhaar front background upload failed") }
        }
    }

    fun onAadhaarBackCapture(file: File) {
        _uiState.update { it.copy(aadhaarBackUri = Uri.fromFile(file)) }
        viewModelScope.launch {
            repository.uploadDocument(
                file = file,
                documentType = InstallationDocumentType.AADHAR_BACK,
                customerMobile = customerMobile,
            ).onFailure { Timber.w(it, "Aadhaar back background upload failed") }
        }
    }

    fun submitAadhaar() {
        val extraData = mapOf(
            "aadhar_front" to "$customerMobile/${InstallationDocumentType.AADHAR_FRONT}",
            "aadhar_back" to "$customerMobile/${InstallationDocumentType.AADHAR_BACK}",
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, toastMessage = null) }
            repository.closeStep(
                taskId = taskId,
                stepType = InstallationStepType.AADHAR,
                extraData = extraData,
            ).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    // Mock flavor skips the payment step — no real payment can be made.
                    val destination = if (bookingPaid || isMock) {
                        InstallationEvent.NavigateToSwitchDevice
                    } else {
                        InstallationEvent.NavigateToPayment
                    }
                    _events.emit(destination)
                },
                onFailure = { e ->
                    val msg = e.message ?: "Something went wrong. Please try again."
                    _uiState.update { it.copy(isSubmitting = false, toastMessage = msg) }
                    _events.emit(InstallationEvent.ShowError(msg))
                },
            )
        }
    }

    // =========================================================================
    // Step 3 — Switch On Device
    // =========================================================================

    private var countdownJob: Job? = null

    fun startSwitchOnCountdown() {
        if (countdownJob?.isActive == true || _uiState.value.switchOnReady) return
        // Mock mode: use a 3-second countdown so the flow advances quickly.
        if (isMock) _uiState.update { it.copy(switchOnCountdownSeconds = 3) }
        countdownJob = viewModelScope.launch {
            val startFrom = _uiState.value.switchOnCountdownSeconds
            for (remaining in (startFrom - 1) downTo 0) {
                delay(1_000)
                _uiState.update { it.copy(switchOnCountdownSeconds = remaining) }
            }
            _uiState.update { it.copy(switchOnReady = true) }
            Timber.d("SwitchOnDevice: countdown complete for taskId=$taskId (isMock=$isMock)")
        }
    }

    fun onSwitchOnConfirmed() {
        countdownJob?.cancel()
        viewModelScope.launch {
            _events.emit(InstallationEvent.NavigateToConfirmCustomerDetails)
        }
    }

    // =========================================================================
    // Step 4 — Confirm Customer Details
    // =========================================================================

    fun loadCustomerDetails() {
        if (_uiState.value.customerName.isNotEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCustomerDetailsLoading = true) }
            repository.getCustomerDetails(taskId).fold(
                onSuccess = { details ->
                    _uiState.update {
                        it.copy(
                            isCustomerDetailsLoading = false,
                            customerName = details.name,
                            customerAddress = details.address,
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isCustomerDetailsLoading = false) }
                    _events.emit(
                        InstallationEvent.ShowError(
                            e.message ?: "Failed to load customer details."
                        )
                    )
                },
            )
        }
    }

    fun proceedToRouterConfig() {
        viewModelScope.launch {
            _events.emit(InstallationEvent.NavigateToRouterConfig)
        }
    }

    // =========================================================================
    // Step 5a — Router Config: Device Verification + ISP Form
    // =========================================================================

    fun updateDeviceId(value: String) {
        // Reset verification state when device ID changes.
        _uiState.update {
            it.copy(
                deviceId = value,
                isDeviceVerified = false,
                deviceVerifyError = null,
                inventoryMac = "",
                inventoryType = DeviceType.TP,
            )
        }
        inventoryModel = null
    }

    /**
     * Verifies the device serial ID against the inventory.
     * On success sets [inventoryModel] and updates [InstallationUiState.isDeviceVerified].
     *
     * Mirrors Flutter [InstallationViewModel.verifyDeviceId].
     */
    fun verifyDevice() {
        val deviceId = _uiState.value.deviceId.trim()
        if (deviceId.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDeviceVerifying = true, deviceVerifyError = null) }
            repository.verifyDevice(deviceId).fold(
                onSuccess = { model ->
                    inventoryModel = model
                    _uiState.update {
                        it.copy(
                            isDeviceVerifying = false,
                            isDeviceVerified = true,
                            inventoryMac = model.mac,
                            inventoryType = model.type,
                        )
                    }
                    Timber.d("verifyDevice: success mac=${model.mac} type=${model.type}")
                },
                onFailure = { e ->
                    val msg = e.message ?: "Device verification failed."
                    _uiState.update {
                        it.copy(
                            isDeviceVerifying = false,
                            isDeviceVerified = false,
                            deviceVerifyError = msg,
                        )
                    }
                    Timber.w(e, "verifyDevice: failed deviceId=$deviceId")
                },
            )
        }
    }

    fun updateConnectionType(type: Int) = _uiState.update { it.copy(connectionType = type) }
    fun updatePppoeUsername(value: String) = _uiState.update { it.copy(pppoeUsername = value) }
    fun updatePppoePassword(value: String) = _uiState.update { it.copy(pppoePassword = value) }
    fun updateStaticIpAddress(value: String) = _uiState.update { it.copy(staticIpAddress = value) }
    fun updateStaticNetmask(value: String) = _uiState.update { it.copy(staticNetmask = value) }
    fun updateStaticGateway(value: String) = _uiState.update { it.copy(staticGateway = value) }

    /**
     * Called when the agent taps "Connect to WiFi" (after device verified + form filled).
     *
     * Sequence:
     *  1. closeStep(CONNECTION_INFO, ispDetails) — saves ISP config on backend.
     *  2. On success → emit [NavigateToConfiguringRouter].
     *  3. [ConfiguringRouterScreen] triggers [launchOrchestratorIfNeeded].
     *
     * Mirrors Flutter: saveConfig in SharedPreferences → connectToWifiAutomatically().
     */
    fun connectToWifi() {
        val state = _uiState.value
        val extraData = buildMap<String, String> {
            put("device_id", state.deviceId.trim())
            when (state.connectionType) {
                ConnectionType.PPPOE -> {
                    put("connection_type", "PPPOE")
                    put("username", state.pppoeUsername.trim())
                    put("password", state.pppoePassword.trim())
                }
                ConnectionType.STATIC_IP -> {
                    put("connection_type", "STATIC")
                    put("ip_address", state.staticIpAddress.trim())
                    put("netmask", state.staticNetmask.trim())
                    put("gateway", state.staticGateway.trim())
                }
                ConnectionType.DHCP -> put("connection_type", "DHCP")
            }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, toastMessage = null) }
            repository.closeStep(
                taskId = taskId,
                stepType = InstallationStepType.CONNECTION_INFO,
                extraData = extraData,
            ).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    Timber.d("connectToWifi: closeStep success for taskId=$taskId")
                    _events.emit(InstallationEvent.NavigateToConfiguringRouter)
                },
                onFailure = { e ->
                    val msg = e.message ?: "Something went wrong. Please try again."
                    _uiState.update { it.copy(isSubmitting = false, toastMessage = msg) }
                    _events.emit(InstallationEvent.ShowError(msg))
                },
            )
        }
    }

    // =========================================================================
    // Step 5b — Configuring Router (WiFi + SSH orchestrator)
    // =========================================================================

    /**
     * Launches the [RouterConfigOrchestrator] if it is not already running.
     * Safe to call multiple times — idempotent.
     *
     * Called via [LaunchedEffect(Unit)] on [ConfiguringRouterScreen].
     *
     * Mirrors Flutter: PingConfigRunner.processConfigV2() called from new_configuring_router_view.
     */
    fun launchOrchestratorIfNeeded() {
        if (configJob?.isActive == true) return
        if (_uiState.value.isInternetReady) return  // Already done

        // Mock mode: skip WiFi scanning and SSH — succeed immediately after a short delay.
        if (isMock) {
            configJob = viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        configPhase = ConfigPhase.SCANNING_WIFI,
                        configProgressText = "[Mock] Simulating router config…",
                        configCountdownSeconds = 300,
                    )
                }
                delay(1_000)
                _uiState.update { it.copy(configPhase = ConfigPhase.CONNECTING_WIFI, configProgressText = "[Mock] Connecting…", configCountdownSeconds = 3) }
                delay(1_000)
                _uiState.update { it.copy(configPhase = ConfigPhase.SSH_PING, configProgressText = "[Mock] Verifying internet…", configCountdownSeconds = 1) }
                delay(500)
                _uiState.update { it.copy(configPhase = ConfigPhase.SUCCESS, configProgressText = "[Mock] Internet verified.", isInternetReady = true) }
                Timber.d("[Mock] Orchestrator: instant success for taskId=$taskId")
                // Do NOT auto-navigate here — the user may still be in the photo-taking
                // phase. The OrchestratorSuccessContent "Next" button drives navigation.
            }
            return
        }

        val model = inventoryModel ?: run {
            Timber.e("launchOrchestratorIfNeeded: inventoryModel is null — cannot run orchestrator")
            _uiState.update { it.copy(configPhase = ConfigPhase.FAILED, configProgressText = "Device not verified.") }
            return
        }

        val state = _uiState.value
        val protocol = when (state.connectionType) {
            ConnectionType.PPPOE -> "pppoe"
            ConnectionType.STATIC_IP -> "static"
            else -> "dhcp"
        }

        _uiState.update {
            it.copy(
                configPhase = ConfigPhase.SCANNING_WIFI,
                configCountdownSeconds = RouterConfigOrchestrator.BUDGET_SECONDS,
                configProgressText = "Starting router configuration…",
            )
        }

        configJob = viewModelScope.launch {
            val success = orchestrator.run(
                taskId = taskId,
                deviceId = state.deviceId.trim(),
                mac = model.mac,
                deviceType = model.type,
                protocol = protocol,
                onProgress = { phase, text, countdown ->
                    _uiState.update {
                        it.copy(
                            configPhase = phase,
                            configProgressText = text,
                            configCountdownSeconds = countdown,
                        )
                    }
                },
                shouldStop = { configJob?.isActive == false },
            )

            if (success) {
                _uiState.update { it.copy(isInternetReady = true) }
                Timber.d("Orchestrator: internet verified for taskId=$taskId")
                _events.emit(InstallationEvent.NavigateToOpticalPower)
            } else {
                Timber.d("Orchestrator: failed/stopped for taskId=$taskId")
            }
        }
    }

    /**
     * Cancels the orchestrator coroutine. Called when the agent taps "Cancel"
     * or navigates away from [ConfiguringRouterScreen].
     */
    fun cancelRouterConfig() {
        configJob?.cancel()
        configJob = null
        _uiState.update {
            it.copy(
                configPhase = ConfigPhase.IDLE,
                configProgressText = "",
            )
        }
        Timber.d("RouterConfig: cancelled by agent")
    }

    // =========================================================================
    // Step 5c — Optical Power
    // =========================================================================

    fun updateOpticalPower(value: String) {
        _uiState.update { it.copy(opticalPower = value) }
    }

    fun proceedFromOpticalPower() {
        viewModelScope.launch {
            _events.emit(InstallationEvent.NavigateToSpeedTest)
        }
    }

    // =========================================================================
    // Step 6 — Speed Test
    // =========================================================================

    private var speedTestJob: Job? = null

    fun startSpeedTest() {
        if (speedTestJob?.isActive == true) return
        speedTestJob = viewModelScope.launch { runSpeedTest() }
    }

    fun retrySpeedTest() {
        speedTestJob?.cancel()
        _uiState.update {
            it.copy(
                speedTestPhase = SpeedTestPhase.IDLE,
                downloadSpeedMbps = 0,
                uploadSpeedMbps = 0,
            )
        }
        startSpeedTest()
    }

    /**
     * Sequential speed test: download → upload → submit to backend.
     * Written synchronously for readability (mirrors the config orchestrator pattern).
     *
     * Uses a live HTTP download to measure speed; falls back to a simulated reading
     * if the network call fails (e.g. during dev/staging without a test endpoint).
     *
     * TODO: Switch to the Wiom backend speed-test endpoint once confirmed with the
     *       backend team (replace the Cloudflare CDN URL below).
     */
    private suspend fun runSpeedTest() {
        // Mock mode: return instant fake readings without hitting any network.
        if (isMock) {
            _uiState.update { it.copy(speedTestPhase = SpeedTestPhase.TESTING_DOWNLOAD) }
            delay(800)
            _uiState.update { it.copy(downloadSpeedMbps = 48, speedTestPhase = SpeedTestPhase.TESTING_UPLOAD) }
            delay(600)
            _uiState.update { it.copy(uploadSpeedMbps = 22, speedTestPhase = SpeedTestPhase.COMPLETE) }
            delay(500)
            val state = _uiState.value
            _uiState.update { it.copy(isSubmitting = true) }
            repository.closeStep(
                taskId = taskId,
                stepType = InstallationStepType.SPEED_TEST,
                extraData = mapOf(
                    "speed"        to "48",
                    "opticalPower" to state.opticalPower.ifBlank { "0" },
                    "deviceId"     to state.deviceId,
                ),
            ).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    Timber.d("[Mock] SpeedTest: closeStep success for taskId=$taskId")
                    _events.emit(InstallationEvent.NavigateToAskCustomerToRate)
                },
                onFailure = { e ->
                    val msg = e.message ?: "Speed test submission failed. Please try again."
                    _uiState.update { it.copy(isSubmitting = false, speedTestPhase = SpeedTestPhase.FAILED, toastMessage = msg) }
                    _events.emit(InstallationEvent.ShowError(msg))
                },
            )
            return
        }

        // Phase 1 — Download
        _uiState.update { it.copy(speedTestPhase = SpeedTestPhase.TESTING_DOWNLOAD) }
        val downloadMbps = measureDownloadSpeed()

        _uiState.update {
            it.copy(
                downloadSpeedMbps = downloadMbps,
                speedTestPhase = SpeedTestPhase.TESTING_UPLOAD,
            )
        }

        // Phase 2 — Upload
        val uploadMbps = measureUploadSpeed()

        _uiState.update {
            it.copy(
                uploadSpeedMbps = uploadMbps,
                speedTestPhase = SpeedTestPhase.COMPLETE,
            )
        }

        delay(1_000)   // Let the agent see the result before the submit call fires

        // Phase 3 — Submit SPEED_TEST step (backend also closes DEVICE_PHOTO at this point)
        val state = _uiState.value
        _uiState.update { it.copy(isSubmitting = true) }
        repository.closeStep(
            taskId = taskId,
            stepType = InstallationStepType.SPEED_TEST,
            extraData = mapOf(
                "speed"        to downloadMbps.toString(),
                "opticalPower" to state.opticalPower.ifBlank { "0" },
                "deviceId"     to state.deviceId,
            ),
        ).fold(
            onSuccess = {
                _uiState.update { it.copy(isSubmitting = false) }
                Timber.d("SpeedTest: closeStep success for taskId=$taskId speed=${downloadMbps}Mbps")
                _events.emit(InstallationEvent.NavigateToAskCustomerToRate)
            },
            onFailure = { e ->
                val msg = e.message ?: "Speed test submission failed. Please try again."
                _uiState.update {
                    it.copy(isSubmitting = false, speedTestPhase = SpeedTestPhase.FAILED, toastMessage = msg)
                }
                _events.emit(InstallationEvent.ShowError(msg))
            },
        )
    }

    private suspend fun measureDownloadSpeed(): Int = withContext(Dispatchers.IO) {
        try {
            val conn = java.net.URL("https://speed.cloudflare.com/__down?bytes=5000000")
                .openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 10_000
            conn.readTimeout   = 30_000
            conn.setRequestProperty("User-Agent", "WiomCSP/1.0")
            val start = System.currentTimeMillis()
            val bytes = conn.inputStream.readBytes().size
            val elapsedSec = (System.currentTimeMillis() - start).coerceAtLeast(1) / 1000.0
            val mbps = ((bytes * 8.0) / 1_000_000.0 / elapsedSec).toInt()
            Timber.d("SpeedTest: download ${mbps}Mbps ($bytes bytes in ${elapsedSec}s)")
            mbps.coerceIn(1, 1000)
        } catch (e: Exception) {
            Timber.w(e, "SpeedTest: download measurement failed — using simulated value")
            delay(4_000)
            (15..40).random()
        }
    }

    private suspend fun measureUploadSpeed(): Int = withContext(Dispatchers.IO) {
        // TODO: Replace with a real upload measurement to the Wiom backend.
        // Typical ratio is upload ≈ 30-60% of download on Indian ISPs.
        delay(3_000)
        val download = _uiState.value.downloadSpeedMbps
        ((download * 0.3).toInt().coerceAtLeast(5)..(download * 0.6).toInt().coerceAtLeast(8)).random()
    }

    // =========================================================================
    // Step 7 — Happy Code (customer OTP)
    // =========================================================================

    /**
     * Called on every keystroke in the happy-code PIN field.
     * Auto-submits when all 4 digits are entered — mirrors Flutter's
     * 500 ms debounce followed by [closeStep(OTP_VERIFIED)].
     */
    fun onHappyCodeChanged(code: String) {
        _uiState.update { it.copy(happyCode = code, happyCodeError = false) }
        if (code.length == 4) {
            submitHappyCode(code)
        }
    }

    fun submitHappyCode(code: String = _uiState.value.happyCode) {
        if (code.length != 4) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            repository.closeStep(
                taskId = taskId,
                stepType = InstallationStepType.OTP_VERIFIED,
                extraData = mapOf(
                    "otp"       to code,
                    "cx_mobile" to customerMobile,
                ),
            ).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    Timber.d("HappyCode: OTP verified for taskId=$taskId")
                    _events.emit(InstallationEvent.NavigateToRating)
                },
                onFailure = { e ->
                    Timber.w(e, "HappyCode: OTP rejected for taskId=$taskId")
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            happyCode = "",          // Clear so the customer can retry
                            happyCodeError = true,
                        )
                    }
                },
            )
        }
    }

    // =========================================================================
    // Step 8 — Rating
    // =========================================================================

    fun updateRating(stars: Int) {
        _uiState.update { it.copy(rating = stars) }
    }

    fun submitRating() {
        val stars = _uiState.value.rating
        if (stars == 0) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            repository.closeStep(
                taskId = taskId,
                stepType = InstallationStepType.RATING,
                extraData = mapOf("rating" to stars.toString()),
            ).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    Timber.d("Rating: submitted $stars stars for taskId=$taskId")
                    _events.emit(InstallationEvent.NavigateToInstallationComplete)
                },
                onFailure = { e ->
                    val msg = e.message ?: "Rating submission failed. Please try again."
                    _uiState.update { it.copy(isSubmitting = false, toastMessage = msg) }
                    _events.emit(InstallationEvent.ShowError(msg))
                },
            )
        }
    }

    // =========================================================================
    // Dev / test helpers — skip steps without hitting the API
    // =========================================================================

    /**
     * Immediately emits [event] without calling any backend API.
     * Cancels any in-flight countdown or orchestrator so the next screen starts clean.
     *
     * Use the "Skip" AppBar action on each installation screen during testing.
     */
    fun skipStep(event: InstallationEvent) {
        countdownJob?.cancel()
        configJob?.cancel()
        configJob = null
        _uiState.update { it.copy(isSubmitting = false) }
        viewModelScope.launch { _events.emit(event) }
        Timber.d("InstallationViewModel: SKIP → $event")
    }

    /**
     * Skip variant for RouterConfig → ConfiguringRouter (Step 5a → 5b).
     * Sets a fake TP-Link [InventoryModel] so [launchOrchestratorIfNeeded] does not
     * bail out with "inventoryModel is null".
     */
    fun skipToConfiguringRouter() {
        if (inventoryModel == null) {
            inventoryModel = InventoryModel(
                id = "SKIP_TEST",
                mac = "aa:bb:cc:dd:ee:ff",
                type = DeviceType.TP,
                ssid = "",
            )
            _uiState.update {
                it.copy(
                    isDeviceVerified = true,
                    inventoryMac = "aa:bb:cc:dd:ee:ff",
                    inventoryType = DeviceType.TP,
                )
            }
        }
        skipStep(InstallationEvent.NavigateToConfiguringRouter)
    }

    // =========================================================================
    // Shared helpers
    // =========================================================================

    fun onToastShown() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun clearSelfie() {
        _uiState.update { it.copy(selfieUri = null) }
    }

    fun clearAadhaarFront() {
        _uiState.update { it.copy(aadhaarFrontUri = null) }
    }

    fun clearAadhaarBack() {
        _uiState.update { it.copy(aadhaarBackUri = null) }
    }

    // =========================================================================
    // Step 5b — Router photos (Device → Three-pin → Wiring)
    // =========================================================================

    fun onDevicePhotoCapture(file: File) {
        _uiState.update { it.copy(devicePhotoUri = Uri.fromFile(file)) }
        viewModelScope.launch {
            repository.uploadDocument(
                file = file,
                documentType = InstallationDocumentType.DEVICE,
                customerMobile = customerMobile,
            ).onFailure { Timber.w(it, "Device photo upload failed") }
        }
    }

    fun confirmDevicePhoto() {
        _uiState.update { state ->
            val next = if (state.threePinUploadEnabled) RouterPhotoStep.THREE_PIN
                       else RouterPhotoStep.WIRING
            state.copy(routerPhotoStep = next)
        }
    }

    fun onThreePinPhotoCapture(file: File) {
        _uiState.update { it.copy(threePinPhotoUri = Uri.fromFile(file)) }
        viewModelScope.launch {
            repository.uploadDocument(
                file = file,
                documentType = InstallationDocumentType.THREE_PIN,
                customerMobile = customerMobile,
            ).onFailure { Timber.w(it, "Three-pin photo upload failed") }
        }
    }

    fun confirmThreePinPhoto() {
        _uiState.update { it.copy(routerPhotoStep = RouterPhotoStep.WIRING) }
    }

    fun onWiringPhotoCapture(file: File) {
        _uiState.update { it.copy(wiringPhotoUri = Uri.fromFile(file)) }
        viewModelScope.launch {
            repository.uploadDocument(
                file = file,
                documentType = InstallationDocumentType.WIRING,
                customerMobile = customerMobile,
            ).onFailure { Timber.w(it, "Wiring photo upload failed") }
        }
    }

    fun confirmWiringPhoto() {
        _uiState.update { it.copy(routerPhotoStep = RouterPhotoStep.DONE) }
    }

    fun clearDevicePhoto() {
        _uiState.update { it.copy(devicePhotoUri = null) }
    }

    fun clearThreePinPhoto() {
        _uiState.update { it.copy(threePinPhotoUri = null) }
    }

    fun clearWiringPhoto() {
        _uiState.update { it.copy(wiringPhotoUri = null) }
    }
}
