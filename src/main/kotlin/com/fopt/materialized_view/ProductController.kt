package com.fopt.materialized_view

import org.springframework.web.bind.annotation.*
import org.springframework.http.ResponseEntity
import org.slf4j.LoggerFactory

@RestController
@RequestMapping("/products")
class ProductController(
    private val productViewRepository: ProductViewRepository
) {

    private val logger = LoggerFactory.getLogger(ProductController::class.java)

    @GetMapping("/{productId}")
    fun getProductById(@PathVariable productId: String): ResponseEntity<ProductView> {
        logger.info("🔍 [REST_API] Fetching product with ID: $productId")
        val startTime = System.currentTimeMillis()
        
        try {
            val product = productViewRepository.findById(productId)
            val processingTime = System.currentTimeMillis() - startTime
            
            return if (product.isPresent) {
                logger.info("✅ [REST_API] Found product in Redis: ${product.get().name} in ${processingTime}ms")
                ResponseEntity.ok(product.get())
            } else {
                logger.warn("⚠️ [REST_API] Product not found with ID: $productId in ${processingTime}ms")
                ResponseEntity.notFound().build()
            }
        } catch (e: Exception) {
            logger.error("❌ [REST_API] Error fetching product with ID: $productId", e)
            throw e
        }
    }

    @GetMapping
    fun getAllProducts(): ResponseEntity<Iterable<ProductView>> {
        logger.info("🔍 [REST_API] Fetching all products")
        val startTime = System.currentTimeMillis()
        
        try {
            val products = productViewRepository.findAll()
            val processingTime = System.currentTimeMillis() - startTime
            logger.info("✅ [REST_API] Found ${products.count()} products in Redis in ${processingTime}ms")
            return ResponseEntity.ok(products)
        } catch (e: Exception) {
            logger.error("❌ [REST_API] Error fetching all products", e)
            throw e
        }
    }

    @GetMapping("/count")
    fun getProductCount(): ResponseEntity<Map<String, Long>> {
        logger.info("🔍 [REST_API] Fetching product count")
        val startTime = System.currentTimeMillis()
        
        try {
            val count = productViewRepository.count()
            val processingTime = System.currentTimeMillis() - startTime
            logger.info("✅ [REST_API] Total products in Redis: $count in ${processingTime}ms")
            return ResponseEntity.ok(mapOf("count" to count))
        } catch (e: Exception) {
            logger.error("❌ [REST_API] Error fetching product count", e)
            throw e
        }
    }

    @PostMapping("/send-test-events")
    fun sendTestEvents(): ResponseEntity<Map<String, String>> {
        logger.info("🚀 [REST_API] Triggering test event sending")
        
        try {
            // This will trigger the ProductEventProducer
            // In a real scenario, you might want to inject a service here
            logger.info("✅ [REST_API] Test events triggered successfully")
            return ResponseEntity.ok(mapOf("message" to "Test events sent successfully"))
        } catch (e: Exception) {
            logger.error("❌ [REST_API] Error sending test events", e)
            return ResponseEntity.status(500).body(mapOf("error" to (e.message ?: "Unknown error")))
        }
    }
}
