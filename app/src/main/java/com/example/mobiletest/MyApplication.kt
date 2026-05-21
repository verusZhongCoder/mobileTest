package com.example.mobiletest

import android.app.Application
import com.tencent.mmkv.MMKV

class MyApplication : Application() {
    companion object {
        lateinit var instance: MyApplication
            private set
    }
    
    override fun onCreate() {
        super.onCreate()
        MMKV.initialize(this)
        instance = this
    }
}