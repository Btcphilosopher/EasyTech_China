package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val name: String,
    val category: String,
    val price: Double,
    val image: String,
    val quantity: Int,
    val isSelected: Boolean = true
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val itemsJson: String, // JSON representation of list of CartItemEntity
    val totalAmount: Double,
    val status: String, // "PENDING", "SHIPPED", "DELIVERED", "REFUNDED"
    val deliveryType: String, // "EXPRESS", "STANDARD", "PICKUP"
    val address: String,
    val contactName: String,
    val contactPhone: String,
    val invoiceTitle: String,
    val trackingNumber: String = ""
)

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val province: String,
    val city: String,
    val district: String,
    val detail: String,
    val isDefault: Boolean = false
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "browse_history")
data class HistoryEntity(
    @PrimaryKey val productId: String,
    val timestamp: Long = System.currentTimeMillis()
)

// Domain Product definition
data class Product(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val originalPrice: Double,
    val brand: String,
    val model: String,
    val description: String,
    val specs: Map<String, String>,
    val stock: Int,
    val image: String,
    val rating: Float,
    val reviewCount: Int,
    val reviews: List<ProductReview> = emptyList()
) {
    val savings: Double get() = originalPrice - price
}

data class ProductReview(
    val username: String,
    val rating: Int,
    val content: String,
    val date: String,
    val images: List<String> = emptyList(),
    val likes: Int = 0
)

data class Coupon(
    val code: String,
    val name: String,
    val discount: Double,
    val minSpend: Double,
    val isUsed: Boolean = false
)
