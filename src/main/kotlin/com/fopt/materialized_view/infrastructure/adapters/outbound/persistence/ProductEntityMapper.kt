package com.fopt.materialized_view.infrastructure.adapters.outbound.persistence

import com.fopt.materialized_view.domain.model.Product
import com.fopt.materialized_view.domain.model.ProductId
import com.fopt.materialized_view.domain.model.ProductName
import com.fopt.materialized_view.domain.model.Money
import org.springframework.stereotype.Component

/**
 * Mapper that converts between domain models and persistence entities.
 * This isolates the domain from infrastructure concerns.
 */
@Component
class ProductEntityMapper {

    fun toDomain(entity: ProductViewEntity): Product {
        return Product(
            productId = ProductId(entity.productId),
            name = ProductName(entity.name),
            price = Money(entity.price),
            updatedAt = entity.updatedAt
        )
    }

    fun toEntity(domain: Product): ProductViewEntity {
        return ProductViewEntity(
            productId = domain.productId.value,
            name = domain.name.value,
            price = domain.price.value,
            updatedAt = domain.updatedAt
        )
    }
}
