package com.shilpakala.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/**
 * In-memory cart singleton.
 * Exposes LiveData so the cart badge and CartFragment react automatically.
 */
object CartManager {

    private val _cartItems = MutableLiveData<MutableList<Sculpture>>(mutableListOf())
    val cartItems: LiveData<MutableList<Sculpture>> = _cartItems

    val itemCount: Int get() = _cartItems.value?.size ?: 0

    fun addItem(sculpture: Sculpture) {
        val current = _cartItems.value ?: mutableListOf()
        if (current.none { it.id == sculpture.id }) {
            current.add(sculpture)
            _cartItems.value = current   // triggers observers
        }
    }

    fun removeItem(sculptureId: String) {
        val current = _cartItems.value ?: return
        current.removeAll { it.id == sculptureId }
        _cartItems.value = current
    }

    fun isInCart(sculptureId: String): Boolean =
        _cartItems.value?.any { it.id == sculptureId } == true

    fun clear() {
        _cartItems.value = mutableListOf()
    }

    /** Builds the WhatsApp order message for all items in cart. */
    fun buildOrderMessage(): String {
        val items = _cartItems.value ?: return ""
        if (items.isEmpty()) return ""

        val sb = StringBuilder()
        sb.appendLine("🛒 *New Order — ShilpaKala*")
        sb.appendLine()

        items.forEachIndexed { index, s ->
            sb.appendLine("${index + 1}. *${s.title}* (${s.productId}) — ${s.price}")
        }

        val total = items.sumOf { priceAsNumber(it.price) }
        if (total > 0) {
            sb.appendLine()
            sb.appendLine("*Total: ₹${formatPrice(total)}*")
        }

        sb.appendLine()
        sb.appendLine("Please confirm availability and arrange delivery. Thank you! 🙏")
        return sb.toString()
    }

    /** Builds a single-item "Buy Now" message. */
    fun buildBuyNowMessage(sculpture: Sculpture): String {
        return """
🛒 *Order — ShilpaKala*

*${sculpture.title}*
Product ID : ${sculpture.productId}
Origin     : ${sculpture.origin}
Material   : ${sculpture.material}
Dimensions : ${sculpture.dimensions}
Price      : ${sculpture.price}

Please confirm availability and arrange delivery. Thank you! 🙏
        """.trimIndent()
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /** Strips ₹ and commas, returns 0 on failure. */
    private fun priceAsNumber(price: String): Long {
        return price.replace("₹", "").replace(",", "").trim().toLongOrNull() ?: 0L
    }

    private fun formatPrice(amount: Long): String {
        // Basic Indian comma formatting: xx,xx,xxx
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
}
