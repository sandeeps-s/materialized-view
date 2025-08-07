package com.fopt.materialized_view.domain.model

/**
 * Value objects for the Product domain model.
 * These enforce business rules and provide type safety.
 */

@JvmInline
value class ProductId(val value: String) {
    init {
        require(value.isNotBlank()) { "Product ID cannot be blank" }
        require(value.length <= 50) { "Product ID cannot exceed 50 characters" }
        require(value.matches(Regex("^[A-Z0-9-]+$"))) { "Product ID must contain only uppercase letters, numbers, and hyphens" }
    }
}

@JvmInline
value class ProductName(val value: String) {
    init {
        require(value.isNotBlank()) { "Product name cannot be blank" }
        require(value.length in 2..100) { "Product name must be between 2 and 100 characters" }
    }
}

@JvmInline
value class Money(val value: Double) {
    init {
        require(value >= 0) { "Price cannot be negative" }
        require(value.isFinite()) { "Price must be a finite number" }
    }

    fun formatted(): String = "$%.2f".format(value)

    operator fun plus(other: Money): Money = Money(value + other.value)
    operator fun minus(other: Money): Money = Money(value - other.value)
    operator fun times(multiplier: Double): Money = Money(value * multiplier)
}
