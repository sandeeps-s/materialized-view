package com.fopt.materialized_view.infrastructure.adapters.inbound.graphql.mapper

import com.fopt.materialized_view.domain.model.Product
import com.fopt.materialized_view.infrastructure.adapters.inbound.graphql.dto.GraphQLProductDto
import org.springframework.stereotype.Component

/**
 * Mapper for converting between domain models and GraphQL DTOs.
 * This isolates the GraphQL layer from domain concerns.
 */
@Component
class ProductGraphQLMapper {

    fun toDto(product: Product): GraphQLProductDto {
        return GraphQLProductDto(
            productId = product.productId.value,
            name = product.name.value,
            price = product.price.value,
            updatedAt = product.updatedAt.toString()
        )
    }
}
