package dev.esandamzapp.saborperuapp.data.model

data class BarcodeDetected(
    val code: String,
    val type: String
)

data class BarcodeReadResponse(
    val detected_barcodes: List<BarcodeDetected>
)
