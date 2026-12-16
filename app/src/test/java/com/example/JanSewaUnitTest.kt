package com.example

import com.example.data.local.dao.JanSewaDao
import com.example.data.local.entity.BillEntity
import com.example.data.local.entity.BillItemEntity
import com.example.data.local.entity.BillWithItems
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.CustomerSummary
import com.example.data.local.entity.FormApplicationEntity
import com.example.data.local.entity.ServiceRateEntity
import com.example.data.local.entity.UdhaarPaymentEntity
import com.example.data.model.AppLanguage
import com.example.data.model.FormStatus
import com.example.data.model.PaymentMode
import com.example.data.repository.DraftBillLine
import com.example.data.repository.JanSewaRepository
import com.example.localization.formatRupees
import com.example.localization.stringsFor
import com.example.ui.viewmodel.BillingViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class JanSewaUnitTest {

    private class FakeJanSewaDao : JanSewaDao {
        private var nextCustomerId = 1L
        private var nextServiceId = 1L
        private var nextBillId = 1L
        private var nextItemId = 1L
        private var nextPaymentId = 1L
        private var nextAppId = 1L

        private val customers = MutableStateFlow<List<CustomerEntity>>(emptyList())
        private val services = MutableStateFlow<List<ServiceRateEntity>>(emptyList())
        private val bills = MutableStateFlow<List<BillEntity>>(emptyList())
        private val items = MutableStateFlow<List<BillItemEntity>>(emptyList())
        private val payments = MutableStateFlow<List<UdhaarPaymentEntity>>(emptyList())
        private val apps = MutableStateFlow<List<FormApplicationEntity>>(emptyList())

        override fun observeCustomerSummaries(): Flow<List<CustomerSummary>> =
            kotlinx.coroutines.flow.combine(customers, bills) { custList, billList ->
                custList.map { c ->
                    val cBills = billList.filter { it.customerId == c.id }
                    CustomerSummary(
                        id = c.id,
                        name = c.name,
                        phone = c.phone,
                        village = c.village,
                        notes = c.notes,
                        createdAt = c.createdAt,
                        totalBilled = cBills.sumOf { it.totalAmount },
                        pendingUdhaar = cBills.sumOf { it.pendingAmount },
                        billCount = cBills.size
                    )
                }.sortedByDescending { it.pendingUdhaar }
            }

        override fun observeCustomerById(customerId: Long): Flow<CustomerEntity?> =
            customers.map { list -> list.firstOrNull { it.id == customerId } }

        override fun observeCustomerSummaryById(customerId: Long): Flow<CustomerSummary?> =
            observeCustomerSummaries().map { list -> list.firstOrNull { it.id == customerId } }

        override suspend fun insertCustomer(customer: CustomerEntity): Long {
            val id = if (customer.id == 0L) nextCustomerId++ else customer.id
            val entity = customer.copy(id = id)
            customers.value = customers.value.filterNot { it.id == id } + entity
            return id
        }

        override suspend fun updateCustomer(customer: CustomerEntity) {
            customers.value = customers.value.map { if (it.id == customer.id) customer else it }
        }

        override suspend fun deleteCustomerById(customerId: Long) {
            customers.value = customers.value.filterNot { it.id == customerId }
        }

        override fun observeAllServices(): Flow<List<ServiceRateEntity>> = services
        override fun observeActiveServices(): Flow<List<ServiceRateEntity>> =
            services.map { list -> list.filter { it.isActive } }

        override suspend fun getServiceCount(): Int = services.value.size

        override suspend fun insertServices(services: List<ServiceRateEntity>) {
            services.forEach { insertService(it) }
        }

        override suspend fun insertService(service: ServiceRateEntity): Long {
            val id = if (service.id == 0L) nextServiceId++ else service.id
            val entity = service.copy(id = id)
            this.services.value = this.services.value.filterNot { it.id == id } + entity
            return id
        }

        override suspend fun updateService(service: ServiceRateEntity) {
            services.value = services.value.map { if (it.id == service.id) service else it }
        }

        override suspend fun deleteServiceById(serviceId: Long) {
            services.value = services.value.filterNot { it.id == serviceId }
        }

        override fun observeAllBillsWithItems(): Flow<List<BillWithItems>> =
            kotlinx.coroutines.flow.combine(bills, items) { billList, itemList ->
                billList.map { b -> BillWithItems(b, itemList.filter { it.billId == b.id }) }
            }

        override fun observeBillWithItems(billId: Long): Flow<BillWithItems?> =
            observeAllBillsWithItems().map { list -> list.firstOrNull { it.bill.id == billId } }

        override fun observeBillsForCustomer(customerId: Long): Flow<List<BillWithItems>> =
            observeAllBillsWithItems().map { list -> list.filter { it.bill.customerId == customerId } }

        override suspend fun getTotalBillCount(): Int = bills.value.size

        override suspend fun getPendingBillsForCustomerAsc(customerId: Long): List<BillEntity> =
            bills.value.filter { it.customerId == customerId && it.pendingAmount > 0.0 }
                .sortedBy { it.createdAt }

        override suspend fun insertBill(bill: BillEntity): Long {
            val id = nextBillId++
            bills.value = bills.value + bill.copy(id = id)
            return id
        }

        override suspend fun updateBill(bill: BillEntity) {
            bills.value = bills.value.map { if (it.id == bill.id) bill else it }
        }

        override suspend fun insertBillItems(items: List<BillItemEntity>) {
            val inserted = items.map { it.copy(id = nextItemId++) }
            this.items.value = this.items.value + inserted
        }

        override suspend fun deleteBillById(billId: Long) {
            bills.value = bills.value.filterNot { it.id == billId }
            items.value = items.value.filterNot { it.billId == billId }
        }

        override fun observePaymentsForCustomer(customerId: Long): Flow<List<UdhaarPaymentEntity>> =
            payments.map { list -> list.filter { it.customerId == customerId } }

        override suspend fun insertUdhaarPayment(payment: UdhaarPaymentEntity): Long {
            val id = nextPaymentId++
            payments.value = payments.value + payment.copy(id = id)
            return id
        }

        override fun observeAllApplications(): Flow<List<FormApplicationEntity>> = apps
        override fun observeApplicationsForCustomer(customerId: Long): Flow<List<FormApplicationEntity>> =
            apps.map { list -> list.filter { it.customerId == customerId } }

        override suspend fun insertApplication(application: FormApplicationEntity): Long {
            val id = nextAppId++
            apps.value = apps.value + application.copy(id = id)
            return id
        }

        override suspend fun updateApplication(application: FormApplicationEntity) {
            apps.value = apps.value.map { if (it.id == application.id) application else it }
        }

        override suspend fun deleteApplicationById(appId: Long) {
            apps.value = apps.value.filterNot { it.id == appId }
        }
    }

    @Test
    fun `billing, udhaar settlement, and form progression work accurately`() = runBlocking {
        val dao = FakeJanSewaDao()
        val repo = JanSewaRepository(dao)

        repo.ensureSeeded()
        repo.ensureSeeded()
        assertEquals(18, repo.allServices.first().size)

        val billId = repo.createBill(
            customer = CustomerEntity(name = "Suresh Yadav", phone = "9876543210", village = "Mirzapur"),
            lines = listOf(
                DraftBillLine("1", "Caste Certificate (Jaati)", 1, 100.0, true),
                DraftBillLine("2", "Document Printout / Xerox", 2, 10.0, false)
            ),
            paidAmountInput = 70.0,
            paymentMode = PaymentMode.CASH,
            notes = "Urgent",
            trackForm = true,
            formReferenceNumber = "UP-9988",
            formRemarks = "7 days"
        )

        val bill = repo.observeBillWithItems(billId).first()
        assertNotNull(bill)
        assertEquals(120.0, bill!!.bill.totalAmount, 0.01)
        assertEquals(70.0, bill.bill.paidAmount, 0.01)
        assertEquals(50.0, bill.bill.pendingAmount, 0.01)

        val cust = repo.customerSummaries.first().first()
        assertEquals(50.0, cust.pendingUdhaar, 0.01)

        repo.recordUdhaarPayment(cust.id, 30.0, PaymentMode.UPI, "Part settle")
        assertEquals(20.0, repo.customerSummaries.first().first().pendingUdhaar, 0.01)
        assertEquals(100.0, repo.observeBillWithItems(billId).first()!!.bill.paidAmount, 0.01)

        val form = repo.allApplications.first().first()
        assertEquals(FormStatus.APPLIED.name, form.status)
        assertEquals("UP-9988", form.referenceNumber)
    }

    @Test
    fun `localization and currency formatting work for all three languages`() {
        assertEquals("Naya Bill", stringsFor(AppLanguage.HINGLISH).newBill)
        assertEquals("नया बिल", stringsFor(AppLanguage.HINDI).newBill)
        assertEquals("New Bill", stringsFor(AppLanguage.ENGLISH).newBill)
        assertEquals("₹1,250", formatRupees(1250.0))
    }

    @Test
    fun `billing view model calculates cart total and udhaar dynamically`() {
        val repo = JanSewaRepository(FakeJanSewaDao())
        val vm = BillingViewModel(repo)
        val svc = JanSewaRepository.defaultJanSewaServices().first()

        vm.addServiceToCart(svc, AppLanguage.HINGLISH)
        vm.addServiceToCart(svc, AppLanguage.HINGLISH)
        assertEquals(200.0, vm.state.value.totalAmount, 0.01)
        assertEquals(0.0, vm.state.value.pendingUdhaar, 0.01)

        vm.updatePaidAmountText("80")
        assertEquals(120.0, vm.state.value.pendingUdhaar, 0.01)
    }
}
