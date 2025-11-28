package dev.esandamzapp.saborperuapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.esandamzapp.saborperuapp.data.model.HistoryItem
import dev.esandamzapp.saborperuapp.data.remote.ApiClient
import dev.esandamzapp.saborperuapp.data.repository.HistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HistoryViewModel : ViewModel() {

    private val repository = HistoryRepository(ApiClient.instance)

    private val _history = MutableStateFlow<List<HistoryItem>>(emptyList())
    val history: StateFlow<List<HistoryItem>> = _history

    fun loadHistory(usuarioId: Int) {
        viewModelScope.launch {
            try {
                _history.value = repository.getHistory(usuarioId)
            } catch (e: Exception) {
                e.printStackTrace()
                _history.value = emptyList()
            }
        }
    }

    private val _latestMeal = MutableStateFlow<HistoryItem?>(null)
    val latestMeal: StateFlow<HistoryItem?> = _latestMeal

    fun loadLatestMeal(usuarioId: Int) {
        viewModelScope.launch {
            try {
                _latestMeal.value = repository.getLatestMeal(usuarioId)
            } catch (e: Exception) {
                e.printStackTrace()
                _latestMeal.value = null
            }
        }
    }

}
