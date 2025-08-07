package com.fopt.materialized_view

import com.example.avro.ProductChangedEvent
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.function.Consumer
import java.time.Instant
import org.slf4j.LoggerFactory
import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.Timer
import org.springframework.stereotype.Component

@Configuration
class StreamConfiguration(
    private val productViewRepository: ProductViewRepository,
    private val meterRegistry: MeterRegistry
) {

    private val logger = LoggerFactory.getLogger(StreamConfiguration::class.java)

    // Pre-create metrics to avoid memory leaks and performance issues
    private val processingTimer by lazy {
        Timer.builder("kafka.event.processing.time")
            .tag("event.type", "ProductChangedEvent")
            .register(meterRegistry)
    }

    private val successCounter by lazy {
        Counter.builder("kafka.events.processed")
            .tag("event.type", "ProductChangedEvent")
            .tag("status", "success")
            .register(meterRegistry)
    }

    private val errorCounter by lazy {
        Counter.builder("kafka.events.processed")
            .tag("event.type", "ProductChangedEvent")
            .tag("status", "error")
            .register(meterRegistry)
    }

    @Bean
    fun productInput(): Consumer<ProductChangedEvent> = Consumer { event ->
        val startTime = System.currentTimeMillis()
        
        try {
            logger.info("🔄 [EVENT_INGESTION] Received ProductChangedEvent for productId: ${event.productId}")
            
            // Map ProductChangedEvent to ProductView
            logger.debug("📊 [MAPPING] Mapping event to ProductView: productId=${event.productId}, name=${event.name}, price=${event.price}")
            val productView = ProductView(
                productId = event.productId,
                name = event.name,
                price = event.price,
                updatedAt = Instant.ofEpochMilli(event.updatedAt)
            )
            logger.debug("✅ [MAPPING] Successfully mapped event to ProductView")
            
            // Save to Redis
            logger.debug("💾 [PERSISTENCE] Saving ProductView to Redis: productId=${productView.productId}")
            productViewRepository.save(productView)
            logger.info("✅ [PERSISTENCE] Successfully saved ProductView to Redis: productId=${productView.productId}")
            
            // Record metrics using pre-created instances
            val processingTime = System.currentTimeMillis() - startTime
            processingTimer.record(java.time.Duration.ofMillis(processingTime))
            successCounter.increment()

            logger.info("🎉 [SUCCESS] Processed and saved event for product: ${event.name} with price: ${event.price} in ${processingTime}ms")
            
        } catch (e: Exception) {
            logger.error("❌ [ERROR] Failed to process event for productId: ${event.productId}", e)
            errorCounter.increment()
            throw e
        }
    }
}
