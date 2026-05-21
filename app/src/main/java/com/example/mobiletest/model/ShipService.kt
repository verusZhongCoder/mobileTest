package com.example.mobiletest.model

import android.util.Log
import com.example.mobiletest.MyApplication
import com.example.mobiletest.R
import com.example.mobiletest.model.entry.ShipResponse
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ShipService {
    private const val TAG = "ShipService"
    private val gson by lazy { Gson() }

    suspend fun getShipResponse(): ShipResponse? = withContext(Dispatchers.IO) {
        runCatching {
            MyApplication
                .instance
                .resources
                .openRawResource(R.raw.booking)
                .bufferedReader()
                .use { it.readText() }
                .let { gson.fromJson(it, ShipResponse::class.java) }
        }.getOrElse { e ->
            Log.e(TAG, "getShipResponse 失败: ${e.message}")
            null
        }
    }
}