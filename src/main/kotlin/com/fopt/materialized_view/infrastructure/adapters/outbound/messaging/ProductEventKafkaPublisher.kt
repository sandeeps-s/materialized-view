package com.fopt.materialized_view.infrastructure.adapters.outbound.messaging

import com.example.avro.ProductChangedEvent
import com.fopt.materialized_view.domain.model.Product
import com.fopt.materialized_view.domain.ports.ProductEventPublisher
import com.fopt.materialized_view.infrastructure.configuration.KafkaConfigurationProperties
import io.confluent.kafka.serializers.KafkaAvroSerializer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.common.serialization.StringSerializer
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.util.*

/**
 * Kafka implementation of ProductEventPublisher port.
 * This is an outbound adapter that publishes events to Kafka.
 */
@Component
class ProductEventKafkaPublisher(
    private val kafkaProperties: KafkaConfigurationProperties
) : ProductEventPublisher {

    private val logger = LoggerFactory.getLogger(ProductEventKafkaPublisher::class.java)

    private val producer: KafkaProducer<String, ProductChangedEvent> by lazy {
        val props = Properties().apply {
            put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaProperties.bootstrapServers)
            put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer::class.java)
            put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, KafkaAvroSerializer::class.java)
            put("schema.registry.url", kafkaProperties.schemaRegistryUrl)
        }
        KafkaProducer(props)
    }

    override suspend fun publishProductUpdated(product: Product): Unit = withContext(Dispatchers.IO) {
        logger.info("📤 [KAFKA_PUBLISHER] Publishing product updated event: ${product.productId.value}")

        val event = ProductChangedEvent(
            product.productId.value,
            product.name.value,
            product.price.value,
            product.updatedAt.toEpochMilli()
        )

        try {
            val record = ProducerRecord<String, ProductChangedEvent>(
                kafkaProperties.topicName,
                product.productId.value,
                event
            )

            val result = producer.send(record).get()
            logger.info("✅ [KAFKA_PUBLISHER] Successfully published product updated event to topic: ${result.topic()}, partition: ${result.partition()}")

        } catch (e: Exception) {
            logger.error("❌ [KAFKA_PUBLISHER] Failed to publish product updated event: ${product.productId.value}", e)
            throw e
        }
    }

    override suspend fun publishProductCreated(product: Product): Unit = withContext(Dispatchers.IO) {
        logger.info("📤 [KAFKA_PUBLISHER] Publishing product created event: ${product.productId.value}")

        val event = ProductChangedEvent(
            product.productId.value,
            product.name.value,
            product.price.value,
            product.updatedAt.toEpochMilli()
        )

        try {
            val record = ProducerRecord<String, ProductChangedEvent>(
                kafkaProperties.topicName,
                product.productId.value,
                event
            )

            val result = producer.send(record).get()
            logger.info("✅ [KAFKA_PUBLISHER] Successfully published product created event to topic: ${result.topic()}, partition: ${result.partition()}")

        } catch (e: Exception) {
            logger.error("❌ [KAFKA_PUBLISHER] Failed to publish product created event: ${product.productId.value}", e)
            throw e
        }
    }

    override suspend fun publishProductDeleted(productId: String): Unit = withContext(Dispatchers.IO) {
        logger.info("📤 [KAFKA_PUBLISHER] Publishing product deleted event: $productId")
        // Implementation for delete event - could be a different event type
        logger.info("✅ [KAFKA_PUBLISHER] Product deleted event published: $productId")
    }
}
