package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.local.entity.BillEntity
import com.example.data.local.entity.BillItemEntity
import com.example.data.local.entity.BillWithItems
import com.example.data.local.entity.CustomerEntity
import com.example.data.local.entity.CustomerSummary
import com.example.data.local.entity.FormApplicationEntity
import com.example.data.local.entity.ServiceRateEntity
import com.example.data.local.entity.UdhaarPaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JanSewaDao {

    // --- Customers ---
    @Query(
        """
        SELECT c.id, c.name, c.phone, c.village, c.notes, c.createdAt,
               COALESCE((SELECT SUM(b.totalAmount) FROM bills b WHERE b.customerId = c.id), 0.0) AS totalBilled,
               COALESCE((SELECT SUM(b.pendingAmount) FROM bills b WHERE b.customerId = c.id), 0.0) AS pendingUdhaar,
               COALESCE((SELECT COUNT(*) FROM bills b WHERE b.customerId = c.id), 0) AS billCount
        FROM customers c
        ORDER BY pendingUdhaar DESC, c.createdAt DESC
        """
    )
    fun observeCustomerSummaries(): Flow<List<CustomerSummary>>

    @Query("SELECT * FROM customers WHERE id = :customerId")
    fun observeCustomerById(customerId: Long): Flow<CustomerEntity?>

    @Query(
        """
        SELECT c.id, c.name, c.phone, c.village, c.notes, c.createdAt,
               COALESCE((SELECT SUM(b.totalAmount) FROM bills b WHERE b.customerId = c.id), 0.0) AS totalBilled,
               COALESCE((SELECT SUM(b.pendingAmount) FROM bills b WHERE b.customerId = c.id), 0.0) AS pendingUdhaar,
               COALESCE((SELECT COUNT(*) FROM bills b WHERE b.customerId = c.id), 0) AS billCount
        FROM customers c
        WHERE c.id = :customerId
        """
    )
    fun observeCustomerSummaryById(customerId: Long): Flow<CustomerSummary?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    @Query("DELETE FROM customers WHERE id = :customerId")
    suspend fun deleteCustomerById(customerId: Long)

    // --- Service Rates ---
    @Query("SELECT * FROM service_rates ORDER BY isActive DESC, category ASC, nameEn ASC")
    fun observeAllServices(): Flow<List<ServiceRateEntity>>

    @Query("SELECT * FROM service_rates WHERE isActive = 1 ORDER BY category ASC, nameEn ASC")
    fun observeActiveServices(): Flow<List<ServiceRateEntity>>

    @Query("SELECT COUNT(*) FROM service_rates")
    suspend fun getServiceCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<ServiceRateEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: ServiceRateEntity): Long

    @Update
    suspend fun updateService(service: ServiceRateEntity)

    @Query("DELETE FROM service_rates WHERE id = :serviceId")
    suspend fun deleteServiceById(serviceId: Long)

    // --- Bills & Items ---
    @Transaction
    @Query("SELECT * FROM bills ORDER BY createdAt DESC")
    fun observeAllBillsWithItems(): Flow<List<BillWithItems>>

    @Transaction
    @Query("SELECT * FROM bills WHERE id = :billId")
    fun observeBillWithItems(billId: Long): Flow<BillWithItems?>

    @Transaction
    @Query("SELECT * FROM bills WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun observeBillsForCustomer(customerId: Long): Flow<List<BillWithItems>>

    @Query("SELECT COUNT(*) FROM bills")
    suspend fun getTotalBillCount(): Int

    @Query("SELECT * FROM bills WHERE customerId = :customerId AND pendingAmount > 0.0 ORDER BY createdAt ASC")
    suspend fun getPendingBillsForCustomerAsc(customerId: Long): List<BillEntity>

    @Insert
    suspend fun insertBill(bill: BillEntity): Long

    @Update
    suspend fun updateBill(bill: BillEntity)

    @Insert
    suspend fun insertBillItems(items: List<BillItemEntity>)

    @Query("DELETE FROM bills WHERE id = :billId")
    suspend fun deleteBillById(billId: Long)

    // --- Udhaar Payments ---
    @Query("SELECT * FROM udhaar_payments WHERE customerId = :customerId ORDER BY paidAt DESC")
    fun observePaymentsForCustomer(customerId: Long): Flow<List<UdhaarPaymentEntity>>

    @Insert
    suspend fun insertUdhaarPayment(payment: UdhaarPaymentEntity): Long

    // --- Form Applications ---
    @Query("SELECT * FROM form_applications ORDER BY updatedAt DESC")
    fun observeAllApplications(): Flow<List<FormApplicationEntity>>

    @Query("SELECT * FROM form_applications WHERE customerId = :customerId ORDER BY updatedAt DESC")
    fun observeApplicationsForCustomer(customerId: Long): Flow<List<FormApplicationEntity>>

    @Insert
    suspend fun insertApplication(application: FormApplicationEntity): Long

    @Update
    suspend fun updateApplication(application: FormApplicationEntity)

    @Query("DELETE FROM form_applications WHERE id = :appId")
    suspend fun deleteApplicationById(appId: Long)

    // --- Atomic Transactions ---
    @Transaction
    suspend fun createBillAtomic(
        bill: BillEntity,
        items: List<BillItemEntity>,
        trackedForm: FormApplicationEntity?
    ): Long {
        val billId = insertBill(bill)
        val itemsWithBill = items.map { it.copy(billId = billId) }
        insertBillItems(itemsWithBill)
        if (trackedForm != null) {
            insertApplication(trackedForm.copy(billId = billId))
        }
        return billId
    }

    @Transaction
    suspend fun recordUdhaarSettlementAtomic(
        customerId: Long,
        amount: Double,
        paymentMode: String,
        note: String,
        paidAt: Long = System.currentTimeMillis()
    ) {
        if (amount <= 0.0) return
        val pendingBills = getPendingBillsForCustomerAsc(customerId)
        var remaining = amount
        for (bill in pendingBills) {
            if (remaining <= 0.0) break
            val applied = minOf(remaining, bill.pendingAmount)
            val updatedBill = bill.copy(
                paidAmount = bill.paidAmount + applied,
                pendingAmount = (bill.pendingAmount - applied).coerceAtLeast(0.0)
            )
            updateBill(updatedBill)
            remaining -= applied
        }
        insertUdhaarPayment(
            UdhaarPaymentEntity(
                customerId = customerId,
                billId = pendingBills.firstOrNull()?.id,
                amount = amount,
                paymentMode = paymentMode,
                note = note,
                paidAt = paidAt
            )
        )
    }
}
