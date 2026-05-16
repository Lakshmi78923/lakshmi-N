package com.shilpakala.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/**
 * In-memory wishlist singleton.
 * Exposes LiveData so the WishlistFragment reacts automatically.
 */
object WishlistManager {

    private val _wishlistItems = MutableLiveData<MutableList<Sculpture>>(mutableListOf())
    val wishlistItems: LiveData<MutableList<Sculpture>> = _wishlistItems

    fun addItem(sculpture: Sculpture) {
        val current = _wishlistItems.value ?: mutableListOf()
        if (current.none { it.id == sculpture.id }) {
            current.add(sculpture)
            _wishlistItems.value = current
        }
    }

    fun removeItem(sculptureId: String) {
        val current = _wishlistItems.value ?: return
        current.removeAll { it.id == sculptureId }
        _wishlistItems.value = current
    }

    fun isInWishlist(sculptureId: String): Boolean =
        _wishlistItems.value?.any { it.id == sculptureId } == true

    fun clear() {
        _wishlistItems.value = mutableListOf()
    }
}
