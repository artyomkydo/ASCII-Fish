package com.example.asciifish

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED &&
            context.getSharedPreferences("fish_settings", Context.MODE_PRIVATE).getBoolean("start_on_boot", false) &&
            Settings.canDrawOverlays(context)) {
            context.startService(Intent(context, FishOverlayService::class.java))
        }
    }
}
