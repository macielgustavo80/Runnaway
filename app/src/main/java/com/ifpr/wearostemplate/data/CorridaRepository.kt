package com.ifpr.wearostemplate.data

import android.content.Context
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.ifpr.wearostemplate.presentation.baseclasses.Corrida
import org.json.JSONArray
import org.json.JSONObject

class CorridaRepository(context: Context) {
    private val preferences = context.getSharedPreferences("runnaway_history", Context.MODE_PRIVATE)
    private val referencia = FirebaseDatabase.getInstance().getReference("corridas")

    fun salvar(corrida: Corrida, resultado: (Boolean, String?) -> Unit = { _, _ -> }) {
        salvarLocal(corrida)
        val id = corrida.criadoEm.takeIf { it > 0 }?.toString() ?: referencia.push().key
        if (id == null) {
            resultado(false, "Não foi possível criar o registro")
            return
        }
        referencia.child(id).setValue(corrida)
            .addOnSuccessListener { resultado(true, null) }
            .addOnFailureListener { resultado(false, it.localizedMessage) }
    }

    fun listarLocal(): List<Corrida> {
        val historico = JSONArray(preferences.getString(KEY, "[]"))
        return (historico.length() - 1 downTo 0).map { indice ->
            val item = historico.getJSONObject(indice)
            Corrida(item.optDouble("distancia"), item.optLong("tempo"),
                item.optString("ritmo"), item.optString("data"), item.optInt("passos"),
                item.optLong("criadoEm"))
        }
    }

    fun observar(onUpdate: (List<Corrida>) -> Unit, onError: (String) -> Unit) {
        referencia.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val remotas = snapshot.children.mapNotNull { it.getValue(Corrida::class.java) }
                val unificadas = (remotas + listarLocal())
                    .distinctBy { if (it.criadoEm > 0) it.criadoEm.toString() else "${it.data}-${it.tempo}-${it.distancia}" }
                    .sortedByDescending { it.criadoEm }
                onUpdate(unificadas)
            }

            override fun onCancelled(error: DatabaseError) = onError(error.message)
        })
    }

    private fun salvarLocal(corrida: Corrida) {
        val historico = JSONArray(preferences.getString(KEY, "[]"))
        historico.put(JSONObject().apply {
            put("distancia", corrida.distancia)
            put("tempo", corrida.tempo)
            put("ritmo", corrida.ritmo)
            put("data", corrida.data)
            put("passos", corrida.passos)
            put("criadoEm", corrida.criadoEm)
        })
        preferences.edit().putString(KEY, historico.toString()).apply()
    }

    private companion object { const val KEY = "corridas" }
}
