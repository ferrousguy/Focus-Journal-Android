package io.adapty.focusjournal.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.app.Activity
import com.adapty.Adapty
import com.adapty.models.AdaptyPaywall
import com.adapty.models.AdaptyPaywallProduct
import com.adapty.models.AdaptyPurchaseParameters
import com.adapty.models.AdaptyPurchaseResult
import com.adapty.utils.AdaptyResult
import io.adapty.focusjournal.utils.AppConstants
import io.adapty.focusjournal.viewmodel.ProfileManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallScreen(
    profileManager: ProfileManager,
    onDismiss: () -> Unit,
    onPurchaseSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var products by remember { mutableStateOf<List<AdaptyPaywallProduct>>(emptyList()) }
    var isLoadingPaywall by remember { mutableStateOf(true) }

    // Fetch paywall and products on component load
    LaunchedEffect(Unit) {
        Adapty.getPaywall(AppConstants.Adapty.PLACEMENT_ID, locale = "en") { result ->
            when (result) {
                is AdaptyResult.Success -> {
                    val fetchedPaywall = result.value

                    // Fetch products for this paywall
                    Adapty.getPaywallProducts(fetchedPaywall) { productsResult ->
                        when (productsResult) {
                            is AdaptyResult.Success -> {
                                products = productsResult.value
                                isLoadingPaywall = false
                            }
                            is AdaptyResult.Error -> {
                                errorMessage = "Failed to load products: ${productsResult.error.message}"
                                isLoadingPaywall = false
                            }
                        }
                    }
                }
                is AdaptyResult.Error -> {
                    errorMessage = "Failed to load paywall: ${result.error.message}"
                    isLoadingPaywall = false
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Top Bar
        TopAppBar(
            title = { Text("Premium Features") },
            navigationIcon = {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Premium Icon
            Icon(
                Icons.Default.Star,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            // Title
            Text(
                text = "Unlock Premium Features",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            // Features List
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FeatureItem(
                    icon = Icons.Default.List,
                    title = "Journal History",
                    description = "Access all your past journal entries anytime"
                )
                
                FeatureItem(
                    icon = Icons.Default.Star,
                    title = "Premium Support",
                    description = "Get priority customer support"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Products Section
            if (isLoadingPaywall) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (products.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    products.forEach { product ->
                        ProductButton(
                            product = product,
                            isLoading = isLoading,
                            onClick = {
                                scope.launch {
                                    isLoading = true
                                    errorMessage = null

                                    try {
                                        val activity = context as Activity
                                        val params = AdaptyPurchaseParameters.Builder().build()
                                        Adapty.makePurchase(activity, product, params) { result ->
                                            scope.launch {
                                                when (result) {
                                                    is AdaptyResult.Success -> {
                                                        when (val purchaseResult = result.value) {
                                                            is AdaptyPurchaseResult.Success -> {
                                                                val profile = purchaseResult.profile
                                                                // Notify ProfileManager of successful subscription
                                                                profileManager.subscriptionPurchased(profile)
                                                                // Navigate away from paywall
                                                                onPurchaseSuccess()
                                                            }
                                                            is AdaptyPurchaseResult.UserCanceled -> {
                                                                errorMessage = "Purchase was canceled"
                                                            }
                                                            is AdaptyPurchaseResult.Pending -> {
                                                                errorMessage = "Purchase is pending"
                                                            }
                                                        }
                                                    }
                                                    is AdaptyResult.Error -> {
                                                        errorMessage = "Purchase failed: ${result.error.message}"
                                                    }
                                                }
                                                isLoading = false
                                            }
                                        }
                                    } catch (e: Exception) {
                                        errorMessage = "Purchase failed: ${e.message}"
                                        isLoading = false
                                    }
                                }
                            }
                        )
                    }
                }
            } else {
                Text(
                    text = "No products available",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Restore Button (Placeholder)
            TextButton(
                onClick = {
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        
                        // TODO: Implement actual restore logic with correct API
                        kotlinx.coroutines.delay(1000)
                        
                        // For demo purposes
                        errorMessage = "No purchases to restore"
                        isLoading = false
                    }
                },
                enabled = !isLoading
            ) {
                Text("Restore Purchases")
            }

            // Error Message
            errorMessage?.let { message ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Terms and Privacy (placeholder)
            Text(
                text = "By purchasing, you agree to our Terms of Service and Privacy Policy",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun FeatureItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ProductButton(
    product: AdaptyPaywallProduct,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Button(
            onClick = onClick,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = product.localizedTitle ?: product.vendorProductId,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    product.price?.localizedString?.let { price ->
                        Text(
                            text = price,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }
    }
}