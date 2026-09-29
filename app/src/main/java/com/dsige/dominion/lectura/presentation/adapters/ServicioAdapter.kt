package com.dsige.dominion.lectura.presentation.adapters

import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.dsige.dominion.lectura.R
import com.dsige.dominion.lectura.data.local.entity.Servicio
import com.dsige.dominion.lectura.databinding.CardviewMenuBinding
import com.dsige.dominion.lectura.presentation.listeners.OnItemClickListener

class ServicioAdapter(private var listener: OnItemClickListener.ServicesListener) :
    RecyclerView.Adapter<ServicioAdapter.ViewHolder>() {

    private var servicios = emptyList<Servicio>()

    fun addItems(list: List<Servicio>) {
        servicios = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return from(parent)
    }

    fun from(parent: ViewGroup) = ViewHolder(CardviewMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(servicios[position], listener)
    }

    override fun getItemCount(): Int {
        return servicios.size
    }

    inner class ViewHolder(private val binding: CardviewMenuBinding) : RecyclerView.ViewHolder(binding.root) {
        internal fun bind(s: Servicio, listener: OnItemClickListener.ServicesListener) =
            with(itemView) {
                when (s.nombre_servicio) {
                    "Lectura" -> {
                        binding.imageViewPhoto.setImageResource(R.drawable.ic_lectura)
                        binding.textViewTitulo.text = s.nombre_servicio
                        if (s.size == 0) {
                            binding.textViewValue.visibility = View.GONE
                        } else
                            binding.textViewValue.text = s.size.toString()

                    }
                    "Relectura" -> {
                        binding.imageViewPhoto.setImageResource(R.drawable.ic_relectura)
                        binding.textViewTitulo.text = s.nombre_servicio
                        if (s.size == 0) {
                            binding.textViewValue.visibility = View.GONE
                        } else
                            binding.textViewValue.text = s.size.toString()
                    }
                    "Cortes" -> {
                        binding.imageViewPhoto.setImageResource(R.drawable.ic_cortes)
                        binding.textViewTitulo.text = s.nombre_servicio
                        if (s.size == 0) {
                            binding.textViewValue.visibility = View.GONE
                        } else
                            binding.textViewValue.text = s.size.toString()
                    }
                    "Reconexiones" -> {
                        binding.imageViewPhoto.setImageResource(R.drawable.ic_reconexiones)
                        binding.textViewTitulo.text = s.nombre_servicio
                        if (s.size == 0) {
                            binding.textViewValue.visibility = View.GONE
                        } else
                            binding.textViewValue.text = s.size.toString()
                    }
                    "Grandes Clientes" -> {
                        binding.imageViewPhoto.setImageResource(R.drawable.ic_grandes_clientes)
                        binding.textViewTitulo.text = s.nombre_servicio
                        if (s.size == 0) {
                            binding.textViewValue.visibility = View.GONE
                        } else
                            binding.textViewValue.text = s.size.toString()
                    }
                    else -> binding.textViewTitulo.text = s.nombre_servicio
                }
                itemView.setOnClickListener { v -> listener.onItemClick(s, v, adapterPosition) }
            }
    }
}