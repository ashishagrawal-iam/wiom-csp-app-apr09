package com.wiom.csp.feature.installation.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wiom.csp.core.model.installation.ConnectionType
import com.wiom.csp.feature.installation.viewmodel.InstallationViewModel

/**
 * Step 5a of the installation flow — Router / ISP Configuration.
 *
 * UI behaviour mirrors the Flutter [InstallationPPOEConfigView]:
 *  1. Device ID field + "Verify Device" button.
 *  2. After device is verified, router info chip (MAC + type) is shown.
 *  3. Connection type selector (PPPOE / Static IP / DHCP) appears.
 *  4. ISP credential fields animate in based on selected type.
 *  5. CTA "Connect to WiFi" (mirrors Flutter "Ready the Device") is enabled once
 *     device is verified AND all required ISP fields are filled.
 *     Tapping it calls [InstallationViewModel.connectToWifi] which closes the
 *     CONNECTION_INFO step then navigates to [ConfiguringRouterScreen].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouterConfigScreen(
    viewModel: InstallationViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val ispFormFilled = when (uiState.connectionType) {
        ConnectionType.PPPOE ->
            uiState.pppoeUsername.isNotBlank() && uiState.pppoePassword.isNotBlank()
        ConnectionType.STATIC_IP ->
            uiState.staticIpAddress.isNotBlank() &&
                uiState.staticNetmask.isNotBlank() &&
                uiState.staticGateway.isNotBlank()
        else -> true  // DHCP — no extra fields required
    }

    val canConnect = uiState.isDeviceVerified && ispFormFilled && !uiState.isSubmitting

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Installation — Step 5 of 5", fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel")
                    }
                },
                actions = {
//                    TextButton(onClick = viewModel::skipToConfiguringRouter) { Text("Next") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            )
        },
        bottomBar = {
            Button(
                onClick = viewModel::connectToWifi,
                enabled = canConnect,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
                shape = RoundedCornerShape(12.dp),
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.White,
                    )
                } else {
                    Text(
                        text = "Connect to WiFi",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Configure Router",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )

            // ── Device ID + Verify ────────────────────────────────────────────
            DeviceVerificationSection(
                deviceId = uiState.deviceId,
                isVerifying = uiState.isDeviceVerifying,
                isVerified = uiState.isDeviceVerified,
                errorText = uiState.deviceVerifyError,
                inventoryMac = uiState.inventoryMac,
                inventoryType = uiState.inventoryType,
                onDeviceIdChange = viewModel::updateDeviceId,
                onVerify = viewModel::verifyDevice,
            )

            // ── ISP form — shown only after device verified ───────────────────
            AnimatedVisibility(visible = uiState.isDeviceVerified) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Connection type selector
                    Text(
                        text = "Connection Type",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    ConnectionTypeSelector(
                        selected = uiState.connectionType,
                        onSelect = viewModel::updateConnectionType,
                    )

                    // Connection-type-specific fields
                    AnimatedContent(
                        targetState = uiState.connectionType,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "connection_type_fields",
                    ) { type ->
                        when (type) {
                            ConnectionType.PPPOE -> PppoeFields(
                                username = uiState.pppoeUsername,
                                password = uiState.pppoePassword,
                                onUsernameChange = viewModel::updatePppoeUsername,
                                onPasswordChange = viewModel::updatePppoePassword,
                            )
                            ConnectionType.STATIC_IP -> StaticIpFields(
                                ipAddress = uiState.staticIpAddress,
                                netmask = uiState.staticNetmask,
                                gateway = uiState.staticGateway,
                                onIpChange = viewModel::updateStaticIpAddress,
                                onNetmaskChange = viewModel::updateStaticNetmask,
                                onGatewayChange = viewModel::updateStaticGateway,
                            )
                            else -> DhcpPlaceholder()
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// Private sub-composables
// ---------------------------------------------------------------------------

/**
 * Device ID text field + "Verify Device" button + result chip.
 * Mirrors Flutter's device ID section in [InstallationPPOEConfigView].
 */
@Composable
private fun DeviceVerificationSection(
    deviceId: String,
    isVerifying: Boolean,
    isVerified: Boolean,
    errorText: String?,
    inventoryMac: String,
    inventoryType: Int,
    onDeviceIdChange: (String) -> Unit,
    onVerify: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = deviceId,
                onValueChange = onDeviceIdChange,
                label = { Text("Device ID / Serial Number") },
                singleLine = true,
                isError = errorText != null,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                enabled = !isVerifying && !isVerified,
            )
            OutlinedButton(
                onClick = onVerify,
                enabled = deviceId.isNotBlank() && !isVerifying && !isVerified,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .height(56.dp),
                shape = RoundedCornerShape(10.dp),
            ) {
                if (isVerifying) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text("Verify", fontSize = 14.sp)
                }
            }
        }

        // Error text below the field
        if (errorText != null) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
            )
        }

        // Verified: show router info chip + allow re-entry
        if (isVerified) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                    )
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        RoundedCornerShape(8.dp),
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Verified",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Device verified",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        val typeLabel = when (inventoryType) {
                            2 -> "GX"
                            1 -> "SY"
                            else -> "TP-Link"
                        }
                        Text(
                            text = "Type: $typeLabel  •  MAC: $inventoryMac",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                        )
                    }
                    // Allow re-entry
                    IconButton(
                        onClick = { onDeviceIdChange("") },
                        modifier = Modifier.size(24.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear device ID",
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Three-tab chip row to choose between PPPOE, Static IP, and DHCP. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConnectionTypeSelector(
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf(
            ConnectionType.PPPOE to "PPPOE",
            ConnectionType.STATIC_IP to "Static IP",
            ConnectionType.DHCP to "DHCP",
        ).forEach { (type, label) ->
            FilterChip(
                selected = selected == type,
                onClick = { onSelect(type) },
                label = { Text(label, fontSize = 13.sp) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** PPPOE username + password fields. Password has a show/hide toggle. */
@Composable
private fun PppoeFields(
    username: String,
    password: String,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = username,
            onValueChange = onUsernameChange,
            label = { Text("ISP Username") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
        )
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("ISP Password") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
        )
    }
}

/** Static IP address, subnet mask, and gateway fields. */
@Composable
private fun StaticIpFields(
    ipAddress: String,
    netmask: String,
    gateway: String,
    onIpChange: (String) -> Unit,
    onNetmaskChange: (String) -> Unit,
    onGatewayChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = ipAddress,
            onValueChange = onIpChange,
            label = { Text("IP Address") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
        )
        OutlinedTextField(
            value = netmask,
            onValueChange = onNetmaskChange,
            label = { Text("Subnet Mask") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
        )
        OutlinedTextField(
            value = gateway,
            onValueChange = onGatewayChange,
            label = { Text("Default Gateway") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
        )
    }
}

/** Shown when DHCP is selected — no manual fields needed. */
@Composable
private fun DhcpPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "DHCP will assign the IP automatically.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "No additional configuration required.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
