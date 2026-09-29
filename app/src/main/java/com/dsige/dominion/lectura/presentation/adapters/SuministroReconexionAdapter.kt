package com.dsige.dominion.lectura.presentation.adapters

import android.annotation.SuppressLint
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import androidx.core.content.ContextCompat
import com.dsige.dominion.lectura.R
import com.dsige.dominion.lectura.data.local.entity.SuministroReconexion
import com.dsige.dominion.lectura.databinding.CardviewSuministroReconexionBinding
import com.dsige.dominion.lectura.helper.Util
import com.dsige.dominion.lectura.presentation.listeners.OnItemClickListener
import java.util.*

class SuministroReconexionAdapter(private var listener: OnItemClickListener.ReconexionListener) :
    RecyclerView.Adapter<SuministroReconexionAdapter.ViewHolder>() {

    private var suministros = emptyList<SuministroReconexion>()
    private var suministrosList: ArrayList<SuministroReconexion> = ArrayList()

    @SuppressLint("NotifyDataSetChanged")
    fun addItems(list: List<SuministroReconexion>) {
        suministros = list
        suministrosList = ArrayList(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder = ViewHolder(
        CardviewSuministroReconexionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(suministrosList[position], listener)
    }

    override fun getItemCount(): Int {
        return suministrosList.size
    }

    inner class ViewHolder(private val binding: CardviewSuministroReconexionBinding) :
        RecyclerView.ViewHolder(binding.root) {
        internal fun bind(
            s: SuministroReconexion, listener: OnItemClickListener.ReconexionListener
        ) = with(itemView) {
            binding.textViewOrden.text = String.format("Orden: %s", s.orden)
            binding.textViewContrato.text = String.format("C: %s", s.suministro_Numero)
            binding.textViewMedidor.text = String.format("M: %s", s.suministro_Medidor)
            binding.textViewCliente.text = s.suministro_Cliente
            binding.textViewTelefono.text = s.telefono
            binding.textViewDireccion.text = s.suministro_Direccion
            binding.textViewFHAviso.text = String.format("%s %s", s.fechaAviso, s.horaAviso)
            itemView.setOnClickListener { v -> listener.onItemClick(s, v, bindingAdapterPosition) }
            binding.imageViewMap.setOnClickListener { v ->
                listener.onItemClick(s, v, bindingAdapterPosition)
            }
            binding.textViewTelefono.setOnClickListener { v ->
                listener.onItemClick(s, v, bindingAdapterPosition)
            }
            binding.imageViewMap.visibility = View.GONE

            if (s.suministroTomarFoto == 1) {
                binding.cardViewPrincipal.setCardBackgroundColor(
                    ContextCompat.getColor(itemView.context, R.color.colorYellow)
                )
            } else {
                binding.cardViewPrincipal.setCardBackgroundColor(
                    ContextCompat.getColor(itemView.context, R.color.colorWhite)
                )
            }
        }
    }

    fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(charSequence: CharSequence): FilterResults {
                return FilterResults()
            }

            @SuppressLint("NotifyDataSetChanged")
            override fun publishResults(
                charSequence: CharSequence,
                filterResults: FilterResults
            ) {
                suministrosList.clear()
                val keyword = charSequence.toString()
                if (keyword.isEmpty()) {
                    suministrosList.addAll(suministros)
                } else {
                    val filteredList = ArrayList<SuministroReconexion>()
                    for (s: SuministroReconexion in suministros) {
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