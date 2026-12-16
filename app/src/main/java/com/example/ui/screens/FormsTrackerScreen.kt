package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CustomerSummary
import com.example.data.local.entity.FormApplicationEntity
import com.example.data.model.FormStatus
import com.example.data.model.ShopProfile
import com.example.localization.AppStrings
import com.example.localization.formatShortDate
import com.example.receipt.ReceiptShareHelper
import com.example.ui.components.FormStatusBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalLedgerColors

@Composable
fun FormsTrackerScreen(
    applications: List<FormApplicationEntity>,
    customers: List<CustomerSummary>,
    activeStatusFilter: FormStatus?,
    shopProfile: ShopProfile,
    strings: AppStrings,
    onStatusFilterChange: (FormStatus?) -> Unit,
    onAdvanceStatus: (FormApplicationEntity) -> Unit,
    onUpdateApplication: (FormApplicationEntity) -> Unit,
    onAddStandaloneForm: (CustomerSummary, String, String, String) -> Unit,
    onDeleteApplication: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ledger = LocalLedgerColors.current
    var searchQuery by remember { mutableStateOf("") }
    var editingApp by remember { mutableStateOf<FormApplicationEntity?>(null) }
    var showAddFormDialog by remember { mutableStateOf(false) }

    val filteredApps = remember(applications, activeStatusFilter, searchQuery) {
        applications.filter { app ->
            val statusMatch = activeStatusFilter == null || app.status == activeStatusFilter.name
            val q = searchQuery.trim().lowercase()
            val queryMatch = q.isEmpty() ||
                app.customerName.lowercase().contains(q) ||
                app.serviceName.lowercase().contains(q) ||
                app.referenceNumber.lowercase().contains(q)
            statusMatch && queryMatch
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
                        text = strings.formsTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f)
                    )
                    if (customers.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { showAddFormDialog = true },
                            modifier = Modifier.testTag("add_standalone_form_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.addFormEntry)
                        }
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
                        selected = activeStatusFilter == null,
                        onClick = { onStatusFilterChange(null) },
                        label = { Text("${strings.all} (${applications.size})") }
                    )
                    FormStatus.entries.forEach { st ->
                        val count = applications.count { it.status == st.name }
                        FilterChip(
                            selected = activeStatusFilter == st,
                            onClick = {
                                onStatusFilterChange(if (activeStatusFilter == st) null else st)
                            },
                            label = { Text("${strings.formStatusLabel(st)} ($count)") }
                        )
                    }
                }
            }

            if (filteredApps.isEmpty()) {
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
                                imageVector = Icons.Default.AssignmentTurnedIn,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = strings.emptyFormsTitle,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = strings.emptyFormsSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredApps, key = { it.id }) { app ->
                    val status = FormStatus.entries.firstOrNull { it.name == app.status } ?: FormStatus.APPLIED
                    val nextStatus = status.next()

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_card_${app.id}"),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            if (status == FormStatus.READY) ledger.paid.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = app.serviceName,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${app.customerName} • ${app.customerPhone}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { editingApp = app }) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = strings.edit,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(onClick = { onDeleteApplication(app.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = strings.delete,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FormStatusBadge(status = status, strings = strings)
                                if (app.referenceNumber.isNotBlank()) {
                                    Surface(
                                        shape = MaterialTheme.shapes.extraSmall,
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = "ID: ${app.referenceNumber}",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = JetBrainsMonoFamily
                                        )
                                    }
                                }
                            }

                            if (app.remarks.isNotBlank()) {
                                Text(
                                    text = app.remarks,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatShortDate(app.updatedAt),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (status == FormStatus.READY) {
                                        Button(
                                            onClick = {
                                                ReceiptShareHelper.shareFormReadyNotification(context, app, shopProfile)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = ledger.paid),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.Send,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(strings.notifyReady, maxLines = 1)
                                        }
                                    }
                                    if (nextStatus != null) {
                                        OutlinedButton(
                                            onClick = { onAdvanceStatus(app) },
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("advance_form_status_${app.id}"),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Text(strings.formStatusLabel(nextStatus), maxLines = 1)
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = strings.advanceStatus,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingApp != null) {
        val current = editingApp!!
        var refNo by remember(current.id) { mutableStateOf(current.referenceNumber) }
        var remarks by remember(current.id) { mutableStateOf(current.remarks) }
        var selectedStatus by remember(current.id) {
            mutableStateOf(FormStatus.entries.firstOrNull { it.name == current.status } ?: FormStatus.APPLIED)
        }

        AlertDialog(
            onDismissRequest = { editingApp = null },
            title = { Text(current.serviceName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = refNo,
                        onValueChange = { refNo = it },
                        label = { Text(strings.refNoLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = remarks,
                        onValueChange = { remarks = it },
                        label = { Text(strings.notes) },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FormStatus.entries.forEach { st ->
                            FilterChip(
                                selected = selectedStatus == st,
                                onClick = { selectedStatus = st },
                                label = { Text(strings.formStatusLabel(st)) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateApplication(
                            current.copy(
                                referenceNumber = refNo.trim(),
                                remarks = remarks.trim(),
                                status = selectedStatus.name
                            )
                        )
                        editingApp = null
                    }
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingApp = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showAddFormDialog && customers.isNotEmpty()) {
        var selectedCustomer by remember { mutableStateOf(customers.first()) }
        var serviceName by remember { mutableStateOf("") }
        var refNo by remember { mutableStateOf("") }
        var remarks by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddFormDialog = false },
            title = { Text(strings.addFormEntry) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        customers.take(10).forEach { c ->
                            FilterChip(
                                selected = selectedCustomer.id == c.id,
                                onClick = { selectedCustomer = c },
                                label = { Text(c.name) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = serviceName,
                        onValueChange = { serviceName = it },
                        label = { Text(strings.serviceNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = refNo,
                        onValueChange = { refNo = it },
                        label = { Text(strings.refNoLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = remarks,
                        onValueChange = { remarks = it },
                        label = { Text(strings.notes) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (serviceName.isNotBlank()) {
                            onAddStandaloneForm(selectedCustomer, serviceName, refNo, remarks)
                            showAddFormDialog = false
                        }
                    }
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddFormDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
