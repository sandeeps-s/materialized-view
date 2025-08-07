package com.fopt.materialized_view.infrastructure.adapters.inbound.rest.mapper

import com.fopt.materialized_view.domain.model.Product
import com.fopt.materialized_view.infrastructure.adapters.inbound.rest.dto.ProductDto
import org.springframework.stereotype.Component

/**
 * Mapper for converting between domain models and REST DTOs.
 * This isolates the REST layer from domain concerns.
 */
@Component
class ProductRestMapper {

    fun toDto(product: Product): ProductDto {
        return ProductDto(
            productId = product.productId.value,
            name = product.name.value,
            price = product.price.value,
            formattedPrice = product.price.formatted(),
            updatedAt = product.updatedAt,
            isExpensive = product.isExpensive(),
            isCheap = product.isCheap()
        )
    }
}
