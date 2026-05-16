package com.shilpakala.ui.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.shilpakala.R
import com.shilpakala.data.Sculpture
import com.shilpakala.databinding.ItemCartBinding

class CartAdapter(
    private var items: List<Sculpture>,
    private val onRemove: (Sculpture) -> Unit
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val sculpture = items[position]
        val b = holder.binding

        b.cartItemTitle.text  = sculpture.title
        b.cartItemOrigin.text = "${sculpture.origin} · ${sculpture.material}"
        b.cartItemPrice.text  = sculpture.price

        Glide.with(holder.itemView.context)
            .load(sculpture.imageUrl)
            .placeholder(R.drawable.shimmer_placeholder)
            .centerCrop()
            .transition(DrawableTransitionOptions.withCrossFade(400))
            .into(b.cartItemImage)

        b.cartRemoveBtn.setOnClickListener {
            it.animate().scaleX(0.8f).scaleY(0.8f).setDuration(80).withEndAction {
                it.animate().scaleX(1f).scaleY(1f).setDuration(140).start()
                onRemove(sculpture)
            }.start()
        }
    }

    fun updateItems(newItems: List<Sculpture>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun getItemCount() = items.size
}
