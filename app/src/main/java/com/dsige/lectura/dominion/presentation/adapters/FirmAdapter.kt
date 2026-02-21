package com.dsige.lectura.dominion.presentation.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dsige.lectura.dominion.data.local.entity.Photo
import com.dsige.lectura.dominion.databinding.CardviewFirmBinding
import com.dsige.lectura.dominion.helper.Util
import com.dsige.lectura.dominion.presentation.listeners.OnItemClickListener
import com.squareup.picasso.Picasso
import java.io.File

class FirmAdapter(private val listener: OnItemClickListener.PhotoListener) :
        RecyclerView.Adapter<FirmAdapter.ViewHolder>() {

    private var firms = emptyList<Photo>()

    @SuppressLint("NotifyDataSetChanged")
    fun addItems(list: List<Photo>) {
        firms = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return from(parent)
    }

    fun from(parent: ViewGroup) = ViewHolder(CardviewFirmBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(firms[position], listener)
    }

    override fun getItemCount(): Int {
        return firms.size
    }

    inner class ViewHolder(private val binding: CardviewFirmBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(p: Photo, listener: OnItemClickListener.PhotoListener) = with(itemView) {
            val f = File(Util.getFolder(itemView.context), p.rutaFoto)
            Picasso.get().load(f).into(binding.imageViewFirm)
            binding.textViewName.text = String.format("%s", p.rutaFoto)
            itemView.setOnClickListener { view -> listener.onItemClick(p, view, bindingAdapterPosition) }
        }
    }
}