package com.dsige.lectura.dominion.presentation.adapters

import android.annotation.SuppressLint
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import androidx.core.content.ContextCompat
import com.dsige.lectura.dominion.R
import com.dsige.lectura.dominion.data.local.entity.SuministroCortes
import com.dsige.lectura.dominion.databinding.CardviewSuministroCortesBinding
import com.dsige.lectura.dominion.helper.Util
import com.dsige.lectura.dominion.presentation.listeners.OnItemClickListener
import java.util.*

class SuministroCortesAdapter(private var listener: OnItemClickListener.CorteListener) :
    RecyclerView.Adapter<SuministroCortesAdapter.ViewHolder>() {

    private var suministros = emptyList<SuministroCortes>()
    private var suministrosList: ArrayList<SuministroCortes> = ArrayList()

    @SuppressLint("NotifyDataSetChanged")
    fun addItems(list: List<SuministroCortes>) {
        suministros = list
        suministrosList = ArrayList(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder = ViewHolder(
        CardviewSuministroCortesBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(suministrosList[position], listener)
    }

    override fun getItemCount(): Int = suministrosList.size


    inner class ViewHolder(private val binding: CardviewSuministroCortesBinding) :
        RecyclerView.ViewHolder(binding.root) {
        internal fun bind(s: SuministroCortes, listener: OnItemClickListener.CorteListener) =
            with(itemView) {
                binding.textViewOrden.text = String.format("Orden : %s", s.orden)
                binding.textViewContrato.text = String.format("C : %s", s.suministro_Numero)
                binding.textViewMedidor.text = String.format("M : %s", s.suministro_Medidor)
                binding.textViewCliente.text = s.suministro_Cliente
                binding.textViewDireccion.text = s.suministro_Direccion

                binding.textViewUnidadLectura.visibility = View.VISIBLE
                binding.textViewAvisoCorte.visibility = View.VISIBLE
                binding.textViewUnidadLectura.text =
                    String.format("U.L : %s", s.suministro_UnidadLectura)
                binding.textViewAvisoCorte.text = String.format("A.C : %s", s.avisoCorte)
                itemView.setOnClickListener { v ->
                    listener.onItemClick(s, v, bindingAdapterPosition)
                }
                binding.imageViewMap.visibility = View.GONE

                when (s.suministroTomarFoto) {
                    1 -> {
                        binding.cardViewPrincipal.setCardBackgroundColor(
                            ContextCompat.getColor(itemView.context, R.color.colorYellow)
                        )
                    }

                    else -> if (s.suministro_NoCortar == 1) {
                        binding.cardViewPrincipal.setCardBackgroundColor(
                            ContextCompat.getColor(itemView.context, R.color.colorAccent)
                        )
                    } else {
                        binding.cardViewPrincipal.setCardBackgroundColor(
                            ContextCompat.getColor(itemView.context, R.color.colorWhite)
                        )
                    }
                }

                binding.textViewFHAviso.text = String.format("%s %s", s.fechaAviso, s.horaAviso)
                binding.textViewFVencimiento.text = String.format("%s", s.fechaVencimiento)
                if (s.vence.isNotEmpty()) {
                    if (s.vence.toInt() > 0) {
                        binding.textViewVence.visibility = View.VISIBLE
                        binding.textViewVence.text = String.format("Vence en: %s", s.vence)
                    } else {
                        binding.textViewVence.visibility = View.GONE
                    }
                } else {
                    binding.textViewVence.visibility = View.GONE
                }

                itemView.setOnClickListener { v ->
                    listener.onItemClick(s, v, bindingAdapterPosition)
                }
            }
    }


    fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(charSequence: CharSequence): FilterResults {
                return FilterResults()
            }

            @SuppressLint("NotifyDataSetChanged")
            override fun publishResults(charSequence: CharSequence, filterResults: FilterResults) {
                suministrosList.clear()
                val keyword = charSequence.toString()
                if (keyword.isEmpty()) {
                    suministrosList.addAll(suministros)
                } else {
                    val filteredList = ArrayList<SuministroCortes>()
                    for (s: SuministroCortes in suministros) {
                        if (s.suministro_Numero.lowercase(Util.locale).contains(keyword) ||
                            s.suministro_Cliente.lowercase(Util.locale).contains(keyword) ||
                            s.suministro_Direccion.lowercase(Util.locale).contains(keyword) ||
                            s.suministro_Medidor.contains(keyword)
                        ) {
                            filteredList.add(s)
                        }
                    }
                    suministrosList = filteredList
                }
                notifyDataSetChanged()
            }
        }
    }
}