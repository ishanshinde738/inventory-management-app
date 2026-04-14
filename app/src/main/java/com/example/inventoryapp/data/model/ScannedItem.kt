// com.example.inventoryapp/ScannedItem.kt
package com.example.inventoryapp.data.model

data class ScannedItem(
    val rawContent: String, // The full raw content from the barcode/QR
    val manufacturingDate: String?, // Parsed manufacturing date
    val expiryDate: String? // Parsed expiry date
) {
    companion object {
        // A simple parser function. This is crucial and depends on your QR/barcode content format.
        // For demonstration, we'll look for "MFG:" and "EXP:"
        fun parseFromBarcodeContent(content: String): ScannedItem {
            var mfgDate: String? = null
            var expDate: String? = null

            // Example parsing: look for "MFG:YYYY-MM-DD" and "EXP:YYYY-MM-DD"
            val mfgRegex = "MFG:(\\d{4}-\\d{2}-\\d{2})".toRegex()
            val expRegex = "EXP:(\\d{4}-\\d{2}-\\d{2})".toRegex()

            mfgRegex.find(content)?.let {
                mfgDate = it.groupValues[1]
            }
            expRegex.find(content)?.let {
                expDate = it.groupValues[1]
            }

            return ScannedItem(rawContent = content, manufacturingDate = mfgDate, expiryDate = expDate)
        }
    }
}