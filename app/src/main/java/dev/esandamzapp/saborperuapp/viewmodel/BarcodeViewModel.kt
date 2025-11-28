package dev.esandamzapp.saborperuapp.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.esandamzapp.saborperuapp.data.model.BarcodeReadResponse
import dev.esandamzapp.saborperuapp.data.model.ProductLookupResponse
import dev.esandamzapp.saborperuapp.data.repository.BarcodeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

class BarcodeViewModel : ViewModel() {
    private val repo = BarcodeRepository()

    private val _barcodeResult = MutableStateFlow<BarcodeReadResponse?>(null)
    val barcodeResult: StateFlow<BarcodeReadResponse?> = _barcodeResult

    private val _productInfo = MutableStateFlow<ProductLookupResponse?>(null)
    val productInfo: StateFlow<ProductLookupResponse?> = _productInfo

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun scanImage(filePart: MultipartBody.Part) {
        viewModelScope.launch {
            try {
                val result = repo.readBarcode(filePart)
                _barcodeResult.value = result
                val code = result.detected_barcodes.firstOrNull()?.code
                if (code != null) {
                    _productInfo.value = repo.lookupProduct(code)
                } else {
                    _error.value = "No barcode detected"
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}
