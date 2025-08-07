package com.fopt.materialized_view

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.time.Instant

class ProductViewUnitTest {

    @Test
    fun `should create ProductView with all required fields`() {
        // Given
        val productId = "PROD-001"
        val name = "Laptop"
        val price = 999.99
        val updatedAt = Instant.now()

        // When
        val productView = ProductView(
            productId = productId,
            name = name,
            price = price,
            updatedAt = updatedAt
        )

        // Then
        assertEquals(productId, productView.productId)
        assertEquals(name, productView.name)
        assertEquals(price, productView.price, 0.01)
        assertEquals(updatedAt, productView.updatedAt)
    }

    @Test
    fun `should handle data class equality correctly`() {
        // Given
        val instant = Instant.now()
        val productView1 = ProductView("PROD-001", "Laptop", 999.99, instant)
        val productView2 = ProductView("PROD-001", "Laptop", 999.99, instant)

        // When & Then
        assertEquals(productView1, productView2)
        assertEquals(productView1.hashCode(), productView2.hashCode())
    }

    @Test
    fun `should handle data class inequality correctly`() {
        // Given
        val instant = Instant.now()
        val productView1 = ProductView("PROD-001", "Laptop", 999.99, instant)
        val productView2 = ProductView("PROD-002", "Mouse", 29.99, instant)

        // When & Then
        assertNotEquals(productView1, productView2)
        assertNotEquals(productView1.hashCode(), productView2.hashCode())
    }
} 