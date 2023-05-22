package com.dsige.lectura.dominion.ui.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import androidx.recyclerview.widget.RecyclerView
import com.dsige.lectura.dominion.R
import com.dsige.lectura.dominion.data.local.model.SuministroLectura
import com.dsige.lectura.dominion.databinding.CardviewSuministroBinding
import com.dsige.lectura.dominion.helper.Util.setMultiTextColor
import com.dsige.lectura.dominion.helper.Util.locale
import com.dsige.lectura.dominion.helper.annotation.Status.Companion.LECTURA
import com.dsige.lectura.dominion.helper.annotation.Status.Companion.RELECTURA
import com.dsige.lectura.dominion.ui.listeners.OnItemClickListener
import java.util.*

class SuministroLecturaAdapter(private var listener: OnItemClickListener.LecturaListener) :
    RecyclerView.Adapter<SuministroLecturaAdapter.ViewHolder>() {

    private var suministros = emptyList<SuministroLectura>()
    private var suministrosList: ArrayList<SuministroLectura> = ArrayList()

    @SuppressLint("NotifyDataSetChanged")
    fun addItems(list: List<SuministroLectura>) {
        suministros = list
        suministrosList = ArrayList(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return from(parent)
    }

    fun from(parent: ViewGroup) = ViewHolder(CardviewSuministroBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(suministrosList[position], listener)
    }

    override fun getItemCount(): Int {
        return suministrosList.size
    }

    inner class ViewHolder(private val binding: CardviewSuministroBinding) : RecyclerView.ViewHolder(binding.root) {
        internal fun bind(s: SuministroLectura, listener: OnItemClickListener.LecturaListener) =
            with(itemView) {
                if ((s.estado == LECTURA || s.estado == RELECTURA) && s.tipoCliente == 1) {
                    setMultiTextColor(
                        arrayListOf(
                            binding.textViewContrato,
                            binding.textViewMedidor,
                            binding.textViewCliente,
                            binding.textViewDireccion,
                            binding.textViewTelefono
                        ), itemView.context, R.color.colorRed
                    )
                } else {
                     setMultiTextColor(
                        arrayListOf(
                            binding.textViewContrato,
                            binding.textViewMedidor,
                            binding.textViewCliente,
                            binding.textViewDireccion,
                            binding.textViewTelefono
                        ), itemView.context, R.color.colorPrimary
                    )
                }
                binding.textViewOrden.text = String.format("Orden : %s", s.orden)
                binding.textViewContrato.text = String.format("C : %s", s.suministro_Numero)
                binding.textViewMedidor.text = String.format("M : %s", s.suministro_Medidor)
                binding.textViewCliente.text = s.suministro_Cliente
                binding.textViewTelefono.text = String.format("Telf : %s", s.telefono)
                binding.textViewNota.text = s.nota
                binding.textViewDireccion.text = s.suministro_Direccion
                itemView.setOnClickListener { v ->
                    listener.onItemClick(
                        s, v, bindingAdapterPosition
                    )
                }
                binding.imageViewMap.setOnClickListener { v ->
                    listener.onItemClick(
                        s, v, bindingAdapterPosition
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
            override fun publishResults(charSequence: CharSequence, filterResults: FilterResults) {
                suministrosList.clear()
                val keyword = charSequence.toString()
                if (keyword.isEmpty()) {
                    suministrosList.addAll(suministros)
                } else {
                    val filteredList = ArrayList<SuministroLectura>()
                    for (suministro: SuministroLectura in suministros) {
                        if (suministro.suministro_Numero.lowercase(locale).contains(keyword) ||
                            suministro.suministro_Cliente.lowercase(locale)
                                .contains(keyword) ||
                            suministro.suministro_Direccion.lowercase(locale)
                                .contains(keyword) ||
                            suministro.suministro_Medidor.contains(keyword)
                        ) {
                            filteredList.add(suministro)
                        }
                    }
                    suministrosList = filteredList
                }
                notifyDataSetChanged()
            }
        }
    }
}