package com.amjtok.app

import android.content.Intent
import android.provider.Settings
import android.service.quicksettings.TileService

class AMJTOKTileService : TileService() {
    override fun onClick() {
        super.onClick()
        if (Settings.canDrawOverlays(this)) {
            startService(Intent(this, FloatingWindowService::class.java))
        } else {
            val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivityAndCollapse(intent)
        }
    }
}
