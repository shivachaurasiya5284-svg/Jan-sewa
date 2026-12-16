package com.example.localization

import com.example.data.model.AppLanguage
import com.example.data.model.FormStatus
import com.example.data.model.ServiceCategory
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppStrings(
    // Navigation tabs
    val navCounter: String,
    val navCustomers: String,
    val navForms: String,
    val navRates: String,

    // Common
    val newBill: String,
    val save: String,
    val cancel: String,
    val delete: String,
    val edit: String,
    val searchHint: String,
    val all: String,
    val paid: String,
    val partial: String,
    val udhaar: String,
    val clear: String,
    val call: String,
    val whatsapp: String,
    val sharePdf: String,
    val close: String,
    val add: String,
    val notes: String,
    val optional: String,

    // Dashboard
    val todaySummary: String,
    val todayCollection: String,
    val billsToday: String,
    val totalPendingUdhaar: String,
    val pendingCustomersSuffix: String,
    val activeForms: String,
    val readyForPickupSuffix: String,
    val quickActions: String,
    val serviceRatesBtn: String,
    val pendingFormsBtn: String,
    val udhaarListBtn: String,
    val recentBills: String,
    val setupShopBannerTitle: String,
    val setupShopBannerSubtitle: String,
    val emptyBillsTitle: String,
    val emptyBillsSubtitle: String,

    // Billing
    val createNewBill: String,
    val stepCustomer: String,
    val selectOrAddCustomer: String,
    val addNewCustomer: String,
    val customerName: String,
    val customerPhone: String,
    val villageAddress: String,
    val stepServices: String,
    val customItem: String,
    val serviceNameLabel: String,
    val rateRupees: String,
    val quantity: String,
    val cartSummary: String,
    val totalAmount: String,
    val amountPaidLabel: String,
    val remainingUdhaar: String,
    val paymentMode: String,
    val trackFormToggle: String,
    val formReferenceHint: String,
    val formRemarksHint: String,
    val generateBillBtn: String,
    val billValidationNoItems: String,
    val billValidationNoCustomer: String,

    // Receipt
    val billReceiptTitle: String,
    val invoiceNo: String,
    val dateLabel: String,
    val billTo: String,
    val itemHeader: String,
    val qtyHeader: String,
    val amountHeader: String,
    val shareWhatsappText: String,
    val sharePdfReceipt: String,
    val printBill: String,
    val printStandard: String,
    val printThermal: String,
    val thankYouReceipt: String,

    // Customers & Udhaar
    val customersTitle: String,
    val filterUdhaarOnly: String,
    val filterClearOnly: String,
    val emptyCustomersTitle: String,
    val emptyCustomersSubtitle: String,
    val totalBilled: String,
    val pendingBalance: String,
    val recordPayment: String,
    val sendReminder: String,
    val billHistory: String,
    val paymentHistory: String,
    val setlleAmountLabel: String,
    val settleFullBtn: String,
    val paymentSavedMsg: String,

    // Forms Tracker
    val formsTitle: String,
    val addFormEntry: String,
    val refNoLabel: String,
    val advanceStatus: String,
    val notifyReady: String,
    val emptyFormsTitle: String,
    val emptyFormsSubtitle: String,

    // Rates & Shop Settings
    val ratesAndShopTitle: String,
    val shopDetailsHeader: String,
    val shopNameLabel: String,
    val ownerNameLabel: String,
    val shopPhoneLabel: String,
    val shopAddressLabel: String,
    val cscIdLabel: String,
    val languageLabel: String,
    val serviceRatesHeader: String,
    val addServiceBtn: String,
    val serviceNameEnLabel: String,
    val serviceNameHiLabel: String,
    val defaultPriceLabel: String,
    val categoryLabel: String,
    val defaultTracksForm: String,
    val shopSavedMsg: String
) {
    fun formStatusLabel(status: FormStatus): String = when (status) {
        FormStatus.APPLIED -> when (this) {
            HinglishStrings -> "Jama Hua (Applied)"
            HindiStrings -> "आवेदन जमा"
            else -> "Applied"
        }
        FormStatus.IN_PROCESS -> when (this) {
            HinglishStrings -> "Process Mein"
            HindiStrings -> "प्रक्रिया में"
            else -> "In Process"
        }
        FormStatus.READY -> when (this) {
            HinglishStrings -> "Taiyar Hai (Ready)"
            HindiStrings -> "तैयार है"
            else -> "Ready"
        }
        FormStatus.DELIVERED -> when (this) {
            HinglishStrings -> "De Diya (Delivered)"
            HindiStrings -> "ग्राहक को दिया"
            else -> "Delivered"
        }
    }

    fun categoryLabel(category: ServiceCategory): String = when (category) {
        ServiceCategory.CERTIFICATES -> when (this) {
            HinglishStrings -> "Praman Patra"
            HindiStrings -> "प्रमाण पत्र"
            else -> "Certificates"
        }
        ServiceCategory.ID_CARDS -> when (this) {
            HinglishStrings -> "ID & Cards"
            HindiStrings -> "पहचान पत्र / कार्ड"
            else -> "ID & Cards"
        }
        ServiceCategory.SCHEMES_PENSION -> when (this) {
            HinglishStrings -> "Yojana & Pension"
            HindiStrings -> "योजना और पेंशन"
            else -> "Schemes & Pension"
        }
        ServiceCategory.BANKING_BILLS -> when (this) {
            HinglishStrings -> "Banking & Bills"
            HindiStrings -> "बैंकिंग और बिल"
            else -> "Banking & Bills"
        }
        ServiceCategory.PRINT_PHOTO -> when (this) {
            HinglishStrings -> "Print & Photo"
            HindiStrings -> "प्रिंट और फोटो"
            else -> "Print & Photo"
        }
        ServiceCategory.OTHER -> when (this) {
            HinglishStrings -> "Anya Sewa"
            HindiStrings -> "अन्य सेवा"
            else -> "Other"
        }
    }
}

val HinglishStrings = AppStrings(
    navCounter = "Counter",
    navCustomers = "Grahak",
    navForms = "Forms",
    navRates = "Rates",
    newBill = "Naya Bill",
    save = "Save Karein",
    cancel = "Cancel",
    delete = "Hatayein",
    edit = "Badlein",
    searchHint = "Naam, phone ya bill khojein...",
    all = "Sabhi",
    paid = "JAMA",
    partial = "AADHA",
    udhaar = "UDHAAR",
    clear = "Clear",
    call = "Call",
    whatsapp = "WhatsApp",
    sharePdf = "PDF Bhejein",
    close = "Band Karein",
    add = "Jodein",
    notes = "Note / Jankari",
    optional = "Optional",
    todaySummary = "Aaj Ka Hisaab",
    todayCollection = "Aaj Ki Kamai",
    billsToday = "Aaj Ke Bills",
    totalPendingUdhaar = "Kul Baaki Udhaar",
    pendingCustomersSuffix = "grahakon par baaki",
    activeForms = "Chalu Forms",
    readyForPickupSuffix = "taiyar hain",
    quickActions = "Turant Kaam",
    serviceRatesBtn = "Rate List",
    pendingFormsBtn = "Form Status",
    udhaarListBtn = "Udhaar Khata",
    recentBills = "Haal Ke Bills",
    setupShopBannerTitle = "Apni Dukan Ki Jankari Bharein",
    setupShopBannerSubtitle = "Receipt par aapka Shop Name, Phone aur CSC ID print hoga",
    emptyBillsTitle = "Abhi koi bill nahi bana hai",
    emptyBillsSubtitle = "Naya bill banane ke liye neeche 'Naya Bill' button dabayein",
    createNewBill = "Naya Bill Banayein",
    stepCustomer = "1. Grahak Chunein",
    selectOrAddCustomer = "Purane grahak ko search karein ya naya jodein",
    addNewCustomer = "+ Naya Grahak",
    customerName = "Grahak Ka Naam *",
    customerPhone = "Mobile Number *",
    villageAddress = "Gaon / Pata",
    stepServices = "2. Sewa (Service) Chunein",
    customItem = "+ Custom Sewa",
    serviceNameLabel = "Sewa Ka Naam",
    rateRupees = "Rate (₹)",
    quantity = "Matra",
    cartSummary = "Bill Ka Vivaran",
    totalAmount = "Kul Rashi (Total)",
    amountPaidLabel = "Jama Rashi (Paid ₹)",
    remainingUdhaar = "Baaki Udhaar",
    paymentMode = "Payment Ka Tarika",
    trackFormToggle = "Form / Application Status track karein",
    formReferenceHint = "Application / Token No. (Optional)",
    formRemarksHint = "Form Note (jaise: 7 din baad milega)",
    generateBillBtn = "Bill Save & Receipt Dekhein",
    billValidationNoItems = "Kam se kam ek service jodein",
    billValidationNoCustomer = "Grahak ka naam aur mobile number daalein",
    billReceiptTitle = "SEWA RASEED (RECEIPT)",
    invoiceNo = "Bill No.",
    dateLabel = "Tarikh",
    billTo = "Grahak",
    itemHeader = "Sewa",
    qtyHeader = "Qty",
    amountHeader = "Rashi",
    shareWhatsappText = "WhatsApp Receipt",
    sharePdfReceipt = "PDF Share Karein",
    printBill = "Print Karein",
    printStandard = "A4 / A5 Paper",
    printThermal = "Thermal Slip",
    thankYouReceipt = "Aapke sahyog ke liye dhanyawad!",
    customersTitle = "Grahak Khata & Udhaar",
    filterUdhaarOnly = "Udhaar Baaki",
    filterClearOnly = "Hisaab Clear",
    emptyCustomersTitle = "Abhi koi grahak darj nahi hai",
    emptyCustomersSubtitle = "Pehla bill banate hi grahak ka khata apne aap ban jayega",
    totalBilled = "Kul Billing",
    pendingBalance = "Baaki Udhaar",
    recordPayment = "Udhaar Jama Karein",
    sendReminder = "Udhaar Reminder",
    billHistory = "Bills Ka Record",
    paymentHistory = "Jama Kiya Gaya Udhaar",
    setlleAmountLabel = "Kitna Jama Hua (₹)",
    settleFullBtn = "Poora Baaki",
    paymentSavedMsg = "Udhaar payment jama ho gaya!",
    formsTitle = "Form & Application Tracker",
    addFormEntry = "Naya Form",
    refNoLabel = "Token / App ID",
    advanceStatus = "Aage Badhayein",
    notifyReady = "Customer Ko Batayein",
    emptyFormsTitle = "Koi active form nahi hai",
    emptyFormsSubtitle = "Certificate ya card ka bill banate samay 'Form track karein' chalu karein",
    ratesAndShopTitle = "Rate List & Dukan Setup",
    shopDetailsHeader = "Dukan Ki Jankari (Receipt Header)",
    shopNameLabel = "Jan Sewa Kendra Ka Naam",
    ownerNameLabel = "Sanchalak / Proprietor Naam",
    shopPhoneLabel = "Dukan Mobile Number",
    shopAddressLabel = "Pata (Address)",
    cscIdLabel = "CSC / VLE ID (Optional)",
    languageLabel = "App Bhasha (Language)",
    serviceRatesHeader = "Sewa Rate List",
    addServiceBtn = "+ Nayi Sewa",
    serviceNameEnLabel = "Service Name (English)",
    serviceNameHiLabel = "Sewa Naam (Hindi)",
    defaultPriceLabel = "Standard Rate (₹)",
    categoryLabel = "Category",
    defaultTracksForm = "Is sewa mein Form Status track hota hai",
    shopSavedMsg = "Dukan ki jankari save ho gayi!"
)

val HindiStrings = AppStrings(
    navCounter = "काउंटर",
    navCustomers = "ग्राहक",
    navForms = "फॉर्म",
    navRates = "रेट लिस्ट",
    newBill = "नया बिल",
    save = "सहेजें",
    cancel = "रद्द करें",
    delete = "हटाएं",
    edit = "बदलें",
    searchHint = "नाम, मोबाइल या बिल खोजें...",
    all = "सभी",
    paid = "जमा",
    partial = "आंशिक",
    udhaar = "उधार",
    clear = "पूरा जमा",
    call = "कॉल करें",
    whatsapp = "व्हाट्सएप",
    sharePdf = "PDF भेजें",
    close = "बंद करें",
    add = "जोड़ें",
    notes = "टिप्पणी",
    optional = "वैकल्पिक",
    todaySummary = "आज का हिसाब",
    todayCollection = "आज की कमाई",
    billsToday = "आज के बिल",
    totalPendingUdhaar = "कुल बाकी उधार",
    pendingCustomersSuffix = "ग्राहकों पर बकाया",
    activeForms = "चालू फॉर्म",
    readyForPickupSuffix = "तैयार हैं",
    quickActions = "त्वरित कार्य",
    serviceRatesBtn = "रेट लिस्ट",
    pendingFormsBtn = "फॉर्म स्थिति",
    udhaarListBtn = "उधार खाता",
    recentBills = "हाल के बिल",
    setupShopBannerTitle = "अपनी दुकान का विवरण भरें",
    setupShopBannerSubtitle = "रसीद पर आपकी दुकान का नाम, फोन और CSC ID छपेगा",
    emptyBillsTitle = "अभी कोई बिल नहीं बना है",
    emptyBillsSubtitle = "पहला बिल बनाने के लिए नीचे 'नया बिल' बटन दबाएं",
    createNewBill = "नया बिल बनाएं",
    stepCustomer = "1. ग्राहक चुनें",
    selectOrAddCustomer = "पुराने ग्राहक को खोजें या नया जोड़ें",
    addNewCustomer = "+ नया ग्राहक",
    customerName = "ग्राहक का नाम *",
    customerPhone = "मोबाइल नंबर *",
    villageAddress = "गाँव / पता",
    stepServices = "2. सेवा चुनें",
    customItem = "+ अन्य सेवा",
    serviceNameLabel = "सेवा का नाम",
    rateRupees = "शुल्क (₹)",
    quantity = "संख्या",
    cartSummary = "बिल विवरण",
    totalAmount = "कुल राशि",
    amountPaidLabel = "जमा राशि (₹)",
    remainingUdhaar = "बाकी उधार",
    paymentMode = "भुगतान का तरीका",
    trackFormToggle = "आवेदन / फॉर्म स्थिति ट्रैक करें",
    formReferenceHint = "आवेदन / टोकन नंबर (वैकल्पिक)",
    formRemarksHint = "फॉर्म नोट (जैसे: 7 दिन में तैयार)",
    generateBillBtn = "बिल सहेजें और रसीद देखें",
    billValidationNoItems = "कृपया कम से कम एक सेवा जोड़ें",
    billValidationNoCustomer = "ग्राहक का नाम और मोबाइल नंबर दर्ज करें",
    billReceiptTitle = "सेवा रसीद",
    invoiceNo = "बिल नं.",
    dateLabel = "दिनांक",
    billTo = "ग्राहक",
    itemHeader = "सेवा",
    qtyHeader = "मात्रा",
    amountHeader = "राशि",
    shareWhatsappText = "व्हाट्सएप रसीद",
    sharePdfReceipt = "PDF साझा करें",
    printBill = "प्रिंट करें",
    printStandard = "A4 / A5 पेपर",
    printThermal = "थर्मल स्लिप",
    thankYouReceipt = "आपकी सेवा में सदैव तत्पर! धन्यवाद।",
    customersTitle = "ग्राहक खाता और उधार",
    filterUdhaarOnly = "उधार बाकी",
    filterClearOnly = "हिसाब बराबर",
    emptyCustomersTitle = "अभी कोई ग्राहक दर्ज नहीं है",
    emptyCustomersSubtitle = "बिल बनाते ही ग्राहक का खाता स्वतः बन जाएगा",
    totalBilled = "कुल बिलिंग",
    pendingBalance = "बाकी उधार",
    recordPayment = "उधार जमा करें",
    sendReminder = "उधार रिमाइंडर",
    billHistory = "बिल रिकॉर्ड",
    paymentHistory = "जमा भुगतान इतिहास",
    setlleAmountLabel = "जमा राशि (₹)",
    settleFullBtn = "पूरा बकाया",
    paymentSavedMsg = "उधार भुगतान सहेजा गया!",
    formsTitle = "फॉर्म एवं आवेदन ट्रैकर",
    addFormEntry = "नया फॉर्म",
    refNoLabel = "आवेदन / टोकन ID",
    advanceStatus = "स्थिति आगे बढ़ाएं",
    notifyReady = "ग्राहक को सूचित करें",
    emptyFormsTitle = "कोई सक्रिय फॉर्म नहीं है",
    emptyFormsSubtitle = "बिल बनाते समय 'फॉर्म ट्रैक करें' चालू करें",
    ratesAndShopTitle = "रेट लिस्ट और दुकान सेटअप",
    shopDetailsHeader = "दुकान का विवरण (रसीद हेडर)",
    shopNameLabel = "जन सेवा केंद्र का नाम",
    ownerNameLabel = "संचालक का नाम",
    shopPhoneLabel = "दुकान मोबाइल नंबर",
    shopAddressLabel = "पता",
    cscIdLabel = "CSC / VLE ID (वैकल्पिक)",
    languageLabel = "ऐप भाषा",
    serviceRatesHeader = "सेवा शुल्क सूची",
    addServiceBtn = "+ नई सेवा",
    serviceNameEnLabel = "सेवा नाम (English)",
    serviceNameHiLabel = "सेवा नाम (हिंदी)",
    defaultPriceLabel = "मानक शुल्क (₹)",
    categoryLabel = "श्रेणी",
    defaultTracksForm = "इस सेवा में फॉर्म स्थिति ट्रैक करें",
    shopSavedMsg = "दुकान का विवरण सहेजा गया!"
)

val EnglishStrings = AppStrings(
    navCounter = "Counter",
    navCustomers = "Customers",
    navForms = "Forms",
    navRates = "Rates",
    newBill = "New Bill",
    save = "Save",
    cancel = "Cancel",
    delete = "Delete",
    edit = "Edit",
    searchHint = "Search name, phone or bill...",
    all = "All",
    paid = "PAID",
    partial = "PARTIAL",
    udhaar = "UDHAAR",
    clear = "Clear",
    call = "Call",
    whatsapp = "WhatsApp",
    sharePdf = "Share PDF",
    close = "Close",
    add = "Add",
    notes = "Notes",
    optional = "Optional",
    todaySummary = "Today's Counter",
    todayCollection = "Today's Collection",
    billsToday = "Bills Today",
    totalPendingUdhaar = "Total Pending Udhaar",
    pendingCustomersSuffix = "customers with dues",
    activeForms = "Active Forms",
    readyForPickupSuffix = "ready for pickup",
    quickActions = "Quick Actions",
    serviceRatesBtn = "Rate List",
    pendingFormsBtn = "Form Status",
    udhaarListBtn = "Udhaar Ledger",
    recentBills = "Recent Bills",
    setupShopBannerTitle = "Set Up Your Kendra Details",
    setupShopBannerSubtitle = "Your Shop Name, Phone & CSC ID appear on PDF and WhatsApp bills",
    emptyBillsTitle = "No bills recorded yet",
    emptyBillsSubtitle = "Tap 'New Bill' below to create your first customer receipt",
    createNewBill = "Create New Bill",
    stepCustomer = "1. Select Customer",
    selectOrAddCustomer = "Search existing customer or add new",
    addNewCustomer = "+ New Customer",
    customerName = "Customer Name *",
    customerPhone = "Mobile Number *",
    villageAddress = "Village / Locality",
    stepServices = "2. Select Services",
    customItem = "+ Custom Item",
    serviceNameLabel = "Service Name",
    rateRupees = "Rate (₹)",
    quantity = "Qty",
    cartSummary = "Bill Summary",
    totalAmount = "Total Amount",
    amountPaidLabel = "Amount Paid (₹)",
    remainingUdhaar = "Balance Udhaar",
    paymentMode = "Payment Mode",
    trackFormToggle = "Track Form / Application Status",
    formReferenceHint = "Application / Token No. (Optional)",
    formRemarksHint = "Form Notes (e.g. Ready in 7 days)",
    generateBillBtn = "Save Bill & View Receipt",
    billValidationNoItems = "Please add at least one service",
    billValidationNoCustomer = "Enter customer name and phone number",
    billReceiptTitle = "SERVICE RECEIPT",
    invoiceNo = "Invoice No.",
    dateLabel = "Date",
    billTo = "Customer",
    itemHeader = "Service",
    qtyHeader = "Qty",
    amountHeader = "Amount",
    shareWhatsappText = "WhatsApp Receipt",
    sharePdfReceipt = "Share PDF",
    printBill = "Print Bill",
    printStandard = "A4 / A5 Paper",
    printThermal = "Thermal Slip",
    thankYouReceipt = "Thank you for visiting our Jan Sewa Kendra!",
    customersTitle = "Customer Ledger & Udhaar",
    filterUdhaarOnly = "Udhaar Due",
    filterClearOnly = "Settled",
    emptyCustomersTitle = "No customers yet",
    emptyCustomersSubtitle = "Customers are automatically saved when you create a bill",
    totalBilled = "Total Billed",
    pendingBalance = "Pending Udhaar",
    recordPayment = "Record Payment",
    sendReminder = "Udhaar Reminder",
    billHistory = "Bill History",
    paymentHistory = "Udhaar Payments",
    setlleAmountLabel = "Amount Received (₹)",
    settleFullBtn = "Full Due",
    paymentSavedMsg = "Udhaar payment recorded!",
    formsTitle = "Form & Application Tracker",
    addFormEntry = "Add Form",
    refNoLabel = "Application / Token ID",
    advanceStatus = "Advance Status",
    notifyReady = "Notify Customer",
    emptyFormsTitle = "No tracked forms yet",
    emptyFormsSubtitle = "Enable 'Track Form Status' while billing certificates or cards",
    ratesAndShopTitle = "Rate Catalog & Shop Setup",
    shopDetailsHeader = "Shop Details (Receipt Header)",
    shopNameLabel = "Jan Sewa Kendra Name",
    ownerNameLabel = "Proprietor Name",
    shopPhoneLabel = "Shop Mobile Number",
    shopAddressLabel = "Shop Address",
    cscIdLabel = "CSC / VLE ID (Optional)",
    languageLabel = "App Language",
    serviceRatesHeader = "Service Rate List",
    addServiceBtn = "+ Add Service",
    serviceNameEnLabel = "Service Name (English)",
    serviceNameHiLabel = "Service Name (Hindi)",
    defaultPriceLabel = "Standard Rate (₹)",
    categoryLabel = "Category",
    defaultTracksForm = "Track application status by default",
    shopSavedMsg = "Shop details saved!"
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.HINGLISH -> HinglishStrings
    AppLanguage.HINDI -> HindiStrings
    AppLanguage.ENGLISH -> EnglishStrings
}

fun formatRupees(amount: Double): String {
    val format = NumberFormat.getNumberInstance(Locale("en", "IN"))
    format.maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
    format.minimumFractionDigits = 0
    return "₹${format.format(amount)}"
}

fun formatDateTime(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("en", "IN"))
    return sdf.format(Date(millis))
}

fun formatShortDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale("en", "IN"))
    return sdf.format(Date(millis))
}
