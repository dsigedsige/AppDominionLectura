package com.dsige.lectura.dominion.presentation.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import androidx.recyclerview.widget.RecyclerView
import com.dsige.lectura.dominion.R
import com.dsige.lectura.dominion.data.local.entity.SuministroLectura
import com.dsige.lectura.dominion.databinding.CardviewSuministroBinding
import com.dsige.lectura.dominion.helper.Constants.LECTURA
import com.dsige.lectura.dominion.helper.Constants.RELECTURA
import com.dsige.lectura.dominion.helper.Util.setMultiTextColor
import com.dsige.lectura.dominion.helper.Util.locale
import com.dsige.lectura.dominion.presentation.listeners.OnItemClickListener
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

    fun from(parent: ViewGroup) = ViewHolder(
        CardviewSuministroBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(suministrosList[position], listener)
    }

    override fun getItemCount(): Int {
        return suministrosList.size
    }

    inner class ViewHolder(private val binding: CardviewSuministroBinding) :
        RecyclerView.ViewHolder(binding.root) {
        internal fun bind(s: SuministroLectura, listener: OnItemClickListener.LecturaListener) =
            with(binding) {
                when {
                    s.estado == LECTURA && s.tipoCliente == 1 -> {
                        setMultiTextColor(
                            arrayListOf(
                                textViewContrato,
                                textViewMedidor,
                                textViewCliente,
                                textViewDireccion,
                                textViewTelefono
                            ), itemView.context, R.color.colorRed
                        )
                    }
                    s.estado == RELECTURA && s.tipoCliente == 1 -> {
                        if (s.estadoBloqueo == 3) {
                            setMultiTextColor(
                                arrayListOf(
                                    textViewOrden,
                                    textViewContrato,
                                    textViewMedidor,
                                    textViewCliente,
                                    textViewDireccion,
                                    textViewTelefono,
                                    textViewNota
                                ), itemView.context, R.color.pink_pressed
                            )
                        } else {
                            setMultiTextColor(
                                arrayListOf(
                                    textViewContrato,
                                    textViewMedidor,
                                    textViewCliente,
                                    textViewDireccion,
                                    textViewTelefono
                                ), itemView.context, R.color.colorRed
                            )
                        }
                    }


                    else -> {
                        setMultiTextColor(
                            arrayListOf(
                                textViewContrato,
                                textViewMedidor,
                                textViewCliente,
                                textViewDireccion,
                                textViewTelefono
                            ), itemView.context, R.color.colorPrimary
                        )
                    }
                }
                textViewOrden.text = String.format("Orden : %s", s.orden)
                textViewContrato.text = String.format("C : %s", s.suministro_Numero)
                textViewMedidor.text = String.format("M : %s", s.suministro_Medidor)
                textViewCliente.text = s.suministro_Cliente
                textViewTelefono.text = String.format("Telf : %s", s.telefono)
                textViewNota.text = s.nota
                textViewDireccion.text = s.suministro_Direccion
                
                // Mostrar tipoLectura solo para estado RELECTURA (estado == 2)
                if (s.estado == RELECTURA && s.tipoLectura.isNotEmpty()) {
                    textViewTipoLectura.visibility = android.view.View.VISIBLE
                    textViewTipoLectura.text = s.tipoLectura
                } else {
                    textViewTipoLectura.visibility = android.view.View.GONE
                }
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