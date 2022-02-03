package com.dsige.lectura.dominion.ui.adapters

import android.annotation.SuppressLint
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import com.dsige.lectura.dominion.R
import com.dsige.lectura.dominion.data.local.model.SuministroReconexion
import com.dsige.lectura.dominion.helper.Util
import com.dsige.lectura.dominion.ui.listeners.OnItemClickListener
import kotlinx.android.synthetic.main.cardview_suministro_reconexion.view.*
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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.cardview_suministro_reconexion, parent, false)
        return ViewHolder(v!!)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(suministrosList[position], listener)
    }

    override fun getItemCount(): Int {
        return suministrosList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        internal fun bind(
            s: SuministroReconexion, listener: OnItemClickListener.ReconexionListener
        ) = with(itemView) {
            textViewOrden.text = String.format("Orden: %s", s.orden)
            textViewContrato.text = String.format("C: %s", s.suministro_Numero)
            textViewMedidor.text = String.format("M: %s", s.suministro_Medidor)
            textViewCliente.text = s.suministro_Cliente
            textViewTelefono.text = s.telefono
            textViewDireccion.text = s.suministro_Direccion
            textViewFHAviso.text = String.format("%s %s", s.fechaAviso, s.horaAviso)
            textViewVence.text = String.format("Vence en: %s", s.vence)
            itemView.setOnClickListener { v -> listener.onItemClick(s, v, bindingAdapterPosition) }
            imageViewMap.setOnClickListener { v ->
                listener.onItemClick(s, v, bindingAdapterPosition)
            }
            textViewTelefono.setOnClickListener { v ->
                listener.onItemClick(s, v, bindingAdapterPosition)
            }
            imageViewMap.visibility = View.GONE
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