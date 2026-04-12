package com.wiom.csp.feature.installation.ui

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wiom.csp.feature.installation.viewmodel.InstallationViewModel

private const val HAPPY_CODE_LENGTH = 4

/**
 * Step 7 of the installation flow — Happy Code Entry.
 *
 * Mirrors Flutter [InstallationAskOTPView]:
 *  - Customer enters a 4-digit code sent to them by Wiom.
 *  - Auto-submits once all 4 digits are entered (via [InstallationViewModel.onHappyCodeChanged]).
 *  - Shows inline error text when the server rejects the code; clears input for retry.
 *  - On success emits [InstallationEvent.NavigateToRating].
 *
 * "Skip" in the AppBar advances to the rating screen without verifying the code.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HappyCodeScreen(
    viewModel: InstallationViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Installation — Step 8b of 9", fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        viewModel.skipStep(InstallationEvent.NavigateToRating)
                    }) { Text("Skip") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(52.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Enter the Happy Code",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Ask the customer to enter the 4-digit code sent to their mobile number.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
            )

            Spacer(modifier = Modifier.height(36.dp))

            // 4-box PIN entry backed by a hidden BasicTextField
            BasicTextField(
                value = uiState.happyCode,
                onValueChange = { input ->
                    if (input.length <= HAPPY_CODE_LENGTH && input.all { it.isDigit() }) {
                        viewModel.onHappyCodeChanged(input)
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                enabled = !uiState.isSubmitting,
                decorationBox = {
                    HappyCodeBoxRow(
                        code      = uiState.happyCode,
                        isError   = uiState.happyCodeError,
                        isLoading = uiState.isSubmitting,
                    )
                },
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.happyCodeError) {
                Text(
                    text = "This Happy Code is incorrect. Ask the customer to check and re-enter.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (uiState.isSubmitting) {
                Spacer(modifier = Modifier.height(20.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 3.dp,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Verifying…",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun HappyCodeBoxRow(code: String, isError: Boolean, isLoading: Boolean) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Centre the boxes by adding flexible spacers on each side
        Spacer(modifier = Modifier.weight(1f))
        repeat(HAPPY_CODE_LENGTH) { index ->
            val char = code.getOrNull(index)
            val isFocused = code.length == index && !isLoading
            val borderColor = when {
                isError   -> MaterialTheme.colorScheme.error
                isFocused -> MaterialTheme.colorScheme.primary
                else      -> MaterialTheme.colorScheme.outline
            }
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(64.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                    .border(
                        width = if (isFocused) 2.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(10.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isLoading && char != null) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    Text(
                        text = char?.toString() ?: "",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}
