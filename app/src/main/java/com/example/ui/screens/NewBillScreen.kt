package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CustomerSummary
import com.example.data.local.entity.ServiceRateEntity
import com.example.data.model.AppLanguage
import com.example.data.model.PaymentMode
import com.example.data.model.ServiceCategory
import com.example.localization.AppStrings
import com.example.localization.formatRupees
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.viewmodel.BillingDraftState
import com.example.ui.viewmodel.BillingViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NewBillScreen(
    draft: BillingDraftState,
    customers: List<CustomerSummary>,
    services: List<ServiceRateEntity>,
    language: AppLanguage,
    strings: AppStrings,
    billingViewModel: BillingViewModel,
    onBack: () -> Unit,
    onBillCreated: (Long) -> Unit
) {
    BackHandler(onBack = onBack)

    var showCustomItemDialog by remember { mutableStateOf(false) }
    var editingPriceLineId by remember { mutableStateOf<String?>(null) }
    val ledger = LocalLedgerColors.current

    val filteredCustomers = remember(customers, draft.customerSearchQuery) {
        if (draft.customerSearchQuery.isBlank()) customers.take(8)
        else {
            val q = draft.customerSearchQuery.trim().lowercase()
            customers.filter {
                it.name.lowercase().contains(q) || it.phone.contains(q)
            }.take(8)
        }
    }

    val filteredServices = remember(services, draft.selectedCategory, draft.serviceSearchQuery) {
        services.filter { svc ->
            val catMatch = draft.selectedCategory == null || svc.category == draft.selectedCategory.name
            val q = draft.serviceSearchQuery.trim().lowercase()
            val queryMatch = q.isEmpty() ||
                svc.nameEn.lowercase().contains(q) ||
                svc.nameHi.lowercase().contains(q)
            catMatch && queryMatch
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.createNewBill) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("billing_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.cancel
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (draft.validationError != null) {
                        Text(
                            text = draft.validationError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = strings.totalAmount,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatRupees(draft.totalAmount),
                                style = MaterialTheme.typography.headlineSmall,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            )
                            if (draft.pendingUdhaar > 0.01) {
                                Text(
                                    text = "${strings.remainingUdhaar}: ${formatRupees(draft.pendingUdhaar)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ledger.udhaar,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Button(
                            onClick = {
                                billingViewModel.submitBill(
                                    noCustomerMsg = strings.billValidationNoCustomer,
                                    noItemsMsg = strings.billValidationNoItems,
                                    onBillCreated = onBillCreated
                                )
                            },
                            enabled = !draft.isSaving,
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("save_bill_button"),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Text(
                                text = strings.generateBillBtn,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Step 1: Customer Selection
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
                                Text(
                                    text = strings.stepCustomer,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (customers.isNotEmpty()) {
                                    TextButton(
                                        onClick = {
                                            if (draft.isAddingNewCustomer) {
                                                customers.firstOrNull()?.let { billingViewModel.selectExistingCustomer(it) }
                                            } else {
                                                billingViewModel.switchToNewCustomerMode()
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (draft.isAddingNewCustomer) strings.all else strings.addNewCustomer)
                                    }
                                }
                            }

                            if (customers.isNotEmpty() && !draft.isAddingNewCustomer) {
                                OutlinedTextField(
                                    value = draft.customerSearchQuery,
                                    onValueChange = billingViewModel::updateCustomerSearch,
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text(strings.selectOrAddCustomer) },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.medium
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    filteredCustomers.forEach { customer ->
                                        val isSelected = draft.selectedCustomer?.id == customer.id
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { billingViewModel.selectExistingCustomer(customer) },
                                            label = { Text("${customer.name} (${customer.phone})") },
                                            leadingIcon = if (isSelected) {
                                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                            } else null
                                        )
                                    }
                                }
                            }

                            if (draft.isAddingNewCustomer || draft.selectedCustomer == null) {
                                OutlinedTextField(
                                    value = draft.newCustomerName,
                                    onValueChange = { billingViewModel.updateNewCustomerFields(name = it) },
                                    label = { Text(strings.customerName) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("billing_customer_name_input")
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = draft.newCustomerPhone,
                                        onValueChange = { billingViewModel.updateNewCustomerFields(phone = it) },
                                        label = { Text(strings.customerPhone) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("billing_customer_phone_input")
                                    )
                                    OutlinedTextField(
                                        value = draft.newCustomerVillage,
                                        onValueChange = { billingViewModel.updateNewCustomerFields(village = it) },
                                        label = { Text(strings.villageAddress) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Step 2: Services Rate Catalog Picker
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
                                Text(
                                    text = strings.stepServices,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                OutlinedButton(
                                    onClick = { showCustomItemDialog = true },
                                    modifier = Modifier.testTag("add_custom_item_button")
                                ) {
                                    Text(strings.customItem)
                                }
                            }

                            OutlinedTextField(
                                value = draft.serviceSearchQuery,
                                onValueChange = billingViewModel::updateServiceSearch,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text(strings.searchHint) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = draft.selectedCategory == null,
                                    onClick = { billingViewModel.selectCategory(null) },
                                    label = { Text(strings.all) }
                                )
                                ServiceCategory.entries.forEach { cat ->
                                    FilterChip(
                                        selected = draft.selectedCategory == cat,
                                        onClick = {
                                            billingViewModel.selectCategory(
                                                if (draft.selectedCategory == cat) null else cat
                                            )
                                        },
                                        label = { Text(strings.categoryLabel(cat)) }
                                    )
                                }
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                filteredServices.forEach { svc ->
                                    val label = if (language == AppLanguage.HINDI) svc.nameHi else svc.nameEn
                                    Surface(
                                        onClick = { billingViewModel.addServiceToCart(svc, language) },
                                        modifier = Modifier.testTag("service_chip_${svc.id}"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                        border = BorderStroke(
                                            1.dp,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primary
                                            ) {
                                                Text(
                                                    text = formatRupees(svc.defaultPrice),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontFamily = JetBrainsMonoFamily
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Cart Items
                if (draft.cartLines.isNotEmpty()) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = strings.cartSummary,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                draft.cartLines.forEachIndexed { idx, line ->
                                    if (idx > 0) HorizontalDivider()
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = line.serviceName,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            TextButton(
                                                onClick = { editingPriceLineId = line.tempId },
                                                contentPadding = PaddingValues(0.dp)
                                            ) {
                                                Text(
                                                    text = "${formatRupees(line.unitPrice)} / unit (${strings.edit})",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { billingViewModel.decrementLine(line.tempId) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Remove,
                                                    contentDescription = "Decrease quantity"
                                                )
                                            }
                                            Text(
                                                text = "${line.quantity}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontFamily = JetBrainsMonoFamily,
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            )
                                            IconButton(
                                                onClick = { billingViewModel.incrementLine(line.tempId) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Increase quantity"
                                                )
                                            }
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = formatRupees(line.lineTotal),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontFamily = JetBrainsMonoFamily,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Step 3: Payment Mode, Paid Amount & Form Tracking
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
                            Text(
                                text = strings.paymentMode,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PaymentMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = draft.paymentMode == mode,
                                        onClick = { billingViewModel.selectPaymentMode(mode) },
                                        label = { Text(mode.label(language)) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = draft.paidAmountText,
                                onValueChange = billingViewModel::updatePaidAmountText,
                                label = { Text(strings.amountPaidLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("billing_paid_amount_input")
                            )

                            OutlinedTextField(
                                value = draft.notes,
                                onValueChange = billingViewModel::updateNotes,
                                label = { Text("${strings.notes} (${strings.optional})") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            HorizontalDivider()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.trackFormToggle,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 12.dp)
                                )
                                Switch(
                                    checked = draft.trackForm,
                                    onCheckedChange = billingViewModel::updateTrackForm,
                                    modifier = Modifier.testTag("track_form_switch")
                                )
                            }

                            if (draft.trackForm) {
                                OutlinedTextField(
                                    value = draft.formReferenceNumber,
                                    onValueChange = billingViewModel::updateFormReference,
                                    label = { Text(strings.formReferenceHint) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = draft.formRemarks,
                                    onValueChange = billingViewModel::updateFormRemarks,
                                    label = { Text(strings.formRemarksHint) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomItemDialog) {
        CustomServiceItemDialog(
            strings = strings,
            onDismiss = { showCustomItemDialog = false },
            onAdd = { name, price, qty, tracksForm ->
                billingViewModel.addCustomLine(name, price, qty, tracksForm)
                showCustomItemDialog = false
            }
        )
    }

    val editingLine = draft.cartLines.firstOrNull { it.tempId == editingPriceLineId }
    if (editingLine != null) {
        var priceText by remember(editingLine.tempId) {
            mutableStateOf(
                if (editingLine.unitPrice % 1.0 == 0.0) editingLine.unitPrice.toLong().toString()
                else editingLine.unitPrice.toString()
            )
        }
        AlertDialog(
            onDismissRequest = { editingPriceLineId = null },
            title = { Text(editingLine.serviceName) },
            text = {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(strings.rateRupees) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = priceText.toDoubleOrNull()
                        if (parsed != null && parsed >= 0.0) {
                            billingViewModel.updateLinePrice(editingLine.tempId, parsed)
                        }
                        editingPriceLineId = null
                    }
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingPriceLineId = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun CustomServiceItemDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onAdd: (String, Double, Int, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("1") }
    var tracksForm by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.customItem) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.serviceNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text(strings.rateRupees) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(strings.quantity) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = tracksForm,
                        onCheckedChange = { tracksForm = it }
                    )
                    Text(
                        text = strings.trackFormToggle,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = priceText.toDoubleOrNull() ?: 0.0
                    val q = qtyText.toIntOrNull() ?: 1
                    if (name.isNotBlank() && p > 0.0 && q > 0) {
                        onAdd(name, p, q, tracksForm)
                    }
                }
            ) {
                Text(strings.add)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
