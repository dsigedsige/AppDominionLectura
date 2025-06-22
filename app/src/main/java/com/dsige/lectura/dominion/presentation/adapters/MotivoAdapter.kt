package com.dsige.lectura.dominion.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dsige.lectura.dominion.data.local.entity.Motivo
import com.dsige.lectura.dominion.databinding.CardviewComboBinding
import com.dsige.lectura.dominion.presentation.listeners.OnItemClickListener

class MotivoAdapter(private val listener: OnItemClickListener.MotivoListener) :
        RecyclerView.Adapter<MotivoAdapter.ViewHolder>() {

    private var motivos = emptyList<Motivo>()

    fun addItems(list: List<Motivo>) {
        motivos = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return from(parent)
    }

    fun from(parent: ViewGroup) = ViewHolder(CardviewComboBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(motivos[position], listener)
    }

    override fun getItemCount(): Int {
        return motivos.size
    }

    inner class ViewHolder(private val binding: CardviewComboBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(m: Motivo, listener: OnItemClickListener.MotivoListener) = with(itemView) {
            binding.textViewNombre.text = m.descripcion
            itemView.setOnClickListener { view -> listener.onItemClick(m, view, adapterPosition) }
        }
    }
}