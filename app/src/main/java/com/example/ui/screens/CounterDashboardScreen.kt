package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.BillWithItems
import com.example.data.local.entity.DashboardMetrics
import com.example.data.model.ShopProfile
import com.example.localization.AppStrings
import com.example.localization.formatRupees
import com.example.receipt.ReceiptShareHelper
import com.example.ui.components.BillRowCard
import com.example.ui.components.LanguageSwitchChip
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalLedgerColors

@Composable
fun CounterDashboardScreen(
    shopProfile: ShopProfile,
    metrics: DashboardMetrics,
    bills: List<BillWithItems>,
    strings: AppStrings,
    onCycleLanguage: () -> Unit,
    onOpenShopSetup: () -> Unit,
    onOpenNewBill: () -> Unit,
    onOpenUdhaarTab: () -> Unit,
    onOpenFormsTab: () -> Unit,
    onOpenRatesTab: () -> Unit,
    onSelectBill: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val ledger = LocalLedgerColors.current
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }

    val filteredBills = remember(bills, searchQuery) {
        if (searchQuery.isBlank()) bills
        else {
            val q = searchQuery.trim().lowercase()
            bills.filter { bwi ->
                bwi.bill.customerNameSnapshot.lowercase().contains(q) ||
                    bwi.bill.customerPhoneSnapshot.contains(q) ||
                    bwi.bill.invoiceNumber.lowercase().contains(q) ||
                    bwi.items.any { it.serviceName.lowercase().contains(q) }
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = onOpenShopSetup,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ) {
                            Box(
                                modifier = Modifier.size(52.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_shop_logo),
                                    contentDescription = strings.shopDetailsHeader,
                                    modifier = Modifier.padding(5.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = shopProfile.shopName,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sub = buildList {
                                if (shopProfile.cscId.isNotBlank()) add("CSC: ${shopProfile.cscId}")
                                if (shopProfile.phone.isNotBlank()) add(shopProfile.phone)
                            }.joinToString(" • ").ifBlank { strings.todaySummary }
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    LanguageSwitchChip(
                        language = shopProfile.language,
                        onClick = onCycleLanguage
                    )
                }
            }

            // Hero Counter Summary Card (Civic Indigo gradient + Warm Saffron strip)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(ledger.heroStart, ledger.heroEnd)
                                    )
                                )
                                .padding(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column {
                                        Text(
                                            text = strings.todayCollection,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = formatRupees(metrics.todayPaid),
                                            style = MaterialTheme.typography.displaySmall,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = Color.White
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.16f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.End
                                        ) {
                                            Text(
                                                text = "${metrics.todayBillsCount}",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontFamily = JetBrainsMonoFamily,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = strings.billsToday,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.88f)
                                            )
                                        }
                                    }
                                }

                                // Split KPI pills inside hero
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        onClick = onOpenUdhaarTab,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("hero_udhaar_card"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.White.copy(alpha = 0.13f)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = strings.totalPendingUdhaar,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFFFFD8B5),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = formatRupees(metrics.totalPendingUdhaar),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontFamily = JetBrainsMonoFamily,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${metrics.udhaarCustomerCount} ${strings.pendingCustomersSuffix}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.8f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Surface(
                                        onClick = onOpenFormsTab,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("hero_forms_card"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.White.copy(alpha = 0.13f)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = strings.activeForms,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFFA7F3D0),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = "${metrics.activeFormsCount}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontFamily = JetBrainsMonoFamily,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${metrics.readyFormsCount} ${strings.readyForPickupSuffix}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.8f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        // Saffron accent stripe
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                    }
                }
            }

            // Shop setup prompt if phone not yet set
            if (shopProfile.phone.isBlank()) {
                item {
                    Surface(
                        onClick = onOpenShopSetup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_shop_banner"),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Storefront,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.setupShopBannerTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = strings.setupShopBannerSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Actions Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.quickActions,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionPill(
                            icon = Icons.Default.ReceiptLong,
                            label = strings.newBill,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            onClick = onOpenNewBill,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_new_bill_button")
                        )
                        QuickActionPill(
                            icon = Icons.Default.AccountBalanceWallet,
                            label = strings.udhaarListBtn,
                            containerColor = ledger.udhaarContainer,
                            contentColor = ledger.onUdhaarContainer,
                            onClick = onOpenUdhaarTab,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_udhaar_button")
                        )
                        QuickActionPill(
                            icon = Icons.Default.AssignmentTurnedIn,
                            label = strings.pendingFormsBtn,
                            containerColor = ledger.paidContainer,
                            contentColor = ledger.onPaidContainer,
                            onClick = onOpenFormsTab,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_forms_button")
                        )
                        QuickActionPill(
                            icon = Icons.Default.ListAlt,
                            label = strings.serviceRatesBtn,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            onClick = onOpenRatesTab,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_rates_button")
                        )
                    }
                }
            }

            // Recent Bills Header & Search
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.recentBills,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (bills.size > 2) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(strings.searchHint) },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null)
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium
                        )
                    }
                }
            }

            if (filteredBills.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_counter_1797438617632),
                                contentDescription = strings.emptyBillsTitle,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(MaterialTheme.shapes.medium),
                                contentScale = ContentScale.Crop
                            )
                            Text(
                                text = strings.emptyBillsTitle,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = strings.emptyBillsSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredBills, key = { it.bill.id }) { billWithItems ->
                    BillRowCard(
                        billWithItems = billWithItems,
                        strings = strings,
                        onClick = { onSelectBill(billWithItems.bill.id) },
                        onQuickPrint = {
                            ReceiptShareHelper.printReceipt(context, billWithItems, shopProfile)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
