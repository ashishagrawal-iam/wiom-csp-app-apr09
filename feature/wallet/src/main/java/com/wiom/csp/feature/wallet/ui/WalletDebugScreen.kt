package com.wiom.csp.feature.wallet.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.composables.ModuleHeader
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.wallet.WalletState
import com.wiom.csp.feature.wallet.viewmodel.WalletViewModel

/**
 * Debug panel for testing all wallet scenarios.
 * Debug builds only — hidden behind long-press on header.
 */
@Composable
fun WalletDebugScreen(
    viewModel: WalletViewModel,
    onBack: () -> Unit,
) {
    var selectedState by remember { mutableStateOf(WalletState.ACTIVE) }
    var isAdmin by remember { mutableStateOf(false) }
    var hasBank by remember { mutableStateOf(true) }
    var balance by remember { mutableStateOf(12640L) }
    var ctaMode by remember { mutableStateOf("ENABLED") }

    Scaffold(
        topBar = { ModuleHeader(title = "Wallet Debug Panel", onBackClick = onBack) },
        containerColor = WiomColors.bgScreen,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(WiomSpacing.lg),
        ) {
            // Section: Wallet State
            SectionLabel("Wallet State")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm),
            ) {
                WalletState.entries.forEach { state ->
                    FilterChip(
                        selected = selectedState == state,
                        onClick = { selectedState = state },
                        label = { Text(state.name, style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Role
            SectionLabel("Role")
            Row(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                FilterChip(
                    selected = !isAdmin,
                    onClick = { isAdmin = false },
                    label = { Text("Owner", style = WiomTextStyle.bodySmall) },
                )
                FilterChip(
                    selected = isAdmin,
                    onClick = { isAdmin = true },
                    label = { Text("Admin", style = WiomTextStyle.bodySmall) },
                )
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Bank Account
            SectionLabel("Bank Account")
            Row(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                FilterChip(
                    selected = hasBank,
                    onClick = { hasBank = true },
                    label = { Text("Has Account", style = WiomTextStyle.bodySmall) },
                )
                FilterChip(
                    selected = !hasBank,
                    onClick = { hasBank = false },
                    label = { Text("No Account", style = WiomTextStyle.bodySmall) },
                )
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Balance
            SectionLabel("Balance (paise)")
            Row(horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm)) {
                listOf(0L, 500000L, 1264000L, 5000000L).forEach { amt ->
                    FilterChip(
                        selected = balance == amt,
                        onClick = { balance = amt },
                        label = { Text("₹${amt / 100}", style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: CTA Eligibility
            SectionLabel("Withdraw CTA")
            val ctaModes = listOf("ENABLED", "NO_BALANCE", "NO_BANK", "WINDOW_CLOSED", "LIMIT_REACHED")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(WiomSpacing.xs),
            ) {
                ctaModes.take(3).forEach { mode ->
                    FilterChip(
                        selected = ctaMode == mode,
                        onClick = { ctaMode = mode },
                        label = { Text(mode.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(WiomSpacing.xs),
            ) {
                ctaModes.drop(3).forEach { mode ->
                    FilterChip(
                        selected = ctaMode == mode,
                        onClick = { ctaMode = mode },
                        label = { Text(mode.replace("_", "\n"), style = WiomTextStyle.bodySmall) },
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Section: Trigger Events
            SectionLabel("Trigger Events")
            val events = listOf(
                "Credit Arrived" to "credit_arrived",
                "Withdrawal Completed" to "withdrawal_completed",
                "Withdrawal Failed" to "withdrawal_failed",
                "Posture → HOLD" to "posture_hold",
                "Posture → FROZEN" to "posture_frozen",
                "Posture → ACTIVE (recovery)" to "posture_active",
                "Settlement Started" to "settlement_started",
                "Exit Completed" to "exit_completed",
                "Bank Verification Failed" to "bank_verification_failed",
            )
            events.forEach { (label, eventId) ->
                OutlinedButton(
                    onClick = { viewModel.triggerDebugEvent(eventId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = WiomSpacing.xxs),
                ) {
                    Text(label, style = WiomTextStyle.body, color = WiomColors.textPrimary)
                }
            }

            Spacer(Modifier.height(WiomSpacing.xl))

            // Apply button
            Button(
                onClick = {
                    viewModel.applyDebugConfig(
                        walletState = selectedState,
                        isAdmin = isAdmin,
                        hasBank = hasBank,
                        balancePaise = balance,
                        ctaMode = ctaMode,
                    )
                    onBack()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = WiomColors.brandPrimary,
                    contentColor = WiomColors.textOnBrand,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text("Apply & Return to Wallet", style = WiomTextStyle.cta)
            }

            Spacer(Modifier.height(WiomSpacing.lg))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = WiomTextStyle.batchCount,
        color = WiomColors.textPrimary,
        modifier = Modifier.padding(bottom = WiomSpacing.sm),
    )
}
