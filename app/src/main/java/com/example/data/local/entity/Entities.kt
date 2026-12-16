package com.example.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.data.model.FormStatus
import com.example.data.model.PaymentMode
import com.example.data.model.ServiceCategory

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val village: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "service_rates")
data class ServiceRateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nameEn: String,
    val nameHi: String,
    val category: String = ServiceCategory.CERTIFICATES.name,
    val defaultPrice: Double,
    val tracksForm: Boolean = false,
    val isActive: Boolean = true
)

@Entity(
    tableName = "bills",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("customerId"), Index("createdAt")]
)
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val customerId: Long,
    val customerNameSnapshot: String,
    val customerPhoneSnapshot: String,
    val totalAmount: Double,
    val paidAmount: Double,
    val pendingAmount: Double,
    val paymentMode: String = PaymentMode.CASH.name,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "bill_items",
    foreignKeys = [
        ForeignKey(
            entity = BillEntity::class,
            parentColumns = ["id"],
            childColumns = ["billId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("billId")]
)
data class BillItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val billId: Long,
    val serviceName: String,
    val quantity: Int = 1,
    val unitPrice: Double,
    val lineTotal: Double
)

@Entity(
    tableName = "udhaar_payments",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("customerId"), Index("paidAt")]
)
data class UdhaarPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val billId: Long? = null,
    val amount: Double,
    val paymentMode: String = PaymentMode.CASH.name,
    val note: String = "",
    val paidAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "form_applications",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("customerId"), Index("billId"), Index("status")]
)
data class FormApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val billId: Long? = null,
    val customerId: Long,
    val customerName: String,
    val customerPhone: String,
    val serviceName: String,
    val referenceNumber: String = "",
    val status: String = FormStatus.APPLIED.name,
    val remarks: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class BillWithItems(
    @Embedded val bill: BillEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "billId"
    )
    val items: List<BillItemEntity>
)

data class CustomerSummary(
    val id: Long,
    val name: String,
    val phone: String,
    val village: String,
    val notes: String,
    val createdAt: Long,
    val totalBilled: Double,
    val pendingUdhaar: Double,
    val billCount: Int
)

data class DashboardMetrics(
    val todayRevenue: Double,
    val todayPaid: Double,
    val todayBillsCount: Int,
    val totalPendingUdhaar: Double,
    val udhaarCustomerCount: Int,
    val activeFormsCount: Int,
    val readyFormsCount: Int
)
