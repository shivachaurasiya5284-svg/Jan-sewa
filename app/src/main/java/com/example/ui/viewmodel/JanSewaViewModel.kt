package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.BillWithItems
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.CustomerSummary
import com.example.data.local.entity.DashboardMetrics
import com.example.data.local.entity.FormApplicationEntity
import com.example.data.local.entity.ServiceRateEntity
import com.example.data.local.entity.UdhaarPaymentEntity
import com.example.data.model.AppLanguage
import com.example.data.model.FormStatus
import com.example.data.model.PaymentMode
import com.example.data.model.ShopProfile
import com.example.data.preferences.ShopPreferencesRepository
import com.example.data.repository.JanSewaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CustomerFilter {
    ALL,
    UDHAAR_ONLY,
    CLEAR_ONLY
}

data class CustomerDetailState(
    val summary: CustomerSummary? = null,
    val bills: List<BillWithItems> = emptyList(),
    val payments: List<UdhaarPaymentEntity> = emptyList(),
    val applications: List<FormApplicationEntity> = emptyList()
)

class JanSewaViewModel(
    private val repository: JanSewaRepository,
    private val preferencesRepository: ShopPreferencesRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val shopProfile: StateFlow<ShopProfile> = preferencesRepository.shopProfileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShopProfile())

    val dashboardMetrics: StateFlow<DashboardMetrics> = repository.dashboardMetrics
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DashboardMetrics(0.0, 0.0, 0, 0.0, 0, 0, 0)
        )

    val allBills: StateFlow<List<BillWithItems>> = repository.allBills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customerSummaries: StateFlow<List<CustomerSummary>> = repository.customerSummaries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allServices: StateFlow<List<ServiceRateEntity>> = repository.allServices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeServices: StateFlow<List<ServiceRateEntity>> = repository.activeServices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allApplications: StateFlow<List<FormApplicationEntity>> = repository.allApplications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _customerFilter = MutableStateFlow(CustomerFilter.ALL)
    val customerFilter: StateFlow<CustomerFilter> = _customerFilter.asStateFlow()

    private val _formStatusFilter = MutableStateFlow<FormStatus?>(null)
    val formStatusFilter: StateFlow<FormStatus?> = _formStatusFilter.asStateFlow()

    fun setCustomerFilter(filter: CustomerFilter) {
        _customerFilter.value = filter
    }

    fun setFormStatusFilter(status: FormStatus?) {
        _formStatusFilter.value = status
    }

    fun cycleLanguage() {
        val current = shopProfile.value.language
        val next = when (current) {
            AppLanguage.HINGLISH -> AppLanguage.HINDI
            AppLanguage.HINDI -> AppLanguage.ENGLISH
            AppLanguage.ENGLISH -> AppLanguage.HINGLISH
        }
        viewModelScope.launch {
            preferencesRepository.setLanguage(next)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
        }
    }

    fun saveShopProfile(profile: ShopProfile) {
        viewModelScope.launch {
            preferencesRepository.updateShopProfile(profile)
        }
    }

    fun saveService(service: ServiceRateEntity) {
        viewModelScope.launch {
            repository.saveService(service)
        }
    }

    fun deleteService(serviceId: Long) {
        viewModelScope.launch {
            repository.deleteService(serviceId)
        }
    }

    fun saveCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            repository.addOrUpdateCustomer(customer)
        }
    }

    fun deleteCustomer(customerId: Long) {
        viewModelScope.launch {
            repository.deleteCustomer(customerId)
        }
    }

    fun recordUdhaarPayment(
        customerId: Long,
        amount: Double,
        paymentMode: PaymentMode,
        note: String
    ) {
        viewModelScope.launch {
            repository.recordUdhaarPayment(customerId, amount, paymentMode, note)
        }
    }

    fun deleteBill(billId: Long) {
        viewModelScope.launch {
            repository.deleteBill(billId)
        }
    }

    fun advanceFormStatus(application: FormApplicationEntity) {
        val current = FormStatus.entries.firstOrNull { it.name == application.status } ?: FormStatus.APPLIED
        val next = current.next() ?: return
        viewModelScope.launch {
            repository.updateApplication(application.copy(status = next.name))
        }
    }

    fun updateFormApplication(application: FormApplicationEntity) {
        viewModelScope.launch {
            repository.updateApplication(application)
        }
    }

    fun addStandaloneApplication(
        customer: CustomerSummary,
        serviceName: String,
        referenceNumber: String,
        remarks: String
    ) {
        viewModelScope.launch {
            repository.addStandaloneApplication(
                FormApplicationEntity(
                    customerId = customer.id,
                    customerName = customer.name,
                    customerPhone = customer.phone,
                    serviceName = serviceName.trim(),
                    referenceNumber = referenceNumber.trim(),
                    status = FormStatus.APPLIED.name,
                    remarks = remarks.trim()
                )
            )
        }
    }

    fun deleteFormApplication(appId: Long) {
        viewModelScope.launch {
            repository.deleteApplication(appId)
        }
    }

    fun observeBill(billId: Long): Flow<BillWithItems?> = repository.observeBillWithItems(billId)

    fun observeCustomerDetail(customerId: Long): Flow<CustomerDetailState> {
        return combine(
            repository.observeCustomerSummary(customerId),
            repository.observeBillsForCustomer(customerId),
            repository.observePaymentsForCustomer(customerId),
            repository.observeApplicationsForCustomer(customerId)
        ) { summary, bills, payments, apps ->
            CustomerDetailState(
                summary = summary,
                bills = bills,
                payments = payments,
                applications = apps
            )
        }
    }
}

class JanSewaViewModelFactory(
    private val repository: JanSewaRepository,
    private val preferencesRepository: ShopPreferencesRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(JanSewaViewModel::class.java) ->
                JanSewaViewModel(repository, preferencesRepository) as T
            modelClass.isAssignableFrom(BillingViewModel::class.java) ->
                BillingViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
