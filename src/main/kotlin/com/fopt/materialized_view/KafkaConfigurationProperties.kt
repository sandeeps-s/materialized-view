package com.fopt.materialized_view

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.bind.ConstructorBinding

@ConfigurationProperties(prefix = "app.kafka")
data class KafkaConfigurationProperties @ConstructorBinding constructor(
    val bootstrapServers: String = "localhost:9092",
    val schemaRegistryUrl: String = "http://localhost:8081",
    val topicName: String = "product-change-events"
)
