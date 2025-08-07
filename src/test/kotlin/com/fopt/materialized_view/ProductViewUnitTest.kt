package com.fopt.materialized_view

import com.fopt.materialized_view.domain.model.Product
import com.fopt.materialized_view.domain.model.ProductId
import com.fopt.materialized_view.domain.model.ProductName
import com.fopt.materialized_view.domain.model.Money
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.time.Instant

class ProductDomainModelTest {

    @Test
    fun `should create Product with all required fields`() {
        // Given
        val productId = "PROD-001"
        val name = "Laptop"
        val price = 999.99
        val updatedAt = Instant.now()

        // When
        val product = Product.create(
            productId = productId,
            name = name,
            price = price,
            updatedAt = updatedAt
        )

        // Then
        assertEquals(productId, product.productId.value)
        assertEquals(name, product.name.value)
        assertEquals(price, product.price.value, 0.01)
        assertEquals(updatedAt, product.updatedAt)
    }

    @Test
    fun `should handle domain model equality correctly`() {
        // Given
        val instant = Instant.now()
        val product1 = Product.create("PROD-001", "Laptop", 999.99, instant)
        val product2 = Product.create("PROD-001", "Laptop", 999.99, instant)

        // When & Then
        assertEquals(product1, product2)
        assertEquals(product1.hashCode(), product2.hashCode())
    }

    @Test
    fun `should handle domain model inequality correctly`() {
        // Given
        val instant = Instant.now()
        val product1 = Product.create("PROD-001", "Laptop", 999.99, instant)
        val product2 = Product.create("PROD-002", "Mouse", 29.99, instant)

        // When & Then
        assertNotEquals(product1, product2)
    }

    @Test
    fun `should identify expensive products correctly`() {
        // Given
        val expensiveProduct = Product.create("PROD-001", "MacBook Pro", 1299.99)
        val cheapProduct = Product.create("PROD-002", "Mouse", 29.99)

        // When & Then
        assertTrue(expensiveProduct.isExpensive())
        assertFalse(expensiveProduct.isCheap())
        assertFalse(cheapProduct.isExpensive())
        assertTrue(cheapProduct.isCheap())
    }

    @Test
    fun `should validate ProductId constraints`() {
        // When & Then
        assertThrows(IllegalArgumentException::class.java) {
            ProductId("")
        }

        assertThrows(IllegalArgumentException::class.java) {
            ProductId("invalid-lowercase")
        }

        assertThrows(IllegalArgumentException::class.java) {
            ProductId("A".repeat(51))
        }
    }

    @Test
    fun `should validate ProductName constraints`() {
        // When & Then
        assertThrows(IllegalArgumentException::class.java) {
            ProductName("")
        }

        assertThrows(IllegalArgumentException::class.java) {
            ProductName("A")
        }

        assertThrows(IllegalArgumentException::class.java) {
            ProductName("A".repeat(101))
        }
    }

    @Test
    fun `should validate Money constraints`() {
        // When & Then
        assertThrows(IllegalArgumentException::class.java) {
            Money(-1.0)
        }

        assertThrows(IllegalArgumentException::class.java) {
            Money(Double.NaN)
        }

        assertThrows(IllegalArgumentException::class.java) {
            Money(Double.POSITIVE_INFINITY)
        }
    }

    @Test
    fun `should perform Money operations correctly`() {
        // Given
        val price1 = Money(100.0)
        val price2 = Money(50.0)

        // When & Then
        assertEquals(Money(150.0), price1 + price2)
        assertEquals(Money(50.0), price1 - price2)
        assertEquals(Money(200.0), price1 * 2.0)
        assertEquals("$100.00", price1.formatted())
    }
}
