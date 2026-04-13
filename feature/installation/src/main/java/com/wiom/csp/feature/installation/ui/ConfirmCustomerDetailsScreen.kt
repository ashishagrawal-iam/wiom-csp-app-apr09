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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wiom.csp.feature.installation.viewmodel.InstallationViewModel

/**
 * Step 4 of the installation flow — Confirm Customer Details.
 *
 * UI behaviour mirrors the Flutter [ConfirmCustomerDetailsView]:
 * - Customer name, address, and mobile number are displayed in a summary card.
 * - Details are fetched on first entry via [InstallationViewModel.loadCustomerDetails];
 *   a loading indicator is shown while the fetch is in flight.
 * - The "Proceed to Router Setup" CTA navigates to the Router Config screen (Step 5)
 *   via [InstallationViewModel.proceedToRouterConfig].
 *
 * No API step-close is needed for this screen — it is purely informational.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmCustomerDetailsScreen(
    viewModel: InstallationViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Load customer details exactly once when the screen enters composition.
    LaunchedEffect(Unit) {
        viewModel.loadCustomerDetails()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Installation — Step 4 of 5", fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel")
                    }
                },
                actions = {
//                    TextButton(onClick = {
//                        viewModel.skipStep(InstallationEvent.NavigateToRouterConfig)
//                    }) { Text("Next") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            )
        },
        bottomBar = {
            Button(
                onClick = viewModel::proceedToRouterConfig,
                enabled = !uiState.isCustomerDetailsLoading && !uiState.isSubmitting,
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
                Text(
                    text = "Proceed to Router Setup",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Customer Details",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (uiState.isCustomerDetailsLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                CustomerDetailsCard(
                    name = uiState.customerName,
                    address = uiState.customerAddress,
                    mobile = viewModel.customerMobile,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// Private sub-composables
// ---------------------------------------------------------------------------

/**
 * Bordered card showing the three customer attributes: name, address, mobile.
 * Rows are separated by hairline dividers.
 */
@Composable
private fun CustomerDetailsCard(
    name: String,
    address: String,
    mobile: String,
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        CustomerDetailRow(
            icon = Icons.Default.Person,
            iconDescription = "Customer name",
            label = name.ifBlank { "—" },
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
        )

        CustomerDetailRow(
            icon = Icons.Default.LocationOn,
            iconDescription = "Address",
            label = address.ifBlank { "—" },
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
        )

        CustomerDetailRow(
            icon = Icons.Default.Phone,
            iconDescription = "Mobile",
            label = mobile.ifBlank { "—" },
        )
    }
}

/** A single row inside [CustomerDetailsCard] with a leading icon. */
@Composable
private fun CustomerDetailRow(
    icon: ImageVector,
    iconDescription: String,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = iconDescription,
            modifier = Modifier
                .size(24.dp)
                .padding(top = 2.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = label,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}
