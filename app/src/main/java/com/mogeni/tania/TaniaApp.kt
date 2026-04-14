package com.mogeni.tania

import android.app.Application
import com.mogeni.tania.player.MusicPlayerManager

class TaniaApp : Application() {
    
    val musicPlayerManager: MusicPlayerManager by lazy {
        MusicPlayerManager(this)
    }

    override fun onCreate() {
        super.onCreate()
    }
}
