package com.fopt.materialized_view.infrastructure.adapters.inbound.graphql.dto

/**
 * GraphQL Data Transfer Object for Product responses.
 * This isolates the GraphQL layer from domain models.
 */
data class GraphQLProductDto(
    val productId: String,
    val name: String,
    val price: Double,
    val updatedAt: String
)
