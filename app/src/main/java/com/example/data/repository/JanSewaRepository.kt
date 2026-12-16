package com.example.data.repository

import com.example.data.local.dao.JanSewaDao
import com.example.data.local.entity.BillEntity
import com.example.data.local.entity.BillItemEntity
import com.example.data.local.entity.BillWithItems
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.CustomerSummary
import com.example.data.local.entity.DashboardMetrics
import com.example.data.local.entity.FormApplicationEntity
import com.example.data.local.entity.ServiceRateEntity
import com.example.data.local.entity.UdhaarPaymentEntity
import com.example.data.model.FormStatus
import com.example.data.model.PaymentMode
import com.example.data.model.ServiceCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Calendar
import java.util.Locale

data class DraftBillLine(
    val tempId: String,
    val serviceName: String,
    val quantity: Int,
    val unitPrice: Double,
    val tracksForm: Boolean
) {
    val lineTotal: Double get() = quantity * unitPrice
}

class JanSewaRepository(private val dao: JanSewaDao) {

    private val seedMutex = Mutex()

    val customerSummaries: Flow<List<CustomerSummary>> = dao.observeCustomerSummaries()
    val allServices: Flow<List<ServiceRateEntity>> = dao.observeAllServices()
    val activeServices: Flow<List<ServiceRateEntity>> = dao.observeActiveServices()
    val allBills: Flow<List<BillWithItems>> = dao.observeAllBillsWithItems()
    val allApplications: Flow<List<FormApplicationEntity>> = dao.observeAllApplications()

    val dashboardMetrics: Flow<DashboardMetrics> = combine(
        allBills,
        customerSummaries,
        allApplications
    ) { bills, customers, apps ->
        val startOfToday = startOfDayMillis()
        val todayBills = bills.filter { it.bill.createdAt >= startOfToday }
        val todayRevenue = todayBills.sumOf { it.bill.totalAmount }
        val todayPaid = todayBills.sumOf { it.bill.paidAmount }
        val totalUdhaar = customers.sumOf { it.pendingUdhaar }
        val udhaarCount = customers.count { it.pendingUdhaar > 0.01 }
        val activeApps = apps.count { it.status != FormStatus.DELIVERED.name }
        val readyApps = apps.count { it.status == FormStatus.READY.name }

        DashboardMetrics(
            todayRevenue = todayRevenue,
            todayPaid = todayPaid,
            todayBillsCount = todayBills.size,
            totalPendingUdhaar = totalUdhaar,
            udhaarCustomerCount = udhaarCount,
            activeFormsCount = activeApps,
            readyFormsCount = readyApps
        )
    }

    suspend fun ensureSeeded() {
        seedMutex.withLock {
            if (dao.getServiceCount() == 0) {
                dao.insertServices(defaultJanSewaServices())
            }
        }
    }

    fun observeCustomerSummary(customerId: Long): Flow<CustomerSummary?> =
        dao.observeCustomerSummaryById(customerId)

    fun observeBillsForCustomer(customerId: Long): Flow<List<BillWithItems>> =
        dao.observeBillsForCustomer(customerId)

    fun observePaymentsForCustomer(customerId: Long): Flow<List<UdhaarPaymentEntity>> =
        dao.observePaymentsForCustomer(customerId)

    fun observeApplicationsForCustomer(customerId: Long): Flow<List<FormApplicationEntity>> =
        dao.observeApplicationsForCustomer(customerId)

    fun observeBillWithItems(billId: Long): Flow<BillWithItems?> =
        dao.observeBillWithItems(billId)

    suspend fun addOrUpdateCustomer(customer: CustomerEntity): Long {
        return if (customer.id == 0L) {
            dao.insertCustomer(customer)
        } else {
            dao.updateCustomer(customer)
            customer.id
        }
    }

    suspend fun deleteCustomer(customerId: Long) = dao.deleteCustomerById(customerId)

    suspend fun saveService(service: ServiceRateEntity): Long {
        return if (service.id == 0L) {
            dao.insertService(service)
        } else {
            dao.updateService(service)
            service.id
        }
    }

    suspend fun deleteService(serviceId: Long) = dao.deleteServiceById(serviceId)

    suspend fun createBill(
        customer: CustomerEntity,
        lines: List<DraftBillLine>,
        paidAmountInput: Double,
        paymentMode: PaymentMode,
        notes: String,
        trackForm: Boolean,
        formReferenceNumber: String,
        formRemarks: String
    ): Long {
        val now = System.currentTimeMillis()
        val persistedCustomerId = if (customer.id == 0L) {
            dao.insertCustomer(customer.copy(createdAt = now))
        } else {
            customer.id
        }

        val total = lines.sumOf { it.lineTotal }
        val clampedPaid = paidAmountInput.coerceIn(0.0, total)
        val pending = (total - clampedPaid).coerceAtLeast(0.0)
        val count = dao.getTotalBillCount() + 1
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val invoiceNo = String.format(Locale.US, "JSK-%d-%04d", year, count)

        val bill = BillEntity(
            invoiceNumber = invoiceNo,
            customerId = persistedCustomerId,
            customerNameSnapshot = customer.name,
            customerPhoneSnapshot = customer.phone,
            totalAmount = total,
            paidAmount = clampedPaid,
            pendingAmount = pending,
            paymentMode = paymentMode.name,
            notes = notes.trim(),
            createdAt = now
        )

        val billItems = lines.map { line ->
            BillItemEntity(
                billId = 0L,
                serviceName = line.serviceName,
                quantity = line.quantity,
                unitPrice = line.unitPrice,
                lineTotal = line.lineTotal
            )
        }

        val trackedForm = if (trackForm) {
            val formServicesSummary = lines
                .filter { it.tracksForm }
                .ifEmpty { lines }
                .joinToString(", ") { it.serviceName }
            FormApplicationEntity(
                billId = null,
                customerId = persistedCustomerId,
                customerName = customer.name,
                customerPhone = customer.phone,
                serviceName = formServicesSummary,
                referenceNumber = formReferenceNumber.trim(),
                status = FormStatus.APPLIED.name,
                remarks = formRemarks.trim(),
                createdAt = now,
                updatedAt = now
            )
        } else null

        return dao.createBillAtomic(bill, billItems, trackedForm)
    }

    suspend fun deleteBill(billId: Long) = dao.deleteBillById(billId)

    suspend fun recordUdhaarPayment(
        customerId: Long,
        amount: Double,
        paymentMode: PaymentMode,
        note: String
    ) {
        dao.recordUdhaarSettlementAtomic(
            customerId = customerId,
            amount = amount,
            paymentMode = paymentMode.name,
            note = note.trim()
        )
    }

    suspend fun updateApplication(application: FormApplicationEntity) {
        dao.updateApplication(application.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun addStandaloneApplication(application: FormApplicationEntity): Long {
        val now = System.currentTimeMillis()
        return dao.insertApplication(application.copy(createdAt = now, updatedAt = now))
    }

    suspend fun deleteApplication(appId: Long) = dao.deleteApplicationById(appId)

    private fun startOfDayMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    companion object {
        fun defaultJanSewaServices(): List<ServiceRateEntity> = listOf(
            ServiceRateEntity(
                nameEn = "Income Certificate (Aay)",
                nameHi = "आय प्रमाण पत्र",
                category = ServiceCategory.CERTIFICATES.name,
                defaultPrice = 100.0,
                tracksForm = true
            ),
            ServiceRateEntity(
                nameEn = "Caste Certificate (Jaati)",
                nameHi = "जाति प्रमाण पत्र",
                category = ServiceCategory.CERTIFICATES.name,
                defaultPrice = 100.0,
                tracksForm = true
            ),
            ServiceRateEntity(
                nameEn = "Domicile Certificate (Niwas)",
                nameHi = "निवास प्रमाण पत्र",
                category = ServiceCategory.CERTIFICATES.name,
                defaultPrice = 100.0,
                tracksForm = true
            ),
            ServiceRateEntity(
                nameEn = "Birth / Death Certificate",
                nameHi = "जन्म / मृत्यु प्रमाण पत्र",
                category = ServiceCategory.CERTIFICATES.name,
                defaultPrice = 120.0,
                tracksForm = true
            ),
            ServiceRateEntity(
                nameEn = "PAN Card New / Correction",
                nameHi = "पैन कार्ड नया / सुधार",
                category = ServiceCategory.ID_CARDS.name,
                defaultPrice = 200.0,
                tracksForm = true
            ),
            ServiceRateEntity(
                nameEn = "Aadhaar PVC / Color Print",
                nameHi = "आधार पीवीसी / रंगीन प्रिंट",
                category = ServiceCategory.ID_CARDS.name,
                defaultPrice = 50.0,
                tracksForm = false
            ),
            ServiceRateEntity(
                nameEn = "Ayushman Bharat Card",
                nameHi = "आयुष्मान भारत कार्ड",
                category = ServiceCategory.ID_CARDS.name,
                defaultPrice = 50.0,
                tracksForm = true
            ),
            ServiceRateEntity(
                nameEn = "Voter ID Online Form",
                nameHi = "मतदाता पहचान पत्र फॉर्म",
                category = ServiceCategory.ID_CARDS.name,
                defaultPrice = 80.0,
                tracksForm = true
            ),
            ServiceRateEntity(
                nameEn = "Ration Card Apply / Member Add",
                nameHi = "राशन कार्ड आवेदन / यूनिट जोड़ना",
                category = ServiceCategory.SCHEMES_PENSION.name,
                defaultPrice = 100.0,
                tracksForm = true
            ),
            ServiceRateEntity(
                nameEn = "PM-KISAN e-KYC / Status",
                nameHi = "पीएम-किसान ई-केवाईसी",
                category = ServiceCategory.SCHEMES_PENSION.name,
                defaultPrice = 50.0,
                tracksForm = false
            ),
            ServiceRateEntity(
                nameEn = "Old Age / Widow Pension Form",
                nameHi = "वृद्धा / विधवा पेंशन फॉर्म",
                category = ServiceCategory.SCHEMES_PENSION.name,
                defaultPrice = 120.0,
                tracksForm = true
            ),
            ServiceRateEntity(
                nameEn = "Scholarship Form Online",
                nameHi = "छात्रवृत्ति (स्कॉलरशिप) फॉर्म",
                category = ServiceCategory.SCHEMES_PENSION.name,
                defaultPrice = 150.0,
                tracksForm = true
            ),
            ServiceRateEntity(
                nameEn = "Electricity / Water Bill Pay",
                nameHi = "बिजली / पानी बिल भुगतान",
                category = ServiceCategory.BANKING_BILLS.name,
                defaultPrice = 20.0,
                tracksForm = false
            ),
            ServiceRateEntity(
                nameEn = "AEPS Cash Withdrawal / Mini Stmt",
                nameHi = "आधार से निकासी (AEPS)",
                category = ServiceCategory.BANKING_BILLS.name,
                defaultPrice = 20.0,
                tracksForm = false
            ),
            ServiceRateEntity(
                nameEn = "Money Transfer (DMT)",
                nameHi = "मनी ट्रांसफर",
                category = ServiceCategory.BANKING_BILLS.name,
                defaultPrice = 30.0,
                tracksForm = false
            ),
            ServiceRateEntity(
                nameEn = "Passport Size Photo (8 Copies)",
                nameHi = "पासपोर्ट साइज फोटो (8 कॉपी)",
                category = ServiceCategory.PRINT_PHOTO.name,
                defaultPrice = 40.0,
                tracksForm = false
            ),
            ServiceRateEntity(
                nameEn = "Document Printout / Xerox",
                nameHi = "प्रिंटआउट / फोटोकॉपी",
                category = ServiceCategory.PRINT_PHOTO.name,
                defaultPrice = 10.0,
                tracksForm = false
            ),
            ServiceRateEntity(
                nameEn = "Lamination (A4 / Card)",
                nameHi = "लैमिनेशन (A4 / कार्ड)",
                category = ServiceCategory.PRINT_PHOTO.name,
                defaultPrice = 30.0,
                tracksForm = false
            )
        )
    }
}
