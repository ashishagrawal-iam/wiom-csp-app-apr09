package com.wiom.csp.feature.auth.ui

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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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
fun IdLoginScreen(
    viewModel: AuthViewModel,
    onVerified: () -> Unit,
    onBackToOtp: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var userId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val isLoading = uiState is AuthUiState.Loading

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Verified) onVerified()
    }

    val canSubmit = userId.isNotBlank() && password.isNotBlank()
    val errorMessage = (uiState as? AuthUiState.Error)?.message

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

            Spacer(modifier = Modifier.height(WiomSpacing.lg * 3))

            // User ID field
            Text(
                text = WiomLabels.get("auth.id.label"),
                style = WiomTextStyle.cta,
                color = WiomColors.textPrimary,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(WiomSpacing.sm))

            OutlinedTextField(
                value = userId,
                onValueChange = {
                    userId = it
                    if (errorMessage != null) viewModel.resetError()
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = WiomLabels.get("auth.id.hint"),
                        style = WiomTextStyle.body,
                        color = WiomColors.textHint,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = WiomColors.textHint,
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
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

            Spacer(modifier = Modifier.height(WiomSpacing.lg))

            // Password field
            Text(
                text = WiomLabels.get("auth.password.label"),
                style = WiomTextStyle.cta,
                color = WiomColors.textPrimary,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(WiomSpacing.sm))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    if (errorMessage != null) viewModel.resetError()
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = WiomLabels.get("auth.password.hint"),
                        style = WiomTextStyle.body,
                        color = WiomColors.textHint,
                    )
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = WiomColors.textHint,
                        )
                    }
                },
                isError = errorMessage != null,
                supportingText = if (errorMessage != null) {
                    { Text(errorMessage, color = WiomColors.stateNegative) }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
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

            Button(
                onClick = { viewModel.loginWithId(userId.trim(), password) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(WiomSpacing.lg * 3 + WiomSpacing.sm),
                enabled = canSubmit && !isLoading,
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
                        text = WiomLabels.get("auth.id.login.cta"),
                        style = WiomTextStyle.cta,
                    )
                }
            }
        }

        TextButton(
            onClick = onBackToOtp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = WiomSpacing.lg),
        ) {
            Text(
                text = WiomLabels.get("auth.id.back_to_otp"),
                style = WiomTextStyle.ctaSecondary,
                color = WiomColors.brandPrimary,
            )
        }
    }
}
