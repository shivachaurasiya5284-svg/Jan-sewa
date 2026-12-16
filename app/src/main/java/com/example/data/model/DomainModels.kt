package com.example.data.model

enum class AppLanguage(val code: String, val shortLabel: String, val displayName: String) {
    HINGLISH("hinglish", "Hinglish", "Hinglish"),
    HINDI("hindi", "हिंदी", "हिंदी (Hindi)"),
    ENGLISH("english", "EN", "English");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: HINGLISH
    }
}

enum class PaymentMode(val labelEn: String, val labelHinglish: String, val labelHi: String) {
    CASH("Cash", "Cash (Nagad)", "नकद"),
    UPI("UPI", "UPI / QR", "UPI / QR"),
    SPLIT("Cash + UPI", "Cash + UPI", "नकद + UPI"),
    UDHAAR("Full Udhaar", "Udhaar (Baaki)", "उधार");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.HINGLISH -> labelHinglish
        AppLanguage.HINDI -> labelHi
        AppLanguage.ENGLISH -> labelEn
    }
}

enum class FormStatus(val stepOrder: Int) {
    APPLIED(0),
    IN_PROCESS(1),
    READY(2),
    DELIVERED(3);

    fun next(): FormStatus? = when (this) {
        APPLIED -> IN_PROCESS
        IN_PROCESS -> READY
        READY -> DELIVERED
        DELIVERED -> null
    }
}

enum class ServiceCategory {
    CERTIFICATES,
    ID_CARDS,
    BANKING_BILLS,
    SCHEMES_PENSION,
    PRINT_PHOTO,
    OTHER
}

data class ShopProfile(
    val shopName: String = "Super Computer",
    val ownerName: String = "",
    val phone: String = "",
    val address: String = "",
    val cscId: String = "",
    val language: AppLanguage = AppLanguage.HINGLISH
)
