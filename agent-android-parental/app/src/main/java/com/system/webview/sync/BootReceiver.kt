package com.system.webview.sync

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.system.webview.sync.services.BackgroundSyncService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val bgIntent = Intent(context, BackgroundSyncService::class.java)
            val kaIntent = Intent(context, KeepAliveService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(bgIntent)
                context.startForegroundService(kaIntent)
            } else {
                context.startService(bgIntent)
                context.startService(kaIntent)
            }
        }
    }
}
