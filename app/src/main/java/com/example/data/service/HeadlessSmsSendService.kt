package com.example.data.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

class HeadlessSmsSendService : Service() {
    override fun onBind(intent: Intent?): IBinder? {
        Log.d("HeadlessSmsSendService", "Binding headless SMS send service.")
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("HeadlessSmsSendService", "Headless SMS received request to send.")
        return START_NOT_STICKY
    }
}
