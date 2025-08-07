package com.fopt.materialized_view.domain.ports

import com.fopt.materialized_view.domain.model.Product
import com.fopt.materialized_view.domain.model.ProductId

/**
 * Port (interface) for product repository operations.
 * This is part of the domain layer and defines the contract for persistence operations.
 */
interface ProductRepository {
    suspend fun save(product: Product): Product
    suspend fun findById(productId: ProductId): Product?
    suspend fun findAll(): List<Product>
    suspend fun count(): Long
    suspend fun deleteById(productId: ProductId): Boolean
    suspend fun existsById(productId: ProductId): Boolean
}
