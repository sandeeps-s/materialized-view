package com.fopt.materialized_view.application.usecases

import com.fopt.materialized_view.domain.model.Product
import com.fopt.materialized_view.domain.model.ProductId
import com.fopt.materialized_view.domain.services.ProductDomainService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

/**
 * Application service that orchestrates product query operations.
 * This is part of the application layer and coordinates domain services.
 */
@Service
class ProductQueryUseCase(
    private val productDomainService: ProductDomainService
) {
    private val logger = LoggerFactory.getLogger(ProductQueryUseCase::class.java)

    suspend fun getProductById(productId: String): Product? {
        logger.info("🔍 [USE_CASE] Querying product by ID: $productId")
        val id = ProductId(productId)
        val startTime = System.currentTimeMillis()

        return try {
            val product = productDomainService.findProduct(id)
            val duration = System.currentTimeMillis() - startTime

            if (product != null) {
                logger.info("✅ [USE_CASE] Found product: ${product.name.value} in ${duration}ms")
            } else {
                logger.info("⚠️ [USE_CASE] Product not found: $productId in ${duration}ms")
            }

            product
        } catch (e: Exception) {
            logger.error("❌ [USE_CASE] Error querying product: $productId", e)
            throw e
        }
    }

    suspend fun getAllProducts(): List<Product> {
        logger.info("🔍 [USE_CASE] Querying all products")
        val startTime = System.currentTimeMillis()

        return try {
            val products = productDomainService.getAllProducts()
            val duration = System.currentTimeMillis() - startTime
            logger.info("✅ [USE_CASE] Retrieved ${products.size} products in ${duration}ms")
            products
        } catch (e: Exception) {
            logger.error("❌ [USE_CASE] Error querying all products", e)
            throw e
        }
    }

    suspend fun getProductCount(): Long {
        logger.info("🔍 [USE_CASE] Querying product count")
        val startTime = System.currentTimeMillis()

        return try {
            val count = productDomainService.getProductCount()
            val duration = System.currentTimeMillis() - startTime
            logger.info("✅ [USE_CASE] Retrieved product count: $count in ${duration}ms")
            count
        } catch (e: Exception) {
            logger.error("❌ [USE_CASE] Error querying product count", e)
            throw e
        }
    }
}
