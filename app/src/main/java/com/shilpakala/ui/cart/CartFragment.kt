package com.shilpakala.ui.cart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.shilpakala.data.CartManager
import com.shilpakala.data.Sculpture
import com.shilpakala.databinding.FragmentCartBinding
import com.shilpakala.utils.WhatsAppHelper

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!
    private lateinit var cartAdapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ── Cart RecyclerView ──────────────────────────────────────────
        cartAdapter = CartAdapter(emptyList()) { sculpture ->
            CartManager.removeItem(sculpture.id)
        }
        binding.cartRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.cartRecycler.adapter = cartAdapter

        // ── Observe cart changes ───────────────────────────────────────
        CartManager.cartItems.observe(viewLifecycleOwner) { items ->
            cartAdapter.updateItems(items)
            updateUI(items)
        }

        // ── Clear all ──────────────────────────────────────────────────
        binding.clearBtn.setOnClickListener {
            CartManager.clear()
        }

        // ── WhatsApp Order button ──────────────────────────────────────
        binding.whatsappOrderBtn.setOnClickListener { btn ->
            btn.animate()
                .scaleX(0.95f).scaleY(0.95f).setDuration(70).withEndAction {
                    btn.animate().scaleX(1f).scaleY(1f)
                        .setDuration(240)
                        .setInterpolator(OvershootInterpolator(2f))
                        .start()
                    val message = CartManager.buildOrderMessage()
                    if (message.isNotEmpty()) {
                        WhatsAppHelper.sendCartOrder(requireContext(), message)
                    }
                }.start()
        }
    }

    private fun updateUI(items: List<Sculpture>) {
        val isEmpty = items.isEmpty()
        binding.emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.cartContent.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.clearBtn.visibility = if (isEmpty) View.GONE else View.VISIBLE

        if (!isEmpty) {
            // Item count label
            binding.itemsLabel.text = "Items (${items.size})"

            // Subtotal
            val total = items.sumOf { priceAsNumber(it.price) }
            val formatted = "₹${formatPrice(total)}"
            binding.subtotalText.text = formatted
            binding.totalText.text = formatted

            // Animate summary in
            binding.whatsappOrderBtn.translationY = 30f
            binding.whatsappOrderBtn.alpha = 0f
            binding.whatsappOrderBtn.animate()
                .translationY(0f).alpha(1f).setDuration(400)
                .setInterpolator(OvershootInterpolator(1.5f))
                .start()
        }
    }

    private fun priceAsNumber(price: String): Long =
        price.replace("₹", "").replace(",", "").trim().toLongOrNull() ?: 0L

    private fun formatPrice(amount: Long): String {
        val s = amount.toString()
        return when {
            s.length <= 3 -> s
            s.length <= 5 -> s.dropLast(3) + "," + s.takeLast(3)
            else -> {
                val last3 = s.takeLast(3)
                val rest = s.dropLast(3)
                val grouped = rest.reversed().chunked(2).joinToString(",").reversed()
                "$grouped,$last3"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}