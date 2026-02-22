package com.epcqr.generator.data

import java.util.UUID

data class DraftFolder(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class PaymentDraft(
    val id: String = UUID.randomUUID().toString(),
    var name: String = "New Payment",
    var folderId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis(),

    // EPC fixed fields
    val serviceTag: String = "BCD",
    val version: String = "002",
    val characterSet: String = "1",
    val identification: String = "SCT",

    // Payment fields
    var bic: String = "",
    var beneficiaryName: String = "",
    var beneficiaryIBAN: String = "",
    var amount: String = "",
    var purpose: String = "",
    var structuredReference: String = "",
    var unstructuredRemittance: String = "",
    var information: String = ""
) {
    val isValid: Boolean
        get() = beneficiaryName.isNotBlank() &&
                beneficiaryIBAN.isNotBlank() &&
                com.epcqr.generator.utils.IBANValidator.validate(beneficiaryIBAN)

    val hasAmount: Boolean
        get() = amount.isNotBlank() &&
                (amount.replace(',', '.').toDoubleOrNull() ?: 0.0) > 0
}