package com.wiom.csp.feature.auth.ui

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.feature.auth.viewmodel.AuthUiState
import com.wiom.csp.feature.auth.viewmodel.AuthViewModel

private const val OTP_LENGTH = 6

@Composable
fun OtpScreen(
    phoneNumber: String,
    viewModel: AuthViewModel,
    onVerified: () -> Unit,
    onChangeNumber: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var otp by remember { mutableStateOf("") }
    val isLoading = uiState is AuthUiState.Loading
    val isError = uiState is AuthUiState.Error

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Verified) onVerified()
    }

    // Auto-verify when all 4 digits are entered
    LaunchedEffect(otp) {
        if (otp.length == OTP_LENGTH && !isLoading) {
            viewModel.verifyOtp(phoneNumber, otp)
        }
    }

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

            // Logo placeholder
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
                text = "${WiomLabels.get("auth.otp.label")} +91 $phoneNumber",
                style = WiomTextStyle.cta,
                color = WiomColors.textPrimary,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(WiomSpacing.lg))

            // 4-box OTP input
            BasicTextField(
                value = otp,
                onValueChange = { input ->
                    if (input.length <= OTP_LENGTH && input.all { it.isDigit() }) {
                        if (isError) viewModel.resetError()
                        otp = input
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                enabled = !isLoading,
                decorationBox = {
                    OtpBoxRow(otp = otp, isError = isError, isLoading = isLoading)
                },
            )

            if (isError) {
                Spacer(modifier = Modifier.height(WiomSpacing.sm))
                Text(
                    text = WiomLabels.get("auth.otp.wrong"),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.stateNegative,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(WiomSpacing.lg * 2))

            if (otp.length == OTP_LENGTH) {
                Button(
                    onClick = { viewModel.verifyOtp(phoneNumber, otp) },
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
                            text = WiomLabels.get("auth.otp.verify"),
                            style = WiomTextStyle.cta,
                        )
                    }
                }
            }

            if (isLoading) {
                Spacer(modifier = Modifier.height(WiomSpacing.md))
                Text(
                    text = WiomLabels.get("auth.otp.loading"),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )
            }
        }

        // "Change Number" link at bottom
        TextButton(
            onClick = {
                otp = ""
                onChangeNumber()
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = WiomSpacing.lg),
        ) {
            Text(
                text = WiomLabels.get("auth.otp.change_number"),
                style = WiomTextStyle.ctaSecondary,
                color = WiomColors.brandPrimary,
            )
        }
    }
}

@Composable
private fun OtpBoxRow(otp: String, isError: Boolean, isLoading: Boolean) {
    val boxSize = 44.dp
    val boxHeight = 52.dp

    Row(
        horizontalArrangement = Arrangement.spacedBy(WiomSpacing.md),
    ) {
        repeat(OTP_LENGTH) { index ->
            val char = otp.getOrNull(index)
            val isFocused = otp.length == index
            val borderColor = when {
                isError -> WiomColors.stateNegative
                isFocused && !isLoading -> WiomColors.strokeFocus
                else -> WiomColors.strokePrimary
            }

            Box(
                modifier = Modifier
                    .width(boxSize)
                    .height(boxHeight)
                    .background(WiomColors.inputFieldBg, RoundedCornerShape(WiomRadius.chip))
                    .border(
                        width = if (isFocused) 2.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(WiomRadius.chip),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = char?.toString() ?: "",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WiomColors.textPrimary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
