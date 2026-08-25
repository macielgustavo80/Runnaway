package com.ifpr.wearostemplate.presentation

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ifpr.wearostemplate.R
import com.ifpr.wearostemplate.data.CorridaRepository

class PerfilActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)
        val repository = CorridaRepository(this)
        val corridaAdapter = CorridaAdapter(repository.listarLocal())
        findViewById<RecyclerView>(R.id.rvHistorico).apply {
            layoutManager = LinearLayoutManager(this@PerfilActivity)
            adapter = corridaAdapter
        }
        findViewById<Button>(R.id.btnSair).setOnClickListener { finish() }
        repository.observar(
            onUpdate = { corridaAdapter.atualizar(it) },
            onError = { Toast.makeText(this, "Histórico local. Firebase: $it", Toast.LENGTH_SHORT).show() }
        )
    }
}
