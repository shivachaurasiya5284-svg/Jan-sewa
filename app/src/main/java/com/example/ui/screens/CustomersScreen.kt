package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.CustomerSummary
import com.example.data.model.AppLanguage
import com.example.data.model.FormStatus
import com.example.data.model.PaymentMode
import com.example.data.model.ShopProfile
import com.example.localization.AppStrings
import com.example.localization.formatRupees
import com.example.localization.formatShortDate
import com.example.receipt.ReceiptShareHelper
import com.example.ui.components.BillRowCard
import com.example.ui.components.FormStatusBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.viewmodel.CustomerDetailState
import com.example.ui.viewmodel.CustomerFilter

@Composable
fun CustomersScreen(
    customers: List<CustomerSummary>,
    activeFilter: CustomerFilter,
    strings: AppStrings,
    onFilterChange: (CustomerFilter) -> Unit,
    onSelectCustomer: (Long) -> Unit,
    onAddCustomer: (CustomerEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ledger = LocalLedgerColors.current
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredCustomers = remember(customers, activeFilter, searchQuery) {
        customers.filter { c ->
            val filterMatch = when (activeFilter) {
                CustomerFilter.ALL -> true
                CustomerFilter.UDHAAR_ONLY -> c.pendingUdhaar > 0.01
                CustomerFilter.CLEAR_ONLY -> c.pendingUdhaar <= 0.01
            }
            val q = searchQuery.trim().lowercase()
            val queryMatch = q.isEmpty() ||
                c.name.lowercase().contains(q) ||
                c.phone.contains(q) ||
                c.village.lowercase().contains(q)
            filterMatch && queryMatch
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.customersTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("add_customer_button")
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.add)
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(strings.searchHint) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = activeFilter == CustomerFilter.ALL,
                        onClick = { onFilterChange(CustomerFilter.ALL) },
                        label = { Text("${strings.all} (${customers.size})") }
                    )
                    FilterChip(
                        selected = activeFilter == CustomerFilter.UDHAAR_ONLY,
                        onClick = { onFilterChange(CustomerFilter.UDHAAR_ONLY) },
                        label = {
                            val count = customers.count { it.pendingUdhaar > 0.01 }
                            Text("${strings.filterUdhaarOnly} ($count)")
                        }
                    )
                    FilterChip(
                        selected = activeFilter == CustomerFilter.CLEAR_ONLY,
                        onClick = { onFilterChange(CustomerFilter.CLEAR_ONLY) },
                        label = { Text(strings.filterClearOnly) }
                    )
                }
            }

            if (filteredCustomers.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = strings.emptyCustomersTitle,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = strings.emptyCustomersSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredCustomers, key = { it.id }) { customer ->
                    Card(
                        onClick = { onSelectCustomer(customer.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_card_${customer.id}"),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = customer.name.firstOrNull()?.uppercase() ?: "G",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = customer.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val meta = buildList {
                                        add(customer.phone)
                                        if (customer.village.isNotBlank()) add(customer.village)
                                    }.joinToString(" • ")
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${customer.billCount} Bills • ${formatRupees(customer.totalBilled)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (customer.pendingUdhaar > 0.01) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ledger.udhaarContainer
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(
                                            text = strings.udhaar,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ledger.onUdhaarContainer
                                        )
                                        Text(
                                            text = formatRupees(customer.pendingUdhaar),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = ledger.udhaar
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ledger.paidContainer
                                ) {
                                    Text(
                                        text = strings.clear,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ledger.onPaidContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        CustomerEditDialog(
            initial = null,
            strings = strings,
            onDismiss = { showAddDialog = false },
            onSave = {
                onAddCustomer(it)
                showAddDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailScreen(
    detail: CustomerDetailState,
    shopProfile: ShopProfile,
    strings: AppStrings,
    onBack: () -> Unit,
    onNewBillForCustomer: (CustomerSummary) -> Unit,
    onSelectBill: (Long) -> Unit,
    onRecordUdhaarPayment: (Double, PaymentMode, String) -> Unit,
    onUpdateCustomer: (CustomerEntity) -> Unit,
    onDeleteCustomer: (Long) -> Unit
) {
    BackHandler(onBack = onBack)

    val summary = detail.summary ?: return
    val context = LocalContext.current
    val ledger = LocalLedgerColors.current

    var showPaymentDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(summary.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.close)
                    }
                },
                actions = {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = strings.edit)
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = strings.delete,
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Summary Card
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = summary.phone,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = JetBrainsMonoFamily
                                    )
                                    if (summary.village.isNotBlank()) {
                                        Text(
                                            text = summary.village,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { ReceiptShareHelper.dialCustomer(context, summary.phone) }
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.call)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = strings.totalBilled,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        Text(
                                            text = formatRupees(summary.totalBilled),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (summary.pendingUdhaar > 0.01) ledger.udhaarContainer else ledger.paidContainer
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = strings.pendingBalance,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (summary.pendingUdhaar > 0.01) ledger.onUdhaarContainer else ledger.onPaidContainer
                                        )
                                        Text(
                                            text = formatRupees(summary.pendingUdhaar),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = if (summary.pendingUdhaar > 0.01) ledger.udhaar else ledger.paid
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onNewBillForCustomer(summary) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("customer_new_bill_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary
                                    )
                                ) {
                                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.newBill, maxLines = 1)
                                }

                                if (summary.pendingUdhaar > 0.01) {
                                    Button(
                                        onClick = { showPaymentDialog = true },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("record_udhaar_payment_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = ledger.paid)
                                    ) {
                                        Text(strings.recordPayment, maxLines = 1)
                                    }
                                }
                            }

                            if (summary.pendingUdhaar > 0.01) {
                                OutlinedButton(
                                    onClick = {
                                        ReceiptShareHelper.shareUdhaarReminder(
                                            context = context,
                                            customerName = summary.name,
                                            customerPhone = summary.phone,
                                            pendingAmount = summary.pendingUdhaar,
                                            shop = shopProfile
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("udhaar_whatsapp_reminder_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.sendReminder)
                                }
                            }
                        }
                    }
                }

                // Active Forms
                if (detail.applications.isNotEmpty()) {
                    item {
                        Text(
                            text = strings.activeForms,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    items(detail.applications, key = { "app_${it.id}" }) { app ->
                        val status = FormStatus.entries.firstOrNull { it.name == app.status } ?: FormStatus.APPLIED
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(app.serviceName, style = MaterialTheme.typography.titleSmall)
                                    if (app.referenceNumber.isNotBlank()) {
                                        Text(
                                            text = "ID: ${app.referenceNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                FormStatusBadge(status = status, strings = strings)
                            }
                        }
                    }
                }

                // Bill History
                if (detail.bills.isNotEmpty()) {
                    item {
                        Text(
                            text = strings.billHistory,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    items(detail.bills, key = { "bill_${it.bill.id}" }) { bwi ->
                        BillRowCard(
                            billWithItems = bwi,
                            strings = strings,
                            onClick = { onSelectBill(bwi.bill.id) },
                            onQuickPrint = {
                                ReceiptShareHelper.printReceipt(context, bwi, shopProfile)
                            }
                        )
                    }
                }

                // Udhaar Payment History
                if (detail.payments.isNotEmpty()) {
                    item {
                        Text(
                            text = strings.paymentHistory,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    items(detail.payments, key = { "pay_${it.id}" }) { pay ->
                        val mode = PaymentMode.entries.firstOrNull { it.name == pay.paymentMode } ?: PaymentMode.CASH
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = mode.label(shopProfile.language),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = formatShortDate(pay.paidAt),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (pay.note.isNotBlank()) {
                                        Text(
                                            text = pay.note,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                                Text(
                                    text = "+${formatRupees(pay.amount)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = ledger.paid
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPaymentDialog) {
        RecordUdhaarPaymentDialog(
            pendingAmount = summary.pendingUdhaar,
            language = shopProfile.language,
            strings = strings,
            onDismiss = { showPaymentDialog = false },
            onConfirm = { amount, mode, note ->
                onRecordUdhaarPayment(amount, mode, note)
                showPaymentDialog = false
            }
        )
    }

    if (showEditDialog) {
        CustomerEditDialog(
            initial = CustomerEntity(
                id = summary.id,
                name = summary.name,
                phone = summary.phone,
                village = summary.village,
                notes = summary.notes,
                createdAt = summary.createdAt
            ),
            strings = strings,
            onDismiss = { showEditDialog = false },
            onSave = {
                onUpdateCustomer(it)
                showEditDialog = false
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(strings.delete) },
            text = { Text("${summary.name} (${summary.phone})") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteCustomer(summary.id)
                        onBack()
                    }
                ) {
                    Text(strings.delete, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun RecordUdhaarPaymentDialog(
    pendingAmount: Double,
    language: AppLanguage,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirm: (Double, PaymentMode, String) -> Unit
) {
    var amountText by remember {
        mutableStateOf(
            if (pendingAmount % 1.0 == 0.0) pendingAmount.toLong().toString() else pendingAmount.toString()
        )
    }
    var mode by remember { mutableStateOf(PaymentMode.CASH) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.recordPayment) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.pendingBalance}: ${formatRupees(pendingAmount)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(
                        onClick = {
                            amountText = if (pendingAmount % 1.0 == 0.0) {
                                pendingAmount.toLong().toString()
                            } else pendingAmount.toString()
                        }
                    ) {
                        Text(strings.settleFullBtn)
                    }
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(strings.setlleAmountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("udhaar_amount_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(PaymentMode.CASH, PaymentMode.UPI).forEach { pm ->
                        FilterChip(
                            selected = mode == pm,
                            onClick = { mode = pm },
                            label = { Text(pm.label(language)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("${strings.notes} (${strings.optional})") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (amt > 0.0) {
                        onConfirm(amt.coerceAtMost(pendingAmount), mode, note)
                    }
                },
                modifier = Modifier.testTag("confirm_udhaar_payment_button")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
private fun CustomerEditDialog(
    initial: CustomerEntity?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (CustomerEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var village by remember { mutableStateOf(initial?.village ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.addNewCustomer else strings.edit) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.customerName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(strings.customerPhone) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it },
                    label = { Text(strings.villageAddress) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.trim().length >= 6) {
                        onSave(
                            (initial ?: CustomerEntity(name = "", phone = "")).copy(
                                name = name.trim(),
                                phone = phone.trim(),
                                village = village.trim()
                            )
                        )
                    }
                }
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
