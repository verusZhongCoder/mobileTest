package com.example.mobiletest.shipList

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobiletest.model.DataProvider
import com.example.mobiletest.model.entry.ShipResponse
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ShipListViewModel: ViewModel() {
    companion object {
        private const val TAG = "ShipListViewModel"
    }
    private val _shipResponse = MutableStateFlow<ShipResponse?>(null)
    val shipResponse: StateFlow<ShipResponse?> = _shipResponse.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<Exception?>(null)
    val error: StateFlow<Exception?> = _error.asStateFlow()

    private var loadJob: Job? = null

    fun loadShipData(forceLoad: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                DataProvider.getShipResponse(forceLoad).collect { response ->
                    _shipResponse.value = response
                    _isLoading.value = false

                }
            } catch (e: Exception) {
                Log.e(TAG,"loadShipData 失败：${e.message}")
                _isLoading.value = false
                _error.value = e
            }
        }
    }
}