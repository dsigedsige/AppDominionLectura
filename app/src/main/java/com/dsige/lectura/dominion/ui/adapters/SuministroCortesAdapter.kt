package com.dsige.lectura.dominion.ui.adapters

import android.annotation.SuppressLint
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import androidx.core.content.ContextCompat
import com.dsige.lectura.dominion.R
import com.dsige.lectura.dominion.data.local.model.SuministroCortes
import com.dsige.lectura.dominion.helper.Util
import com.dsige.lectura.dominion.ui.listeners.OnItemClickListener
import kotlinx.android.synthetic.main.cardview_suministro_cortes.view.*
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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.cardview_suministro_cortes, parent, false)
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(suministrosList[position], listener)
    }

    override fun getItemCount(): Int {
        return suministrosList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        internal fun bind(s: SuministroCortes, listener: OnItemClickListener.CorteListener) =
            with(itemView) {
                textViewOrden.text = String.format("Orden : %s", s.orden)
                textViewContrato.text = String.format("C : %s", s.suministro_Numero)
                textViewMedidor.text = String.format("M : %s", s.suministro_Medidor)
                textViewCliente.text = s.suministro_Cliente
                textViewDireccion.text = s.suministro_Direccion

                textViewUnidadLectura.visibility = View.VISIBLE
                textViewAvisoCorte.visibility = View.VISIBLE
                textViewUnidadLectura.text = String.format("U.L : %s", s.suministro_UnidadLectura)
                textViewAvisoCorte.text = String.format("A.C : %s", s.avisoCorte)
                itemView.setOnClickListener { v ->
                    listener.onItemClick(s, v, bindingAdapterPosition)
                }
                imageViewMap.visibility = View.GONE

                if (s.suministro_NoCortar == 1) {
                    cardViewPrincipal.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.colorAccent)
                    )
                } else {
                    cardViewPrincipal.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.colorWhite)
                    )
                }
                textViewFHAviso.text = String.format("%s %s", s.fechaAviso, s.horaAviso)
                textViewFVencimiento.text = String.format("%s", s.fechaVencimiento)
                if (s.vence.isNotEmpty()) {
                    if (s.vence.toInt() > 0) {
                        textViewVence.visibility = View.VISIBLE
                        textViewVence.text = String.format("Vence en: %s", s.vence)
                    } else {
                        textViewVence.visibility = View.GONE
                    }
                } else {
                    textViewVence.visibility = View.GONE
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