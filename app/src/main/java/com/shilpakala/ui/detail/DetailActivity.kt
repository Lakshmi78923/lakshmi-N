package com.shilpakala.ui.detail

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.shilpakala.R
import com.shilpakala.data.CartManager
import com.shilpakala.data.WishlistManager
import com.shilpakala.data.Sculpture
import com.shilpakala.data.SculptureRepository
import com.shilpakala.databinding.ActivityDetailBinding
import com.shilpakala.utils.WhatsAppHelper

class DetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_SCULPTURE_ID   = "sculpture_id"
        const val EXTRA_TRANSITION_NAME = "transition_name"
    }

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        postponeEnterTransition()

        val sculptureId    = intent.getStringExtra(EXTRA_SCULPTURE_ID) ?: return
        val transitionName = intent.getStringExtra(EXTRA_TRANSITION_NAME)
        val sculpture      = SculptureRepository.findById(sculptureId) ?: return

        // ── Hero image (shared element) ────────────────────────────────
        binding.heroImage.transitionName = transitionName
        Glide.with(this)
            .load(sculpture.imageUrl)
            .transition(DrawableTransitionOptions.withCrossFade(300))
            .into(binding.heroImage)
        binding.heroImage.post { startPostponedEnterTransition() }

        // ── Bind data ──────────────────────────────────────────────────
        binding.titleText.text       = sculpture.title
        binding.productIdText.text   = sculpture.productId
        binding.originText.text      = "${sculpture.origin}  ·  ${sculpture.material}"
        binding.dimensionsText.text  = sculpture.dimensions
        binding.priceText.text       = sculpture.price
        binding.descriptionText.text = sculpture.description

        // Spec rows
        buildSpecRow("Origin",     sculpture.origin)
        buildSpecRow("Material",   sculpture.material)
        buildSpecRow("Dimensions", sculpture.dimensions)
        buildSpecRow("Product ID", sculpture.productId)

        // ── Update cart button state ───────────────────────────────────
        updateCartButtonState(sculpture)
        updateWishlistButtonState(sculpture)

        // ── Entry animations ───────────────────────────────────────────
        animateIn(binding.infoPanel, dy = 40f, delay = 280, duration = 500)

        binding.bottomBar.translationY = 100f
        binding.bottomBar.alpha = 0f
        binding.bottomBar.animate()
            .translationY(0f).alpha(1f)
            .setDuration(480).setStartDelay(350)
            .setInterpolator(DecelerateInterpolator(2f))
            .start()

        // ── Interactions ───────────────────────────────────────────────
        binding.backButton.setOnClickListener { view ->
            view.animate().scaleX(0.80f).scaleY(0.80f).setDuration(80).withEndAction {
                view.animate().scaleX(1f).scaleY(1f).setDuration(180).start()
                onBackPressedDispatcher.onBackPressed()
            }.start()
        }

        // Add to Cart
        binding.addToCartBtn.setOnClickListener { view ->
            view.animate().scaleX(0.92f).scaleY(0.92f).setDuration(70).withEndAction {
                view.animate().scaleX(1f).scaleY(1f)
                    .setDuration(240).setInterpolator(OvershootInterpolator(2.5f)).start()

                if (CartManager.isInCart(sculpture.id)) {
                    CartManager.removeItem(sculpture.id)
                    Toast.makeText(this, "Removed from cart", Toast.LENGTH_SHORT).show()
                } else {
                    CartManager.addItem(sculpture)
                    Toast.makeText(this, "✓ Added to cart!", Toast.LENGTH_SHORT).show()
                }
                updateCartButtonState(sculpture)
            }.start()
        }

        // Wishlist
        binding.wishlistButton.setOnClickListener { view ->
            view.animate().scaleX(0.85f).scaleY(0.85f).setDuration(70).withEndAction {
                view.animate().scaleX(1f).scaleY(1f)
                    .setDuration(240).setInterpolator(OvershootInterpolator(2.5f)).start()

                if (WishlistManager.isInWishlist(sculpture.id)) {
                    WishlistManager.removeItem(sculpture.id)
                    Toast.makeText(this, "Removed from wishlist", Toast.LENGTH_SHORT).show()
                } else {
                    WishlistManager.addItem(sculpture)
                    Toast.makeText(this, "♥ Added to wishlist!", Toast.LENGTH_SHORT).show()
                }
                updateWishlistButtonState(sculpture)
            }.start()
        }

        // Buy Now via WhatsApp
        binding.enquireButton.setOnClickListener { view ->
            view.animate().scaleX(0.94f).scaleY(0.94f).setDuration(70).withEndAction {
                view.animate().scaleX(1f).scaleY(1f)
                    .setDuration(260).setInterpolator(OvershootInterpolator(2.4f)).start()
                val message = CartManager.buildBuyNowMessage(sculpture)
                WhatsAppHelper.buyNow(this, message)
            }.start()
        }
    }

    private fun updateCartButtonState(sculpture: Sculpture) {
        val inCart = CartManager.isInCart(sculpture.id)
        binding.addToCartBtn.text = if (inCart) "✓ In Cart" else "🛒  Add to Cart"
        binding.addToCartBtn.setBackgroundResource(
            if (inCart) R.drawable.chip_selected_bg else R.drawable.outlined_button_bg
        )
        if (inCart) {
            binding.addToCartBtn.setTextColor(getColor(R.color.bg_surface))
        } else {
            binding.addToCartBtn.setTextColor(getColor(R.color.accent_primary))
        }
    }

    private fun updateWishlistButtonState(sculpture: Sculpture) {
        val inWishlist = WishlistManager.isInWishlist(sculpture.id)
        binding.wishlistButton.setImageResource(
            if (inWishlist) R.drawable.ic_wishlist else R.drawable.ic_wishlist_border
        )
        // Tint red if in wishlist, otherwise standard
        binding.wishlistButton.imageTintList = android.content.res.ColorStateList.valueOf(
            if (inWishlist) getColor(android.R.color.holo_red_dark) else getColor(R.color.text_primary)
        )
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    private fun animateIn(view: View, dy: Float, delay: Long, duration: Long) {
        view.translationY = dy
        view.alpha = 0f
        view.animate()
            .translationY(0f).alpha(1f)
            .setDuration(duration).setStartDelay(delay)
            .setInterpolator(DecelerateInterpolator(2f))
            .start()
    }

    private fun buildSpecRow(label: String, value: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, resources.getDimensionPixelSize(R.dimen.spacing_md))
        }

        val labelView = TextView(this).apply {
            text = label
            setTextColor(getColor(R.color.text_secondary))
            textSize = 13f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.4f)
        }

        val valueView = TextView(this).apply {
            text = value
            setTextColor(getColor(R.color.text_primary))
            textSize = 13f
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.6f)
        }

        row.addView(labelView)
        row.addView(valueView)
        binding.specsContainer.addView(row)

        // Separator
        val sep = View(this).apply {
            setBackgroundColor(getColor(R.color.separator))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1
            ).apply { bottomMargin = resources.getDimensionPixelSize(R.dimen.spacing_md) }
        }
        binding.specsContainer.addView(sep)
    }
}
