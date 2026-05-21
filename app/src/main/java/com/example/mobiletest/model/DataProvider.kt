package com.example.mobiletest.model

import android.util.Log
import com.example.mobiletest.model.entry.ShipResponse
import com.google.gson.Gson
import com.tencent.mmkv.MMKV
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object DataProvider {
    private const val TAG = "DataProvider"
    private const val SHIP_DATA_KEY = "ship_data_key"
    private val mmkv = MMKV.defaultMMKV()
    private val gson = Gson()
    fun getShipResponse(forceLoad: Boolean = false): Flow<ShipResponse> = flow {
        var needLoad = forceLoad
        var localData: ShipResponse? = null
        getLocalData().let { data ->
            localData = data
            if (data != null)
                emit(data)
            needLoad = needLoad || data == null
            if (!needLoad && data!!.isExpired()) {
                needLoad = true
                clearCache()
            }
        }
        if (needLoad) {
            try {
                val response = ShipService.getShipResponse()
                if (response != null) {
                    saveToLocal(response)
                    emit(response)
                }
            } catch (e: Exception) {
                if (localData == null) {
                    throw e
                } else {
                    Log.e(TAG, "getShipResponse 失败：${e.message}")
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    private fun getLocalData(): ShipResponse? {
        val json = mmkv.decodeString(SHIP_DATA_KEY)
        return if (json != null) {
            gson.fromJson(json, ShipResponse::class.java)
        } else {
            null
        }
    }

    private fun saveToLocal(response: ShipResponse) {
        val json = gson.toJson(response)
        mmkv.encode(SHIP_DATA_KEY, json)
    }

    private fun clearCache() {
        mmkv.removeValueForKey(SHIP_DATA_KEY)
    }
}

fun ShipResponse.isExpired(): Boolean {
    return if (expiryTime.isNotEmpty()) {
        val expiryTimestamp = expiryTime.toLongOrNull() ?: 0L
        val currentTimestamp = System.currentTimeMillis() / 1000
        currentTimestamp >= expiryTimestamp
    } else {
        true
    }
}