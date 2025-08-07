package com.fopt.materialized_view.application.handlers

import com.fopt.materialized_view.domain.model.Product
import com.fopt.materialized_view.domain.ports.ProductEventHandler
import com.fopt.materialized_view.domain.services.ProductDomainService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.time.Instant

/**
 * Application event handler that processes product change events.
 * This implements the domain port and coordinates with domain services.
 */
@Component
class ProductEventApplicationHandler(
    private val productDomainService: ProductDomainService
) : ProductEventHandler {

    private val logger = LoggerFactory.getLogger(ProductEventApplicationHandler::class.java)

    override suspend fun handleProductChanged(
        productId: String,
        name: String,
        price: Double,
        updatedAtMillis: Long
    ) {
        logger.info("🔄 [EVENT_HANDLER] Processing product change event for: $productId")
        val startTime = System.currentTimeMillis()

        try {
            val product = Product.create(
                productId = productId,
                name = name,
                price = price,
                updatedAt = Instant.ofEpochMilli(updatedAtMillis)
            )

            val savedProduct = productDomainService.createOrUpdateProduct(product)
            val processingTime = System.currentTimeMillis() - startTime

            logger.info("✅ [EVENT_HANDLER] Successfully processed product: ${savedProduct.name.value} in ${processingTime}ms")

        } catch (e: Exception) {
            val processingTime = System.currentTimeMillis() - startTime
            logger.error("❌ [EVENT_HANDLER] Failed to process product change event for: $productId in ${processingTime}ms", e)
            throw e
        }
    }
}
