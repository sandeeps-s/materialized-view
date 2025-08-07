package com.fopt.materialized_view.infrastructure.adapters.inbound.rest.dto

import java.time.Instant

/**
 * Data Transfer Object for Product REST API responses.
 * This isolates the REST layer from domain models.
 */
data class ProductDto(
    val productId: String,
    val name: String,
    val price: Double,
    val formattedPrice: String,
    val updatedAt: Instant,
    val isExpensive: Boolean,
    val isCheap: Boolean
)
