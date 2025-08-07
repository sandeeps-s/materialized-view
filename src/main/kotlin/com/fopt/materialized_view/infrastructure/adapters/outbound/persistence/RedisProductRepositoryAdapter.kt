package com.fopt.materialized_view.infrastructure.adapters.outbound.persistence

import com.fopt.materialized_view.domain.model.Product
import com.fopt.materialized_view.domain.model.ProductId
import com.fopt.materialized_view.domain.ports.ProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository

/**
 * Redis implementation of ProductRepository port.
 * This is an outbound adapter that implements the domain port interface.
 */
@Repository
class RedisProductRepositoryAdapter(
    private val redisProductViewRepository: RedisProductViewRepository,
    private val productMapper: ProductEntityMapper
) : ProductRepository {

    private val logger = LoggerFactory.getLogger(RedisProductRepositoryAdapter::class.java)

    override suspend fun save(product: Product): Product = withContext(Dispatchers.IO) {
        logger.debug("💾 [PERSISTENCE] Saving product to Redis: ${product.productId.value}")
        try {
            val productView = productMapper.toEntity(product)
            val savedEntity = redisProductViewRepository.save(productView)
            val savedProduct = productMapper.toDomain(savedEntity)
            logger.debug("✅ [PERSISTENCE] Successfully saved product: ${product.productId.value}")
            savedProduct
        } catch (e: Exception) {
            logger.error("❌ [PERSISTENCE] Failed to save product: ${product.productId.value}", e)
            throw e
        }
    }

    override suspend fun findById(productId: ProductId): Product? = withContext(Dispatchers.IO) {
        logger.debug("🔍 [PERSISTENCE] Finding product in Redis: ${productId.value}")
        try {
            val productView = redisProductViewRepository.findById(productId.value)
            val product = productView.orElse(null)?.let { productMapper.toDomain(it) }

            if (product != null) {
                logger.debug("✅ [PERSISTENCE] Found product: ${productId.value}")
            } else {
                logger.debug("⚠️ [PERSISTENCE] Product not found: ${productId.value}")
            }

            product
        } catch (e: Exception) {
            logger.error("❌ [PERSISTENCE] Error finding product: ${productId.value}", e)
            throw e
        }
    }

    override suspend fun findAll(): List<Product> = withContext(Dispatchers.IO) {
        logger.debug("🔍 [PERSISTENCE] Finding all products in Redis")
        try {
            val productViews = redisProductViewRepository.findAll()
            val products = productViews.map { productMapper.toDomain(it) }
            logger.debug("✅ [PERSISTENCE] Found ${products.size} products")
            products
        } catch (e: Exception) {
            logger.error("❌ [PERSISTENCE] Error finding all products", e)
            throw e
        }
    }

    override suspend fun count(): Long = withContext(Dispatchers.IO) {
        logger.debug("📊 [PERSISTENCE] Counting products in Redis")
        try {
            val count = redisProductViewRepository.count()
            logger.debug("✅ [PERSISTENCE] Product count: $count")
            count
        } catch (e: Exception) {
            logger.error("❌ [PERSISTENCE] Error counting products", e)
            throw e
        }
    }

    override suspend fun deleteById(productId: ProductId): Boolean = withContext(Dispatchers.IO) {
        logger.debug("🗑️ [PERSISTENCE] Deleting product from Redis: ${productId.value}")
        try {
            val exists = redisProductViewRepository.existsById(productId.value)
            if (exists) {
                redisProductViewRepository.deleteById(productId.value)
                logger.debug("✅ [PERSISTENCE] Successfully deleted product: ${productId.value}")
                true
            } else {
                logger.debug("⚠️ [PERSISTENCE] Product not found for deletion: ${productId.value}")
                false
            }
        } catch (e: Exception) {
            logger.error("❌ [PERSISTENCE] Error deleting product: ${productId.value}", e)
            throw e
        }
    }

    override suspend fun existsById(productId: ProductId): Boolean = withContext(Dispatchers.IO) {
        logger.debug("🔍 [PERSISTENCE] Checking if product exists: ${productId.value}")
        try {
            val exists = redisProductViewRepository.existsById(productId.value)
            logger.debug("✅ [PERSISTENCE] Product exists: ${productId.value} = $exists")
            exists
        } catch (e: Exception) {
            logger.error("❌ [PERSISTENCE] Error checking product existence: ${productId.value}", e)
            throw e
        }
    }
}
