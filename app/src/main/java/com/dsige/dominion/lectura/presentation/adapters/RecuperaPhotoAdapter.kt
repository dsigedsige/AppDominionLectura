package com.dsige.dominion.lectura.presentation.adapters

import android.annotation.SuppressLint
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.ViewGroup
import com.dsige.dominion.lectura.R
import com.dsige.dominion.lectura.data.local.entity.Photo
import com.dsige.dominion.lectura.databinding.CardviewRecuperaFotoBinding
import com.dsige.dominion.lectura.helper.Util
import com.dsige.dominion.lectura.presentation.listeners.OnItemClickListener
import java.io.File

class RecuperaPhotoAdapter(private var listener: OnItemClickListener.PhotoListener) :
    RecyclerView.Adapter<RecuperaPhotoAdapter.ViewHolder>() {

    private var photos = emptyList<Photo>()

    @SuppressLint("NotifyDataSetChanged")
    fun addItems(list: List<Photo>) {
        photos = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return from(parent)
    }

    fun from(parent: ViewGroup) = ViewHolder(CardviewRecuperaFotoBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(photos[position], listener)
    }

    override fun getItemCount(): Int {
        return photos.size
    }

    inner class ViewHolder(private val binding: CardviewRecuperaFotoBinding) : RecyclerView.ViewHolder(binding.root) {
        internal fun bind(photo: Photo, listener: OnItemClickListener.PhotoListener) = with(itemView) {
            val f = File(Util.getFolder(itemView.context), photo.rutaFoto)
            if (f.exists()) {
                binding.imgPhoto.setImageResource(R.drawable.ic_ok)
            } else {
                binding.imgPhoto.setImageResource(R.drawable.ic_error)
            }
            binding.textView1.text = photo.iD_Suministro.toString()
            binding.textView2.text = photo.rutaFoto
            itemView.setOnClickListener { v -> listener.onItemClick(photo, v, bindingAdapterPosition) }
        }
    }
}