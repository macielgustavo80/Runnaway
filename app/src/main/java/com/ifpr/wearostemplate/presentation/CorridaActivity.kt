package com.ifpr.wearostemplate.presentation

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.ifpr.wearostemplate.R

class CorridaActivity : ComponentActivity() {

    private var segundos = 0
    private val handler = Handler(Looper.getMainLooper())

    private val tick = object : Runnable {
        override fun run() {
            segundos++
            atualizarTempo()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(android.R.style.Theme_DeviceDefault)
        setContentView(R.layout.activity_corrida)

        handler.postDelayed(tick, 1000)

        findViewById<ImageButton>(R.id.btnParar).setOnClickListener {
            finish()
        }
    }

    private fun atualizarTempo() {
        val h = segundos / 3600
        val m = (segundos % 3600) / 60
        val s = segundos % 60
        val txtTempo = findViewById<TextView>(R.id.txtTempo)
        txtTempo.text = String.format("%02d:%02d:%02d", h, m, s)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(tick)
    }
}