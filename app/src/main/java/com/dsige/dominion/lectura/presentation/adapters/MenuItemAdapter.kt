package com.dsige.dominion.lectura.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dsige.dominion.lectura.data.local.entity.MenuPrincipal
import com.dsige.dominion.lectura.databinding.CardviewComboBinding
import com.dsige.dominion.lectura.presentation.listeners.OnItemClickListener

class MenuItemAdapter(var listener: OnItemClickListener.MenuListener) :
        RecyclerView.Adapter<MenuItemAdapter.ViewHolder>() {
    private var menus = emptyList<MenuPrincipal>()

    fun addItems(list: List<MenuPrincipal>) {
        menus = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return from(parent)
    }

    fun from(parent: ViewGroup) = ViewHolder(CardviewComboBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(menus[position], listener)
    }

    override fun getItemCount(): Int {
        return menus.size
    }

    inner class ViewHolder(private val binding: CardviewComboBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(m: MenuPrincipal, listener: OnItemClickListener.MenuListener) = with(itemView) {
            binding.textViewNombre.text = m.title
            itemView.setOnClickListener { v -> listener.onItemClick(m, v, adapterPosition) }
        }
    }
}