package com.fopt.materialized_view.infrastructure.configuration

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.bind.ConstructorBinding

/**
 * Configuration properties for Kafka settings.
 * Moved to infrastructure.configuration package for better organization.
 */
@ConfigurationProperties(prefix = "app.kafka")
data class KafkaConfigurationProperties @ConstructorBinding constructor(
    val bootstrapServers: String = "localhost:9092",
    val schemaRegistryUrl: String = "http://localhost:8081",
    val topicName: String = "product-change-events"
)
