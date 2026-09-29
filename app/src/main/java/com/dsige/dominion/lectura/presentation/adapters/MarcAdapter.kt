package com.dsige.dominion.lectura.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dsige.dominion.lectura.data.local.entity.Marca
import com.dsige.dominion.lectura.databinding.CardviewComboBinding
import com.dsige.dominion.lectura.presentation.listeners.OnItemClickListener
class MarcAdapter(private val listener: OnItemClickListener.MarcaListener) :
        RecyclerView.Adapter<MarcAdapter.ViewHolder>() {

    private var marca = emptyList<Marca>()

    fun addItems(list: List<Marca>) {
        marca = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return from(parent)
    }

    fun from(parent: ViewGroup) = ViewHolder(CardviewComboBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(marca[position], listener)
    }

    override fun getItemCount(): Int {
        return marca.size
    }

    inner class ViewHolder(private val binding: CardviewComboBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(m: Marca, listener: OnItemClickListener.MarcaListener) = with(itemView) {
            binding.textViewNombre.text = String.format("%s", m.nombre)
            itemView.setOnClickListener { view -> listener.onItemClick(m, view, adapterPosition) }
        }
    }
}