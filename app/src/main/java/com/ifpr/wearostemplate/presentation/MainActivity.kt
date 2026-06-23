package com.ifpr.wearostemplate.presentation

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.ImageButton
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ifpr.wearostemplate.R

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setTheme(android.R.style.Theme_DeviceDefault)
        setContentView(R.layout.activity_main)

        val btnPlay = findViewById<ImageButton>(R.id.btnPlay)
        val pulse = AnimationUtils.loadAnimation(this, R.anim.pulse)
        btnPlay.startAnimation(pulse)

        btnPlay.setOnClickListener {
            startActivity(Intent(this, CorridaActivity::class.java))
        }

        findViewById<ImageView>(R.id.btnPerfil).setOnClickListener {
            startActivity(Intent(this, PerfilActivity::class.java))
        }
    }
}