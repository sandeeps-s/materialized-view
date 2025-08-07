package com.fopt.materialized_view

import org.springframework.data.annotation.Id
import org.springframework.data.redis.core.RedisHash
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import java.time.Instant

@RedisHash("ProductView")
data class ProductView(
    @field:NotBlank(message = "Product ID cannot be blank")
    @Id
    val productId: String,

    @field:NotBlank(message = "Product name cannot be blank")
    val name: String,

    @field:Positive(message = "Price must be positive")
    val price: Double,

    val updatedAt: Instant
)
