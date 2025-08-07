package com.fopt.materialized_view.domain.ports

import com.fopt.materialized_view.domain.model.Product

/**
 * Port for publishing product events to external systems.
 * This defines the contract for outbound messaging adapters.
 */
interface ProductEventPublisher {
    suspend fun publishProductUpdated(product: Product)
    suspend fun publishProductCreated(product: Product)
    suspend fun publishProductDeleted(productId: String)
}

/**
 * Port for handling incoming product change events.
 * This defines the contract for inbound event processing.
 */
interface ProductEventHandler {
    suspend fun handleProductChanged(
        productId: String,
        name: String,
        price: Double,
        updatedAtMillis: Long
    )
}
