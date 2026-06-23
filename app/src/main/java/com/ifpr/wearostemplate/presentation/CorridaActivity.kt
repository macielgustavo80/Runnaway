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
    private var pausado = false
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var txtTempo: TextView
    private lateinit var btnPausar: ImageButton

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

        txtTempo = findViewById(R.id.txtTempo)
        btnPausar = findViewById(R.id.btnPausar)

        handler.postDelayed(tick, 1000)

        btnPausar.setOnClickListener {
            if (pausado) {
                pausado = false
                btnPausar.setImageResource(R.drawable.ic_pause)
                handler.postDelayed(tick, 1000)
            } else {
                pausado = true
                btnPausar.setImageResource(R.drawable.ic_play)
                handler.removeCallbacks(tick)
            }
        }

        findViewById<ImageButton>(R.id.btnParar).setOnClickListener {
            finish()
        }
    }

    private fun atualizarTempo() {
        val h = segundos / 3600
        val m = (segundos % 3600) / 60
        val s = segundos % 60
        txtTempo.text = String.format("%02d:%02d:%02d", h, m, s)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(tick)
    }
}