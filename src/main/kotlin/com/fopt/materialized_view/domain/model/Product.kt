package com.fopt.materialized_view.domain.model

import java.time.Instant

/**
 * Product domain entity representing the core business concept of a product.
 * This is part of the domain layer and contains business logic and rules.
 */
data class Product(
    val productId: ProductId,
    val name: ProductName,
    val price: Money,
    val updatedAt: Instant
) {

    companion object {
        fun create(
            productId: String,
            name: String,
            price: Double,
            updatedAt: Instant = Instant.now()
        ): Product {
            return Product(
                productId = ProductId(productId),
                name = ProductName(name),
                price = Money(price),
                updatedAt = updatedAt
            )
        }
    }

    fun updatePrice(newPrice: Double, updatedAt: Instant = Instant.now()): Product {
        return copy(
            price = Money(newPrice),
            updatedAt = updatedAt
        )
    }

    fun updateName(newName: String, updatedAt: Instant = Instant.now()): Product {
        return copy(
            name = ProductName(newName),
            updatedAt = updatedAt
        )
    }

    fun isExpensive(): Boolean = price.value > 1000.0

    fun isCheap(): Boolean = price.value < 50.0
}
