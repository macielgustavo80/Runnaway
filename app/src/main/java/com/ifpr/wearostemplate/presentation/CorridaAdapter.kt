package com.ifpr.wearostemplate.presentation

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ifpr.wearostemplate.R
import com.ifpr.wearostemplate.presentation.baseclasses.Corrida
import java.util.Locale

class CorridaAdapter(private var listaCorridas: List<Corrida>) :
    RecyclerView.Adapter<CorridaAdapter.CorridaViewHolder>() {

    class CorridaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtData: TextView = itemView.findViewById(R.id.txtDataCorrida)
        val txtDistancia: TextView = itemView.findViewById(R.id.txtDistanciaCorrida)
        val txtTempo: TextView = itemView.findViewById(R.id.txtTempoCorrida)
        val txtDetalhes: TextView = itemView.findViewById(R.id.txtDetalhesCorrida)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CorridaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_corrida, parent, false)
        return CorridaViewHolder(view)
    }

    override fun onBindViewHolder(holder: CorridaViewHolder, position: Int) {
        val corrida = listaCorridas[position]
        holder.txtData.text = corrida.data
        holder.txtDistancia.text = String.format(Locale.getDefault(), "%.2f km", corrida.distancia)
        holder.txtTempo.text = formatarTempo(corrida.tempo)
        holder.txtDetalhes.text = "${corrida.ritmo} min/km  •  ${corrida.passos} passos"
    }

    override fun getItemCount() = listaCorridas.size

    fun atualizar(novaLista: List<Corrida>) {
        listaCorridas = novaLista
        notifyDataSetChanged()
    }

    private fun formatarTempo(segundosTotais: Long): String {
        val minutos = segundosTotais / 60
        val segundos = segundosTotais % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutos, segundos)
    }
}
