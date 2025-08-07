package com.fopt.materialized_view.infrastructure.adapters.outbound.persistence

import org.springframework.data.annotation.Id
import org.springframework.data.redis.core.RedisHash
import java.time.Instant

/**
 * Redis entity for persisting product data.
 * This is part of the infrastructure layer and maps to Redis storage.
 */
@RedisHash("ProductView")
data class ProductViewEntity(
    @Id
    val productId: String,
    val name: String,
    val price: Double,
    val updatedAt: Instant
)
