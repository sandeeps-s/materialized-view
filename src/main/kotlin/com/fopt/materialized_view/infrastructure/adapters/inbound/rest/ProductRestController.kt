package com.fopt.materialized_view.infrastructure.adapters.inbound.rest

import com.fopt.materialized_view.application.usecases.ProductQueryUseCase
import com.fopt.materialized_view.infrastructure.adapters.inbound.rest.dto.ProductDto
import com.fopt.materialized_view.infrastructure.adapters.inbound.rest.mapper.ProductRestMapper
import kotlinx.coroutines.runBlocking
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.slf4j.LoggerFactory

/**
 * REST adapter for product operations.
 * This is an inbound adapter that handles HTTP requests.
 */
@RestController
@RequestMapping("/api/products")
class ProductRestController(
    private val productQueryUseCase: ProductQueryUseCase,
    private val productRestMapper: ProductRestMapper
) {

    private val logger = LoggerFactory.getLogger(ProductRestController::class.java)

    @GetMapping("/{productId}")
    fun getProductById(@PathVariable productId: String): ResponseEntity<ProductDto> = runBlocking {
        logger.info("🔍 [REST_ADAPTER] GET request for product: $productId")

        try {
            val product = productQueryUseCase.getProductById(productId)

            return@runBlocking if (product != null) {
                val productDto = productRestMapper.toDto(product)
                logger.info("✅ [REST_ADAPTER] Successfully retrieved product: $productId")
                ResponseEntity.ok(productDto)
            } else {
                logger.warn("⚠️ [REST_ADAPTER] Product not found: $productId")
                ResponseEntity.notFound().build()
            }
        } catch (e: Exception) {
            logger.error("❌ [REST_ADAPTER] Error retrieving product: $productId", e)
            throw e
        }
    }

    @GetMapping
    fun getAllProducts(): ResponseEntity<List<ProductDto>> = runBlocking {
        logger.info("🔍 [REST_ADAPTER] GET request for all products")

        try {
            val products = productQueryUseCase.getAllProducts()
            val productDtos = products.map { productRestMapper.toDto(it) }
            logger.info("✅ [REST_ADAPTER] Successfully retrieved ${productDtos.size} products")
            ResponseEntity.ok(productDtos)
        } catch (e: Exception) {
            logger.error("❌ [REST_ADAPTER] Error retrieving all products", e)
            throw e
        }
    }

    @GetMapping("/count")
    fun getProductCount(): ResponseEntity<Map<String, Long>> = runBlocking {
        logger.info("🔍 [REST_ADAPTER] GET request for product count")

        try {
            val count = productQueryUseCase.getProductCount()
            logger.info("✅ [REST_ADAPTER] Successfully retrieved product count: $count")
            ResponseEntity.ok(mapOf("count" to count))
        } catch (e: Exception) {
            logger.error("❌ [REST_ADAPTER] Error retrieving product count", e)
            throw e
        }
    }
}
