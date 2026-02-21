package com.dsige.lectura.dominion.presentation.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dsige.lectura.dominion.data.local.entity.DetalleGrupo
import com.dsige.lectura.dominion.databinding.CardviewComboBinding
import com.dsige.lectura.dominion.presentation.listeners.OnItemClickListener

class DetalleGrupoAdapter(private val listener: OnItemClickListener.DetalleGrupoListener) :
        RecyclerView.Adapter<DetalleGrupoAdapter.ViewHolder>() {

    private var detalleGrupo = emptyList<DetalleGrupo>()

    @SuppressLint("NotifyDataSetChanged")
    fun addItems(list: List<DetalleGrupo>) {
        detalleGrupo = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return from(parent)
    }

    fun from(parent: ViewGroup) = ViewHolder(CardviewComboBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(detalleGrupo[position], listener)
    }

    override fun getItemCount(): Int {
        return detalleGrupo.size
    }

    inner class ViewHolder(private val binding: CardviewComboBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(d: DetalleGrupo, listener: OnItemClickListener.DetalleGrupoListener) = with(itemView) {
            binding.textViewNombre.text = d.descripcion
            itemView.setOnClickListener { view -> listener.onItemClick(d, view, bindingAdapterPosition) }
        }
    }
}