package dev.esandamzapp.saborperuapp.data.repository


import dev.esandamzapp.saborperuapp.data.model.BarcodeReadResponse
import dev.esandamzapp.saborperuapp.data.model.ProductLookupResponse
import dev.esandamzapp.saborperuapp.data.remote.ApiClient
import okhttp3.MultipartBody

class BarcodeRepository {
    private val api = ApiClient.instance

    suspend fun readBarcode(filePart: MultipartBody.Part): BarcodeReadResponse {
        return api.readBarcode(filePart)
    }

    suspend fun lookupProduct(code: String): ProductLookupResponse {
        return api.lookupProduct(code)
    }
}
