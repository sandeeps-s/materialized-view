package com.fopt.materialized_view.infrastructure.adapters.inbound.messaging

import com.example.avro.ProductChangedEvent
import com.fopt.materialized_view.application.handlers.ProductEventApplicationHandler
import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Timer
import kotlinx.coroutines.runBlocking
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.stereotype.Component
import java.util.function.Consumer

/**
 * Kafka messaging adapter for consuming product change events.
 * This is an inbound adapter that handles Kafka messages.
 */
@Component
class ProductEventKafkaAdapter(
    private val productEventHandler: ProductEventApplicationHandler,
    private val meterRegistry: MeterRegistry
) {

    private val logger = LoggerFactory.getLogger(ProductEventKafkaAdapter::class.java)

    // Pre-create metrics to avoid memory leaks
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

        runBlocking {
            try {
                logger.info("🔄 [KAFKA_ADAPTER] Received ProductChangedEvent for productId: ${event.productId}")

                productEventHandler.handleProductChanged(
                    productId = event.productId,
                    name = event.name,
                    price = event.price,
                    updatedAtMillis = event.updatedAt
                )

                val processingTime = System.currentTimeMillis() - startTime
                processingTimer.record(java.time.Duration.ofMillis(processingTime))
                successCounter.increment()

                logger.info("✅ [KAFKA_ADAPTER] Successfully processed event for product: ${event.name} in ${processingTime}ms")

            } catch (e: Exception) {
                val processingTime = System.currentTimeMillis() - startTime
                errorCounter.increment()
                logger.error("❌ [KAFKA_ADAPTER] Failed to process event for productId: ${event.productId} in ${processingTime}ms", e)
                throw e
            }
        }
    }
}
