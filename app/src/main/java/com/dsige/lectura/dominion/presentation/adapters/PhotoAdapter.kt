package com.dsige.lectura.dominion.presentation.adapters

import android.annotation.SuppressLint
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.dsige.lectura.dominion.R
import com.dsige.lectura.dominion.data.local.entity.Photo
import com.dsige.lectura.dominion.databinding.CardviewPhotoBinding
import com.dsige.lectura.dominion.helper.Util
import com.squareup.picasso.Callback
import com.squareup.picasso.Picasso
import java.io.File

class PhotoAdapter(private var listener: OnItemClickListener) :
    RecyclerView.Adapter<PhotoAdapter.ViewHolder>() {

    private var photos = emptyList<Photo>()

    @SuppressLint("NotifyDataSetChanged")
    fun addItems(list: List<Photo>) {
        photos = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return from(parent)
    }

    fun from(parent: ViewGroup) = ViewHolder(CardviewPhotoBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(photos[position], listener)
    }

    override fun getItemCount(): Int {
        return photos.size
    }

    inner class ViewHolder(private val binding : CardviewPhotoBinding) : RecyclerView.ViewHolder(binding.root) {
        internal fun bind(photo: Photo, listener: OnItemClickListener) = with(itemView) {
            val f = File(Util.getFolder(itemView.context), photo.rutaFoto)
            Picasso.get().load(f)
                .into(binding.imageViewPhoto, object : Callback {
                    override fun onSuccess() {
                        binding.progress.visibility = View.GONE
                    }

                    override fun onError(e: Exception?) {
                        binding.progress.visibility = View.GONE
                        binding.imageViewPhoto.setImageDrawable(
                            ContextCompat.getDrawable(
                                itemView.context,
                                R.drawable.no_imagen
                            )
                        )
                    }
                })
            binding.textViewPhoto.text = photo.rutaFoto
            itemView.setOnClickListener { v -> listener.onItemClick(photo, v, bindingAdapterPosition) }
        }
    }

    interface OnItemClickListener {
        fun onItemClick(photo: Photo, view: View, position: Int)
    }
}