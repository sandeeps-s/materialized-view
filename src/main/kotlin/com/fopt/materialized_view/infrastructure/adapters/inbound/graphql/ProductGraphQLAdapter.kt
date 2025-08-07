package com.fopt.materialized_view.infrastructure.adapters.inbound.graphql

import com.fopt.materialized_view.application.usecases.ProductQueryUseCase
import com.fopt.materialized_view.infrastructure.adapters.inbound.graphql.dto.GraphQLProductDto
import com.fopt.materialized_view.infrastructure.adapters.inbound.graphql.mapper.ProductGraphQLMapper
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery
import com.netflix.graphql.dgs.InputArgument
import kotlinx.coroutines.runBlocking
import org.slf4j.LoggerFactory

/**
 * GraphQL adapter for product queries.
 * This is an inbound adapter that handles GraphQL requests.
 */
@DgsComponent
class ProductGraphQLAdapter(
    private val productQueryUseCase: ProductQueryUseCase,
    private val productGraphQLMapper: ProductGraphQLMapper
) {

    private val logger = LoggerFactory.getLogger(ProductGraphQLAdapter::class.java)

    @DgsQuery
    fun productById(@InputArgument productId: String): GraphQLProductDto? = runBlocking {
        logger.info("🔍 [GRAPHQL_ADAPTER] GraphQL query for product: $productId")

        try {
            val product = productQueryUseCase.getProductById(productId)

            return@runBlocking if (product != null) {
                val productDto = productGraphQLMapper.toDto(product)
                logger.info("✅ [GRAPHQL_ADAPTER] Successfully retrieved product: $productId")
                productDto
            } else {
                logger.warn("⚠️ [GRAPHQL_ADAPTER] Product not found: $productId")
                null
            }
        } catch (e: Exception) {
            logger.error("❌ [GRAPHQL_ADAPTER] Error retrieving product: $productId", e)
            throw e
        }
    }

    @DgsQuery
    fun allProducts(): List<GraphQLProductDto> = runBlocking {
        logger.info("🔍 [GRAPHQL_ADAPTER] GraphQL query for all products")

        try {
            val products = productQueryUseCase.getAllProducts()
            val productDtos = products.map { productGraphQLMapper.toDto(it) }
            logger.info("✅ [GRAPHQL_ADAPTER] Successfully retrieved ${productDtos.size} products")
            productDtos
        } catch (e: Exception) {
            logger.error("❌ [GRAPHQL_ADAPTER] Error retrieving all products", e)
            throw e
        }
    }
}
