package com.fopt.materialized_view

import com.example.avro.ProductChangedEvent
import io.confluent.kafka.serializers.KafkaAvroSerializer
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.common.serialization.StringSerializer
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import org.slf4j.LoggerFactory
import java.time.Instant
import java.util.Properties

@Component
class ProductEventProducer(
    private val kafkaProperties: KafkaConfigurationProperties
) : CommandLineRunner {

    private val logger = LoggerFactory.getLogger(ProductEventProducer::class.java)

    override fun run(vararg args: String?) {
        if (args.isNotEmpty() && args[0] == "send-events") {
            sendTestEvents()
        }
    }

    private fun sendTestEvents() {
        val kafkaProps = Properties()
        kafkaProps[ProducerConfig.BOOTSTRAP_SERVERS_CONFIG] = kafkaProperties.bootstrapServers
        kafkaProps[ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG] = StringSerializer::class.java
        kafkaProps[ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG] = KafkaAvroSerializer::class.java
        kafkaProps["schema.registry.url"] = kafkaProperties.schemaRegistryUrl

        val producer = KafkaProducer<String, ProductChangedEvent>(kafkaProps)

        try {
            logger.info("🚀 [CLI] Starting to send test events to Kafka...")

            // Create test product events
            val events = listOf(
                ProductChangedEvent("PROD-001", "MacBook Pro", 1299.99, Instant.now().toEpochMilli()),
                ProductChangedEvent("PROD-002", "Magic Mouse", 79.99, Instant.now().toEpochMilli()),
                ProductChangedEvent("PROD-003", "Magic Keyboard", 99.99, Instant.now().toEpochMilli()),
                ProductChangedEvent("PROD-004", "AirPods Pro", 249.99, Instant.now().toEpochMilli()),
                ProductChangedEvent("PROD-005", "iPad Pro", 799.99, Instant.now().toEpochMilli())
            )

            events.forEachIndexed { index, event ->
                val record = ProducerRecord<String, ProductChangedEvent>(
                    kafkaProperties.topicName,
                    event.productId,
                    event
                )

                logger.info("📤 [CLI] Sending event ${index + 1}/${events.size}: productId=${event.productId}, name=${event.name}, price=${event.price}")
                
                val result = producer.send(record).get()
                logger.info("✅ [CLI] Event sent successfully to topic: ${result.topic()}, partition: ${result.partition()}, offset: ${result.offset()}")
                
                // Small delay between events
                Thread.sleep(500)
            }

            logger.info("🎉 [CLI] All ${events.size} events sent successfully!")

        } catch (e: Exception) {
            logger.error("❌ [CLI] Error sending events", e)
        } finally {
            producer.close()
        }
    }
}
