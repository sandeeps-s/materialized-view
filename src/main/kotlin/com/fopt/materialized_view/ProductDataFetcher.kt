package com.fopt.materialized_view

import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery
import com.netflix.graphql.dgs.InputArgument

@DgsComponent
class ProductDataFetcher(
    private val productViewRepository: ProductViewRepository
) {

    @DgsQuery
    fun productById(@InputArgument productId: String): Product? {
        val productView = productViewRepository.findById(productId)
        return if (productView.isPresent) {
            val view = productView.get()
            Product(
                productId = view.productId,
                name = view.name,
                price = view.price,
                updatedAt = view.updatedAt.toString()
            )
        } else {
            null
        }
    }
}

data class Product(
    val productId: String,
    val name: String,
    val price: Double,
    val updatedAt: String
)
