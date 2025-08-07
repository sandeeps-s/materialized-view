package com.fopt.materialized_view.domain.services

import com.fopt.materialized_view.domain.model.Product
import com.fopt.materialized_view.domain.model.ProductId
import com.fopt.materialized_view.domain.ports.ProductRepository
import org.slf4j.LoggerFactory

/**
 * Domain service containing business logic for product operations.
 * This orchestrates domain entities and enforces business rules.
 */
class ProductDomainService(
    private val productRepository: ProductRepository
) {
    private val logger = LoggerFactory.getLogger(ProductDomainService::class.java)

    suspend fun createOrUpdateProduct(product: Product): Product {
        logger.debug("Processing product: ${product.productId.value}")

        val existingProduct = productRepository.findById(product.productId)

        return if (existingProduct != null) {
            logger.info("Updating existing product: ${product.productId.value}")
            validateBusinessRulesForUpdate(existingProduct, product)
            productRepository.save(product)
        } else {
            logger.info("Creating new product: ${product.productId.value}")
            validateBusinessRulesForCreation(product)
            productRepository.save(product)
        }
    }

    suspend fun findProduct(productId: ProductId): Product? {
        logger.debug("Finding product: ${productId.value}")
        return productRepository.findById(productId)
    }

    suspend fun getAllProducts(): List<Product> {
        logger.debug("Retrieving all products")
        return productRepository.findAll()
    }

    suspend fun getProductCount(): Long {
        return productRepository.count()
    }

    private fun validateBusinessRulesForCreation(product: Product) {
        // Business rule: New products cannot be free
        if (product.price.value == 0.0) {
            logger.warn("Attempting to create free product: ${product.productId.value}")
            throw IllegalArgumentException("New products cannot have zero price")
        }
    }

    private fun validateBusinessRulesForUpdate(existing: Product, updated: Product) {
        // Business rule: Price cannot decrease by more than 50%
        val priceReduction = (existing.price.value - updated.price.value) / existing.price.value
        if (priceReduction > 0.5) {
            logger.warn("Large price reduction detected for product: ${updated.productId.value}")
            throw IllegalArgumentException("Price reduction cannot exceed 50%")
        }
    }
}
