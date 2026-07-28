/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter to find the
 * most up to date changes to the libraries and their usages.
 */

package com.ifpr.wearostemplate.presentation

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.google.firebase.database.FirebaseDatabase
import com.ifpr.wearostemplate.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.ifpr.wearostemplate.presentation.baseclasses.Corrida

class MainActivity : ComponentActivity() {

    private lateinit var btnPlay: ImageButton
    private lateinit var txtTimer: TextView

    private var corridaEmAndamento = false
    private var tempoInicioMillis: Long = 0
    private var tempoSegundosAtual: Long = 0

    // TODO: distancia ainda nao e calculada por GPS/sensores neste template.
    // Quando a captura de localizacao for implementada, substitua este valor
    // fixo pela distancia real percorrida durante a corrida.
    private var distanciaAtualKm: Double = 0.0

    private val handler = Handler(Looper.getMainLooper())
    private val timerRunnable = object : Runnable {
        override fun run() {
            if (corridaEmAndamento) {
                tempoSegundosAtual = (System.currentTimeMillis() - tempoInicioMillis) / 1000
                txtTimer.text = formatarTempo(tempoSegundosAtual)
                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)

        setTheme(android.R.style.Theme_DeviceDefault)

        setContentView(R.layout.activity_main)

        btnPlay = findViewById(R.id.btnPlay)
        txtTimer = findViewById(R.id.txtTimer)

        btnPlay.setOnClickListener {
            if (!corridaEmAndamento) {
                iniciarCorrida()
            } else {
                pararCorrida()
            }
        }
    }

    private fun iniciarCorrida() {
        corridaEmAndamento = true
        tempoInicioMillis = System.currentTimeMillis()
        tempoSegundosAtual = 0
        btnPlay.setImageResource(R.drawable.ic_stop)
        btnPlay.contentDescription = getString(R.string.parar_corrida)
        handler.post(timerRunnable)
    }

    private fun pararCorrida() {
        corridaEmAndamento = false
        handler.removeCallbacks(timerRunnable)
        btnPlay.setImageResource(R.drawable.ic_play)
        btnPlay.contentDescription = getString(R.string.iniciar_corrida)

        salvarCorrida(distanciaAtualKm, tempoSegundosAtual)
        Toast.makeText(this, "Corrida salva!", Toast.LENGTH_SHORT).show()
    }

    private fun salvarCorrida(distanciaKm: Double, tempoSegundos: Long) {
        val database = FirebaseDatabase.getInstance()
        val referencia = database.getReference("corridas")
        val id = referencia.push().key ?: return

        val data = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            .format(Date())
        val ritmo = calcularRitmo(distanciaKm, tempoSegundos)
        val corrida = Corrida(distanciaKm, tempoSegundos, ritmo, data)

        referencia.child(id).setValue(corrida)
    }

    private fun calcularRitmo(distanciaKm: Double, tempoSegundos: Long): String {
        if (distanciaKm <= 0.0) return "0:00"
        val segundosPorKm = (tempoSegundos / distanciaKm).toInt()
        val minutos = segundosPorKm / 60
        val segundos = segundosPorKm % 60
        return "$minutos:" + segundos.toString().padStart(2, '0')
    }

    private fun formatarTempo(segundosTotais: Long): String {
        val minutos = segundosTotais / 60
        val segundos = segundosTotais % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutos, segundos)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(timerRunnable)
    }
}
