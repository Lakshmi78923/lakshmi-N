package com.shilpakala.data

data class Sculpture(
    val id: String,
    val title: String,
    val description: String,
    val productId: String,
    val imageUrl: String,
    val origin: String,
    val material: String,
    val price: String,
    val dimensions: String,
    val category: String = "All"
)
