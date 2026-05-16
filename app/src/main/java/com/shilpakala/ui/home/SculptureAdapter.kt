package com.shilpakala.ui.home

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import androidx.core.app.ActivityOptionsCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.shilpakala.R
import com.shilpakala.data.CartManager
import com.shilpakala.data.Sculpture
import com.shilpakala.databinding.ItemSculptureBinding
import com.shilpakala.ui.detail.DetailActivity

class SculptureAdapter(
    private val activity: Activity,
    private var sculptures: List<Sculpture>
) : RecyclerView.Adapter<SculptureAdapter.ViewHolder>() {

    private val animatedPositions = mutableSetOf<Int>()

    inner class ViewHolder(val binding: ItemSculptureBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSculptureBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val sculpture = sculptures[position]
        val b = holder.binding

        b.titleText.text    = sculpture.title
        b.originText.text   = sculpture.origin.uppercase()
        b.priceText.text    = sculpture.price
        b.categoryBadge.text = sculpture.category
        b.imageView.transitionName = "sculpture_image_${sculpture.id}"

        Glide.with(activity)
            .load(sculpture.imageUrl)
            .placeholder(R.drawable.shimmer_placeholder)
            .error(R.drawable.shimmer_placeholder)
            .centerCrop()
            .transition(DrawableTransitionOptions.withCrossFade(500))
            .into(b.imageView)

        // ── Add to Cart button ───────────────────────────────────────────
        updateCartButton(b, sculpture)

        b.addToCartBtn.setOnClickListener {
            it.animate()
                .scaleX(0.90f).scaleY(0.90f).setDuration(80).withEndAction {
                    it.animate().scaleX(1f).scaleY(1f)
                        .setDuration(220)
                        .setInterpolator(OvershootInterpolator(2.5f))
                        .start()
                    if (CartManager.isInCart(sculpture.id)) {
                        CartManager.removeItem(sculpture.id)
                    } else {
                        CartManager.addItem(sculpture)
                    }
                    updateCartButton(b, sculpture)
                }.start()
        }

        // ── Wishlist button ──────────────────────────────────────────────
        b.wishlistBtn.setOnClickListener { btn ->
            btn.animate().scaleX(1.3f).scaleY(1.3f).setDuration(120).withEndAction {
                btn.animate().scaleX(1f).scaleY(1f).setDuration(180).start()
            }.start()
        }

        // ── Card tap → Detail ────────────────────────────────────────────
        b.cardView.setOnClickListener {
            val intent = Intent(activity, DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_SCULPTURE_ID, sculpture.id)
                putExtra(DetailActivity.EXTRA_TRANSITION_NAME, b.imageView.transitionName)
            }
            val options = ActivityOptionsCompat.makeSceneTransitionAnimation(
                activity, b.imageView, b.imageView.transitionName
            )
            activity.startActivity(intent, options.toBundle())
        }

        // ── Staggered entry animation ─────────────────────────────────────
        if (position !in animatedPositions) {
            animatedPositions.add(position)
            val delay = (position * 60L).coerceAtMost(700L)
            b.cardView.alpha = 0f
            b.cardView.translationY = 60f
            b.cardView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500)
                .setStartDelay(delay)
                .setInterpolator(OvershootInterpolator(1.1f))
                .start()
        }
    }

    private fun updateCartButton(b: ItemSculptureBinding, sculpture: Sculpture) {
        val inCart = CartManager.isInCart(sculpture.id)
        b.addToCartBtn.text = if (inCart) "✓ Added" else "Add to Cart"
        b.addToCartBtn.setBackgroundResource(
            if (inCart) R.drawable.chip_selected_bg else R.drawable.cart_button_bg
        )
    }

    fun updateList(newList: List<Sculpture>) {
        sculptures = newList
        animatedPositions.clear()
        notifyDataSetChanged()
    }

    override fun getItemCount() = sculptures.size
}
