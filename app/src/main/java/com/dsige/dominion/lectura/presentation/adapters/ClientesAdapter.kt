package com.dsige.dominion.lectura.presentation.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import androidx.recyclerview.widget.RecyclerView
import com.dsige.dominion.lectura.data.local.entity.GrandesClientes
import com.dsige.dominion.lectura.databinding.CardviewClientesBinding
import com.dsige.dominion.lectura.helper.Util
import com.dsige.dominion.lectura.presentation.listeners.OnItemClickListener
import java.util.*

class
ClientesAdapter(private var listener: OnItemClickListener.ClientesListener) : RecyclerView.Adapter<ClientesAdapter.ViewHolder>() {

    private var clientes = emptyList<GrandesClientes>()
    private var clientesList: ArrayList<GrandesClientes> = ArrayList()

    @SuppressLint("NotifyDataSetChanged")
    fun addItems(list: List<GrandesClientes>) {
        clientes = list
        clientesList = ArrayList(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return from(parent)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(Objects.requireNonNull(clientesList[position]), listener)
    }

    override fun getItemCount(): Int {
        return clientesList.size
    }

    fun from(parent: ViewGroup) = ViewHolder(CardviewClientesBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    inner class ViewHolder(private val binding: CardviewClientesBinding) : RecyclerView.ViewHolder(binding.root) {

        internal fun bind(s: GrandesClientes, listener: OnItemClickListener.ClientesListener) = with(itemView) {
            binding.textViewOrden.text = String.format("Orden : %s", s.ordenLectura)
            binding.textViewCodigoEMR.text = String.format("EMR : %s", s.codigoEMR)
            binding.textViewCliente.text = s.nombreCliente
            binding.textViewDireccion.text = s.direccion
            itemView.setOnClickListener { v -> listener.onItemClick(s, v, bindingAdapterPosition) }
        }
    }

    fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(charSequence: CharSequence): FilterResults {
                return FilterResults()
            }

            @SuppressLint("NotifyDataSetChanged")
            override fun publishResults(charSequence: CharSequence, filterResults: FilterResults) {
                clientesList.clear()
                val keyword = charSequence.toString()
                if (keyword.isEmpty()) {
                    clientesList.addAll(clientes)
                } else {
                    val filteredList = ArrayList<GrandesClientes>()
                    for (cliente: GrandesClientes in clientes) {
                        if (cliente.codigoEMR.lowercase(Locale.getDefault()).contains(keyword) ||
                                cliente.nombreCliente.lowercase(Util.locale).contains(keyword) ||
                                cliente.direccion.lowercase(Util.locale).contains(keyword)) {
                            filteredList.add(cliente)
                        }
                    }
                    clientesList = filteredList
                }
                notifyDataSetChanged()
            }
        }
    }
}