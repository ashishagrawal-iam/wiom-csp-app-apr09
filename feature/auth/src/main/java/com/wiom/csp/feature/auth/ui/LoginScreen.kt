package com.wiom.csp.feature.auth.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.feature.auth.viewmodel.AuthUiState
import com.wiom.csp.feature.auth.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onOtpSent: (phoneNumber: String) -> Unit,
    onLoginWithId: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var phone by remember { mutableStateOf("") }
    val isLoading = uiState is AuthUiState.Loading

    // Request POST_NOTIFICATIONS on Android 13+ when screen first appears.
    // CSPs need push alerts for task assignments — ask early so FCM works from first login.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { /* granted or denied — either way, proceed normally */ }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.OtpSent) {
            onOtpSent((uiState as AuthUiState.OtpSent).phoneNumber)
        }
    }

    val isPhoneValid = phone.length == 10 && phone.first().isDigit() && phone.first() != '0'

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WiomColors.bgScreen)
            .imePadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WiomSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(WiomSpacing.lg * 4))

            // Logo placeholder — replace with real Image(painter = painterResource(...)) when asset available
            Box(
                modifier = Modifier
                    .size(WiomSpacing.lg * 6)
                    .background(WiomColors.brandPrimary, RoundedCornerShape(WiomRadius.card)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "W",
                    color = WiomColors.textInverse,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(WiomSpacing.lg))

            Text(
                text = WiomLabels.get("auth.title"),
                style = WiomTextStyle.headerTitle,
                color = WiomColors.textPrimary,
            )

            Spacer(modifier = Modifier.height(WiomSpacing.xs))

            Text(
                text = WiomLabels.get("auth.tagline"),
                style = WiomTextStyle.body,
                color = WiomColors.textSecondary,
            )

            Spacer(modifier = Modifier.height(WiomSpacing.lg * 3))

            Text(
                text = WiomLabels.get("auth.phone.label"),
                style = WiomTextStyle.cta,
                color = WiomColors.textPrimary,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(WiomSpacing.sm))

            OutlinedTextField(
                value = phone,
                onValueChange = { input ->
                    if (input.length <= 10 && input.all { it.isDigit() }) {
                        phone = input
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = WiomLabels.get("auth.phone.hint"),
                        style = WiomTextStyle.body,
                        color = WiomColors.textHint,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = WiomColors.textHint,
                    )
                },
                isError = phone.isNotEmpty() && !isPhoneValid,
                supportingText = if (phone.isNotEmpty() && !isPhoneValid) {
                    { Text(WiomLabels.get("auth.phone.error.invalid"), color = WiomColors.stateNegative) }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(WiomRadius.chip),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WiomColors.strokeFocus,
                    unfocusedBorderColor = WiomColors.strokePrimary,
                    focusedContainerColor = WiomColors.inputFieldBg,
                    unfocusedContainerColor = WiomColors.inputFieldBg,
                ),
            )

            Spacer(modifier = Modifier.height(WiomSpacing.lg * 2))

            if (isPhoneValid) {
                Button(
                    onClick = { viewModel.sendOtp(phone) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(WiomSpacing.lg * 3 + WiomSpacing.sm),
                    enabled = !isLoading,
                    shape = RoundedCornerShape(WiomRadius.cta),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WiomColors.brandPrimary,
                        contentColor = WiomColors.textInverse,
                        disabledContainerColor = WiomColors.bgDisabled,
                    ),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(WiomSpacing.lg),
                            color = WiomColors.textInverse,
                            strokeWidth = WiomSpacing.xs,
                        )
                    } else {
                        Text(
                            text = WiomLabels.get("auth.otp.send"),
                            style = WiomTextStyle.cta,
                        )
                    }
                }
            }
        }

        // "Login with user ID" link — hidden for now, re-enable when ID login is ready
        // TextButton(
        //     onClick = onLoginWithId,
        //     modifier = Modifier
        //         .align(Alignment.BottomCenter)
        //         .navigationBarsPadding()
        //         .imePadding()
        //         .padding(bottom = WiomSpacing.lg),
        // ) {
        //     Text(
        //         text = WiomLabels.get("auth.login_with_id"),
        //         style = WiomTextStyle.ctaSecondary,
        //         color = WiomColors.brandPrimary,
        //     )
        // }
    }
}
