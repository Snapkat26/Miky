package com.example.data.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class MmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("MmsReceiver", "Incoming WAP PUSH WAP_PUSH_DELIVER_ACTION broadcast received.")
        // Default SMS client must receive and process WAP Push MMS
    }
}
