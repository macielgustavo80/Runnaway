package com.ifpr.wearostemplate.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import com.ifpr.wearostemplate.R
import com.ifpr.wearostemplate.data.CorridaRepository
import com.ifpr.wearostemplate.presentation.baseclasses.Corrida
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CorridaActivity : ComponentActivity(), LocationListener, SensorEventListener {
    private lateinit var txtTempo: TextView
    private lateinit var txtDistancia: TextView
    private lateinit var txtRitmo: TextView
    private lateinit var txtStatus: TextView
    private lateinit var btnPausar: ImageButton
    private lateinit var locationManager: LocationManager
    private lateinit var sensorManager: SensorManager

    private val handler = Handler(Looper.getMainLooper())
    private var inicioAtivo = 0L
    private var tempoAcumulado = 0L
    private var pausado = false
    private var distanciaGpsMetros = 0.0
    private var ultimaLocalizacao: Location? = null
    private var passos = 0
    private var ultimoContadorPassos: Int? = null
    private var sensorPassosDisponivel = false
    private var ultimoPassoEm = 0L
    private var gpsPronto = false
    private var finalizada = false

    private val tick = object : Runnable {
        override fun run() {
            atualizarTela()
            handler.postDelayed(this, 500)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(android.R.style.Theme_DeviceDefault)
        setContentView(R.layout.activity_corrida)
        txtTempo = findViewById(R.id.txtTempo)
        txtDistancia = findViewById(R.id.txtDistancia)
        txtRitmo = findViewById(R.id.txtRitmo)
        txtStatus = findViewById(R.id.txtStatus)
        btnPausar = findViewById(R.id.btnPausar)
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager

        inicioAtivo = SystemClock.elapsedRealtime()
        handler.post(tick)
        pedirPermissoesEIniciarSensores()

        btnPausar.setOnClickListener { alternarPausa() }
        findViewById<ImageButton>(R.id.btnParar).setOnClickListener { finalizarCorrida() }
    }

    private fun pedirPermissoesEIniciarSensores() {
        val faltantes = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACTIVITY_RECOGNITION)
            .filter { ActivityCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (faltantes.isEmpty()) iniciarSensores()
        else ActivityCompat.requestPermissions(this, faltantes.toTypedArray(), REQUEST_PERMISSIONS)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, results: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, results)
        if (requestCode == REQUEST_PERMISSIONS) iniciarSensores()
    }

    private fun iniciarSensores() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 1f, this)
        } else txtStatus.text = "GPS sem permissão • distância indisponível"

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED) {
            val sensorPassos = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
                ?: sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
            sensorPassosDisponivel = sensorPassos != null
            sensorPassos?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
        }
    }

    private fun alternarPausa() {
        if (pausado) {
            pausado = false
            inicioAtivo = SystemClock.elapsedRealtime()
            ultimaLocalizacao = null
            btnPausar.setImageResource(R.drawable.ic_pause)
            btnPausar.contentDescription = "Pausar corrida"
        } else {
            tempoAcumulado += SystemClock.elapsedRealtime() - inicioAtivo
            pausado = true
            ultimaLocalizacao = null
            btnPausar.setImageResource(R.drawable.ic_play)
            btnPausar.contentDescription = "Continuar corrida"
        }
        atualizarTela()
    }

    override fun onLocationChanged(location: Location) {
        if (pausado || !location.hasAccuracy() || location.accuracy > 30f) return
        gpsPronto = true
        ultimaLocalizacao?.let { anterior ->
            val trecho = anterior.distanceTo(location).toDouble()
            val intervalo = (location.elapsedRealtimeNanos - anterior.elapsedRealtimeNanos) / 1_000_000_000.0
            val velocidade = if (intervalo > 0) trecho / intervalo else 0.0
            // Descarta deriva do GPS parado e saltos impossíveis para uma corrida.
            if (intervalo in 0.5..15.0) {
                val trechoValido = when {
                    location.isMock && velocidade > 12.0 -> 3.0 * intervalo
                    trecho in 2.0..100.0 && velocidade in 0.5..12.0 -> trecho
                    else -> 0.0
                }
                distanciaGpsMetros += trechoValido
            }
        }
        ultimaLocalizacao = location
        atualizarTela()
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_STEP_DETECTOR -> if (!pausado) registrarPassos(1)
            Sensor.TYPE_STEP_COUNTER -> {
                val atual = event.values[0].toInt()
                val anterior = ultimoContadorPassos
                ultimoContadorPassos = atual
                if (!pausado && anterior != null) registrarPassos((atual - anterior).coerceAtLeast(0))
            }
        }
    }

    private fun registrarPassos(quantidade: Int) {
        if (quantidade == 0) return
        passos += quantidade
        ultimoPassoEm = SystemClock.elapsedRealtime()
        atualizarTela()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun atualizarTela() {
        val tempoMs = tempoAcumulado + if (pausado) 0 else SystemClock.elapsedRealtime() - inicioAtivo
        val segundos = tempoMs / 1000
        val horas = segundos / 3600
        val minutos = (segundos % 3600) / 60
        txtTempo.text = String.format(Locale.getDefault(), "%02d:%02d:%02d", horas, minutos, segundos % 60)
        val distanciaMetros = distanciaAtualMetros()
        txtDistancia.text = String.format(Locale.getDefault(), "%.3f", distanciaMetros / 1000.0)
        txtRitmo.text = calcularRitmo(distanciaMetros / 1000.0, segundos)
        val movimento = if (SystemClock.elapsedRealtime() - ultimoPassoEm < 4_000) "em movimento" else "parado"
        val fonte = if (gpsPronto) "GPS ativo" else "aguardando GPS preciso"
        txtStatus.text = if (pausado) "PAUSADA • $passos passos" else "$fonte • $movimento • $passos passos"
    }

    private fun finalizarCorrida() {
        if (finalizada) return
        finalizada = true
        if (!pausado) tempoAcumulado += SystemClock.elapsedRealtime() - inicioAtivo
        val segundos = tempoAcumulado / 1000
        val distanciaKm = distanciaAtualMetros() / 1000.0
        val data = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val corrida = Corrida(distanciaKm, segundos, calcularRitmo(distanciaKm, segundos), data, passos,
            System.currentTimeMillis())
        CorridaRepository(this).salvar(corrida) { sincronizada, erro ->
            val mensagem = if (sincronizada) "Corrida salva e sincronizada"
                else "Salva no relógio; Firebase: ${erro ?: "sem conexão"}"
            Toast.makeText(applicationContext, mensagem, Toast.LENGTH_LONG).show()
        }
        Toast.makeText(this, "Corrida salva • sincronização automática", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun calcularRitmo(distanciaKm: Double, segundos: Long): String {
        // Antes de 20 metros a margem de erro produz um ritmo enganoso.
        if (distanciaKm < 0.02 || segundos <= 0) return "--:--"
        val segundosPorKm = (segundos / distanciaKm).toInt()
        return "${segundosPorKm / 60}:${(segundosPorKm % 60).toString().padStart(2, '0')}"
    }

    private fun distanciaAtualMetros() = distanciaGpsMetros

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        locationManager.removeUpdates(this)
        sensorManager.unregisterListener(this)
        super.onDestroy()
    }

    private companion object {
        const val REQUEST_PERMISSIONS = 42
    }
}
