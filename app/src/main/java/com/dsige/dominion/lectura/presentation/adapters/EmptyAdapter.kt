package com.dsige.dominion.lectura.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dsige.dominion.lectura.databinding.LayoutEmptyBinding

class EmptyAdapter(private val content: String) : RecyclerView.Adapter<EmptyAdapterHolder>() {
    override fun getItemCount(): Int {
        return 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = EmptyAdapterHolder.from(parent, content)
    override fun onBindViewHolder(holder: EmptyAdapterHolder, position: Int) {

    }
}

class EmptyAdapterHolder(val content: String, val binding: LayoutEmptyBinding) : RecyclerView.ViewHolder(binding.root) {
    companion object {
        fun from(parent: ViewGroup, content: String) = EmptyAdapterHolder(content, LayoutEmptyBinding.inflate(
            LayoutInflater.from(parent.context), parent, false).apply {
                this.tvMessage.text = content
        })
    }
}