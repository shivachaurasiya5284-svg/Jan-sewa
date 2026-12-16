package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.CustomerSummary
import com.example.data.local.entity.ServiceRateEntity
import com.example.data.model.AppLanguage
import com.example.data.model.PaymentMode
import com.example.data.model.ServiceCategory
import com.example.data.repository.DraftBillLine
import com.example.data.repository.JanSewaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class BillingDraftState(
    val selectedCustomer: CustomerSummary? = null,
    val isAddingNewCustomer: Boolean = false,
    val newCustomerName: String = "",
    val newCustomerPhone: String = "",
    val newCustomerVillage: String = "",
    val customerSearchQuery: String = "",
    val serviceSearchQuery: String = "",
    val selectedCategory: ServiceCategory? = null,
    val cartLines: List<DraftBillLine> = emptyList(),
    val paidAmountText: String = "0",
    val autoMatchTotal: Boolean = true,
    val paymentMode: PaymentMode = PaymentMode.CASH,
    val notes: String = "",
    val trackForm: Boolean = false,
    val formReferenceNumber: String = "",
    val formRemarks: String = "",
    val isSaving: Boolean = false,
    val validationError: String? = null
) {
    val totalAmount: Double get() = cartLines.sumOf { it.lineTotal }
    val parsedPaidAmount: Double
        get() = (paidAmountText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, totalAmount)
    val pendingUdhaar: Double
        get() = (totalAmount - parsedPaidAmount).coerceAtLeast(0.0)
}

class BillingViewModel(private val repository: JanSewaRepository) : ViewModel() {

    private val _state = MutableStateFlow(BillingDraftState())
    val state: StateFlow<BillingDraftState> = _state.asStateFlow()

    fun resetDraft(preselectedCustomer: CustomerSummary? = null) {
        _state.value = BillingDraftState(
            selectedCustomer = preselectedCustomer,
            isAddingNewCustomer = preselectedCustomer == null
        )
    }

    fun selectExistingCustomer(customer: CustomerSummary) {
        _state.update {
            it.copy(
                selectedCustomer = customer,
                isAddingNewCustomer = false,
                validationError = null
            )
        }
    }

    fun switchToNewCustomerMode() {
        _state.update {
            it.copy(
                selectedCustomer = null,
                isAddingNewCustomer = true,
                validationError = null
            )
        }
    }

    fun updateNewCustomerFields(name: String? = null, phone: String? = null, village: String? = null) {
        _state.update {
            it.copy(
                newCustomerName = name ?: it.newCustomerName,
                newCustomerPhone = phone ?: it.newCustomerPhone,
                newCustomerVillage = village ?: it.newCustomerVillage,
                validationError = null
            )
        }
    }

    fun updateCustomerSearch(query: String) {
        _state.update { it.copy(customerSearchQuery = query) }
    }

    fun updateServiceSearch(query: String) {
        _state.update { it.copy(serviceSearchQuery = query) }
    }

    fun selectCategory(category: ServiceCategory?) {
        _state.update { it.copy(selectedCategory = category) }
    }

    fun addServiceToCart(service: ServiceRateEntity, language: AppLanguage) {
        val displayName = when (language) {
            AppLanguage.HINDI -> service.nameHi.ifBlank { service.nameEn }
            else -> service.nameEn
        }
        _state.update { current ->
            val existingIndex = current.cartLines.indexOfFirst { it.serviceName == displayName }
            val updatedLines = if (existingIndex >= 0) {
                current.cartLines.mapIndexed { idx, line ->
                    if (idx == existingIndex) line.copy(quantity = line.quantity + 1) else line
                }
            } else {
                current.cartLines + DraftBillLine(
                    tempId = UUID.randomUUID().toString(),
                    serviceName = displayName,
                    quantity = 1,
                    unitPrice = service.defaultPrice,
                    tracksForm = service.tracksForm
                )
            }
            val newTotal = updatedLines.sumOf { it.lineTotal }
            val shouldTrackForm = current.trackForm || service.tracksForm
            val nextPaidText = if (current.autoMatchTotal) formatPlainAmount(newTotal) else current.paidAmountText
            current.copy(
                cartLines = updatedLines,
                paidAmountText = nextPaidText,
                trackForm = shouldTrackForm,
                validationError = null
            )
        }
    }

    fun addCustomLine(name: String, unitPrice: Double, quantity: Int, tracksForm: Boolean) {
        if (name.isBlank() || unitPrice <= 0.0 || quantity <= 0) return
        _state.update { current ->
            val updatedLines = current.cartLines + DraftBillLine(
                tempId = UUID.randomUUID().toString(),
                serviceName = name.trim(),
                quantity = quantity,
                unitPrice = unitPrice,
                tracksForm = tracksForm
            )
            val newTotal = updatedLines.sumOf { it.lineTotal }
            current.copy(
                cartLines = updatedLines,
                paidAmountText = if (current.autoMatchTotal) formatPlainAmount(newTotal) else current.paidAmountText,
                trackForm = current.trackForm || tracksForm,
                validationError = null
            )
        }
    }

    fun incrementLine(tempId: String) {
        updateCart(tempId) { it.copy(quantity = it.quantity + 1) }
    }

    fun decrementLine(tempId: String) {
        _state.update { current ->
            val target = current.cartLines.firstOrNull { it.tempId == tempId } ?: return@update current
            val updatedLines = if (target.quantity <= 1) {
                current.cartLines.filterNot { it.tempId == tempId }
            } else {
                current.cartLines.map {
                    if (it.tempId == tempId) it.copy(quantity = it.quantity - 1) else it
                }
            }
            val newTotal = updatedLines.sumOf { it.lineTotal }
            current.copy(
                cartLines = updatedLines,
                paidAmountText = if (current.autoMatchTotal) formatPlainAmount(newTotal) else current.paidAmountText
            )
        }
    }

    fun updateLinePrice(tempId: String, price: Double) {
        updateCart(tempId) { it.copy(unitPrice = price.coerceAtLeast(0.0)) }
    }

    private fun updateCart(tempId: String, transform: (DraftBillLine) -> DraftBillLine) {
        _state.update { current ->
            val updatedLines = current.cartLines.map {
                if (it.tempId == tempId) transform(it) else it
            }
            val newTotal = updatedLines.sumOf { it.lineTotal }
            current.copy(
                cartLines = updatedLines,
                paidAmountText = if (current.autoMatchTotal) formatPlainAmount(newTotal) else current.paidAmountText
            )
        }
    }

    fun updatePaidAmountText(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' }
        _state.update {
            it.copy(
                paidAmountText = filtered,
                autoMatchTotal = false
            )
        }
    }

    fun selectPaymentMode(mode: PaymentMode) {
        _state.update { current ->
            when (mode) {
                PaymentMode.UDHAAR -> current.copy(
                    paymentMode = mode,
                    paidAmountText = "0",
                    autoMatchTotal = false
                )
                else -> current.copy(
                    paymentMode = mode,
                    paidAmountText = formatPlainAmount(current.totalAmount),
                    autoMatchTotal = true
                )
            }
        }
    }

    fun updateNotes(notes: String) {
        _state.update { it.copy(notes = notes) }
    }

    fun updateTrackForm(enabled: Boolean) {
        _state.update { it.copy(trackForm = enabled) }
    }

    fun updateFormReference(ref: String) {
        _state.update { it.copy(formReferenceNumber = ref) }
    }

    fun updateFormRemarks(remarks: String) {
        _state.update { it.copy(formRemarks = remarks) }
    }

    fun clearValidationError() {
        _state.update { it.copy(validationError = null) }
    }

    fun submitBill(
        noCustomerMsg: String,
        noItemsMsg: String,
        onBillCreated: (Long) -> Unit
    ) {
        val current = _state.value
        if (current.isSaving) return

        val customerEntity = if (current.selectedCustomer != null && !current.isAddingNewCustomer) {
            CustomerEntity(
                id = current.selectedCustomer.id,
                name = current.selectedCustomer.name,
                phone = current.selectedCustomer.phone,
                village = current.selectedCustomer.village,
                notes = current.selectedCustomer.notes,
                createdAt = current.selectedCustomer.createdAt
            )
        } else {
            val name = current.newCustomerName.trim()
            val phone = current.newCustomerPhone.trim()
            if (name.isEmpty() || phone.length < 6) {
                _state.update { it.copy(validationError = noCustomerMsg) }
                return
            }
            CustomerEntity(
                id = 0L,
                name = name,
                phone = phone,
                village = current.newCustomerVillage.trim()
            )
        }

        if (current.cartLines.isEmpty()) {
            _state.update { it.copy(validationError = noItemsMsg) }
            return
        }

        _state.update { it.copy(isSaving = true, validationError = null) }
        viewModelScope.launch {
            val billId = repository.createBill(
                customer = customerEntity,
                lines = current.cartLines,
                paidAmountInput = current.parsedPaidAmount,
                paymentMode = current.paymentMode,
                notes = current.notes,
                trackForm = current.trackForm,
                formReferenceNumber = current.formReferenceNumber,
                formRemarks = current.formRemarks
            )
            resetDraft()
            onBillCreated(billId)
        }
    }

    private fun formatPlainAmount(value: Double): String {
        return if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
    }
}
