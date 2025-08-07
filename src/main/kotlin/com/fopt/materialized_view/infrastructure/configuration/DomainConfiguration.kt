package com.fopt.materialized_view.infrastructure.configuration

import com.fopt.materialized_view.domain.ports.ProductRepository
import com.fopt.materialized_view.domain.services.ProductDomainService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Domain layer configuration for dependency injection.
 * This wires up domain services with their dependencies.
 */
@Configuration
class DomainConfiguration {

    @Bean
    fun productDomainService(productRepository: ProductRepository): ProductDomainService {
        return ProductDomainService(productRepository)
    }
}
