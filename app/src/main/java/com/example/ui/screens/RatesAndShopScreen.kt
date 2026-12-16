package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.ServiceRateEntity
import com.example.data.model.AppLanguage
import com.example.data.model.ServiceCategory
import com.example.data.model.ShopProfile
import com.example.localization.AppStrings
import com.example.localization.formatRupees
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun RatesAndShopScreen(
    shopProfile: ShopProfile,
    services: List<ServiceRateEntity>,
    strings: AppStrings,
    onLanguageSelected: (AppLanguage) -> Unit,
    onOpenShopSetup: () -> Unit,
    onSaveService: (ServiceRateEntity) -> Unit,
    onDeleteService: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ServiceCategory?>(null) }
    var editingService by remember { mutableStateOf<ServiceRateEntity?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }

    val filteredServices = remember(services, selectedCategory, searchQuery) {
        services.filter { svc ->
            val catMatch = selectedCategory == null || svc.category == selectedCategory?.name
            val q = searchQuery.trim().lowercase()
            val queryMatch = q.isEmpty() ||
                svc.nameEn.lowercase().contains(q) ||
                svc.nameHi.lowercase().contains(q)
            catMatch && queryMatch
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
                Text(
                    text = strings.ratesAndShopTitle,
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            // Shop Profile + Language Selector Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_shop_logo),
                                        contentDescription = shopProfile.shopName,
                                        modifier = Modifier.padding(5.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                                Column {
                                    Text(
                                        text = shopProfile.shopName,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    val sub = buildList {
                                        if (shopProfile.ownerName.isNotBlank()) add(shopProfile.ownerName)
                                        if (shopProfile.phone.isNotBlank()) add(shopProfile.phone)
                                        if (shopProfile.cscId.isNotBlank()) add("CSC: ${shopProfile.cscId}")
                                    }.joinToString(" • ").ifBlank { strings.setupShopBannerSubtitle }
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenShopSetup,
                                modifier = Modifier.testTag("edit_shop_details_button")
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.edit)
                            }
                        }

                        Text(
                            text = strings.languageLabel,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                val selected = shopProfile.language == lang
                                Surface(
                                    onClick = { onLanguageSelected(lang) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("lang_option_${lang.code}"),
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = lang.displayName,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Service Catalog Header + Add Service
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.serviceRatesHeader} (${services.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Button(
                        onClick = {
                            isCreatingNew = true
                            editingService = ServiceRateEntity(
                                nameEn = "",
                                nameHi = "",
                                category = ServiceCategory.CERTIFICATES.name,
                                defaultPrice = 50.0,
                                tracksForm = false
                            )
                        },
                        modifier = Modifier.testTag("add_service_rate_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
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
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(strings.all) }
                    )
                    ServiceCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = if (selectedCategory == cat) null else cat
                            },
                            label = { Text(strings.categoryLabel(cat)) }
                        )
                    }
                }
            }

            items(filteredServices, key = { it.id }) { service ->
                val cat = ServiceCategory.entries.firstOrNull { it.name == service.category } ?: ServiceCategory.OTHER
                Card(
                    onClick = {
                        isCreatingNew = false
                        editingService = service
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rate_card_${service.id}"),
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
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = service.nameEn,
                                style = MaterialTheme.typography.titleSmall
                            )
                            if (service.nameHi.isNotBlank()) {
                                Text(
                                    text = service.nameHi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = strings.categoryLabel(cat),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                if (service.tracksForm) {
                                    Icon(
                                        imageVector = Icons.Default.Assignment,
                                        contentDescription = strings.defaultTracksForm,
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formatRupees(service.defaultPrice),
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(onClick = { onDeleteService(service.id) }) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = strings.delete,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingService != null) {
        val current = editingService!!
        var nameEn by remember(current.id, isCreatingNew) { mutableStateOf(current.nameEn) }
        var nameHi by remember(current.id, isCreatingNew) { mutableStateOf(current.nameHi) }
        var priceText by remember(current.id, isCreatingNew) {
            mutableStateOf(
                if (current.defaultPrice % 1.0 == 0.0) current.defaultPrice.toLong().toString()
                else current.defaultPrice.toString()
            )
        }
        var category by remember(current.id, isCreatingNew) {
            mutableStateOf(ServiceCategory.entries.firstOrNull { it.name == current.category } ?: ServiceCategory.CERTIFICATES)
        }
        var tracksForm by remember(current.id, isCreatingNew) { mutableStateOf(current.tracksForm) }

        AlertDialog(
            onDismissRequest = { editingService = null },
            title = { Text(if (isCreatingNew) strings.addServiceBtn else strings.edit) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameEn,
                        onValueChange = { nameEn = it },
                        label = { Text(strings.serviceNameEnLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nameHi,
                        onValueChange = { nameHi = it },
                        label = { Text(strings.serviceNameHiLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text(strings.defaultPriceLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ServiceCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(strings.categoryLabel(cat)) }
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = tracksForm, onCheckedChange = { tracksForm = it })
                        Text(strings.defaultTracksForm, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = priceText.toDoubleOrNull() ?: 0.0
                        if (nameEn.isNotBlank() && price >= 0.0) {
                            onSaveService(
                                current.copy(
                                    nameEn = nameEn.trim(),
                                    nameHi = nameHi.trim(),
                                    defaultPrice = price,
                                    category = category.name,
                                    tracksForm = tracksForm
                                )
                            )
                            editingService = null
                        }
                    }
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingService = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
