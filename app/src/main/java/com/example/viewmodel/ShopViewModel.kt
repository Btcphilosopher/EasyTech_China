package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.network.Content
import com.example.network.GeminiRepository
import com.example.network.Part
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

// Presentation structure for chat messages
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class ShopViewModel(application: Application) : AndroidViewModel(application) {
    private val itemDao = DatabaseProvider.getDatabase(application).itemDao()
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val cartListType = Types.newParameterizedType(List::class.java, CartItemEntity::class.java)
    private val cartAdapter = moshi.adapter<List<CartItemEntity>>(cartListType)

    // --- Product Catalog State ---
    private val _products = MutableStateFlow(ProductCatalog.products)
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    // --- Search, Filtering & Sorting State ---
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow<String?>(null)
    val selectedBrand = MutableStateFlow<String?>(null)
    val sortOrder = MutableStateFlow("默认") // "默认", "价格升序", "价格降序", "评分", "销量"

    val filteredProducts: StateFlow<List<Product>> = combine(
        _products,
        searchQuery,
        selectedCategory,
        selectedBrand,
        sortOrder
    ) { products, query, category, brand, sort ->
        var list = products

        // Filter by category
        if (category != null) {
            list = list.filter { it.category == category }
        }

        // Filter by brand
        if (brand != null) {
            list = list.filter { it.brand.contains(brand, ignoreCase = true) }
        }

        // Filter by search query
        if (query.isNotBlank()) {
            list = list.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true) ||
                it.brand.contains(query, ignoreCase = true) ||
                it.model.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true)
            }
        }

        // Apply Sorting
        when (sort) {
            "价格升序" -> list.sortedBy { it.price }
            "价格降序" -> list.sortedByDescending { it.price }
            "评分" -> list.sortedByDescending { it.rating }
            "销量" -> list.sortedByDescending { it.reviewCount } // using review count as proxy for sales volume
            else -> list
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Room Database Flows ---
    val cartItems: StateFlow<List<CartItemEntity>> = itemDao.getAllCartItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = itemDao.getAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val addresses: StateFlow<List<AddressEntity>> = itemDao.getAllAddresses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<FavoriteEntity>> = itemDao.getAllFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val browseHistory: StateFlow<List<HistoryEntity>> = itemDao.getAllHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Checkout state ---
    val activeAddress = MutableStateFlow<AddressEntity?>(null)
    val selectedCoupon = MutableStateFlow<Coupon?>(null)
    val deliveryMethod = MutableStateFlow("STANDARD") // "STANDARD" (普通), "EXPRESS" (极速), "PICKUP" (自提)
    val invoiceTitle = MutableStateFlow("个人") // Invoice

    // --- Cart Calculations ---
    val cartSubtotal: StateFlow<Double> = cartItems.map { items ->
        items.filter { it.isSelected }.sumOf { it.price * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartSavings: StateFlow<Double> = cartItems.map { items ->
        val selected = items.filter { it.isSelected }
        selected.sumOf { item ->
            val product = ProductCatalog.products.firstOrNull { it.id == item.productId }
            val origPrice = product?.originalPrice ?: item.price
            (origPrice - item.price) * item.quantity
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val shippingFee: StateFlow<Double> = combine(cartSubtotal, deliveryMethod) { subtotal, method ->
        if (subtotal == 0.0 || subtotal >= 299.0 || method == "PICKUP") {
            0.0
        } else {
            if (method == "EXPRESS") 25.0 else 15.0
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val finalTotal: StateFlow<Double> = combine(cartSubtotal, selectedCoupon, shippingFee) { subtotal, coupon, ship ->
        var total = subtotal
        coupon?.let {
            if (subtotal >= it.minSpend) {
                total -= it.discount
            }
        }
        (total + ship).coerceAtLeast(0.0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Automatically set default address when address list changes and activeAddress is null
    init {
        viewModelScope.launch {
            addresses.collect { list ->
                if (activeAddress.value == null && list.isNotEmpty()) {
                    activeAddress.value = list.firstOrNull { it.isDefault } ?: list.first()
                }
            }
        }
        // Insert sample addresses if none exist
        viewModelScope.launch {
            itemDao.getAllAddresses().first().let { list ->
                if (list.isEmpty()) {
                    itemDao.insertAddress(AddressEntity(name = "张三", phone = "13800138000", province = "北京市", city = "北京市", district = "朝阳区", detail = "科技大厦10F", isDefault = true))
                    itemDao.insertAddress(AddressEntity(name = "李四", phone = "13911112222", province = "广东省", city = "深圳市", district = "南山区", detail = "高新科技园T2栋5A", isDefault = false))
                }
            }
        }
    }

    // --- Cart Actions ---
    fun addToCart(product: Product, quantity: Int = 1) {
        viewModelScope.launch {
            val existing = cartItems.value.firstOrNull { it.productId == product.id }
            if (existing != null) {
                itemDao.updateCartItem(existing.copy(quantity = existing.quantity + quantity))
            } else {
                itemDao.insertCartItem(
                    CartItemEntity(
                        productId = product.id,
                        name = product.name,
                        category = product.category,
                        price = product.price,
                        image = product.image,
                        quantity = quantity,
                        isSelected = true
                    )
                )
            }
        }
    }

    fun updateCartItemQuantity(productId: String, quantity: Int) {
        viewModelScope.launch {
            if (quantity <= 0) {
                itemDao.deleteCartItem(productId)
            } else {
                cartItems.value.firstOrNull { it.productId == productId }?.let {
                    itemDao.updateCartItem(it.copy(quantity = quantity))
                }
            }
        }
    }

    fun toggleCartItemSelection(productId: String) {
        viewModelScope.launch {
            cartItems.value.firstOrNull { it.productId == productId }?.let {
                itemDao.updateCartItem(it.copy(isSelected = !it.isSelected))
            }
        }
    }

    fun toggleSelectAllCartItems() {
        viewModelScope.launch {
            val items = cartItems.value
            val allSelected = items.all { it.isSelected }
            items.forEach {
                itemDao.updateCartItem(it.copy(isSelected = !allSelected))
            }
        }
    }

    fun deleteCartItem(productId: String) {
        viewModelScope.launch {
            itemDao.deleteCartItem(productId)
        }
    }

    // --- Address Actions ---
    fun saveAddress(address: AddressEntity) {
        viewModelScope.launch {
            if (address.isDefault) {
                itemDao.clearDefaultAddresses()
            }
            itemDao.insertAddress(address)
        }
    }

    fun deleteAddress(id: Int) {
        viewModelScope.launch {
            itemDao.deleteAddress(id)
            if (activeAddress.value?.id == id) {
                activeAddress.value = null
            }
        }
    }

    fun setAsDefaultAddress(id: Int) {
        viewModelScope.launch {
            itemDao.setDefaultAddress(id)
        }
    }

    // --- Favorites Actions ---
    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            val isFav = favorites.value.any { it.productId == productId }
            if (isFav) {
                itemDao.deleteFavorite(productId)
            } else {
                itemDao.insertFavorite(FavoriteEntity(productId))
            }
        }
    }

    fun isProductFavorite(productId: String): Flow<Boolean> = itemDao.isFavorite(productId)

    // --- History Actions ---
    fun addToHistory(productId: String) {
        viewModelScope.launch {
            itemDao.insertHistory(HistoryEntity(productId = productId))
        }
    }

    fun clearBrowseHistory() {
        viewModelScope.launch {
            itemDao.clearHistory()
        }
    }

    // --- Order Checkout ---
    fun placeOrder(onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            val selectedItems = cartItems.value.filter { it.isSelected }
            if (selectedItems.isEmpty()) return@launch

            val itemsJson = cartAdapter.toJson(selectedItems) ?: "[]"
            val addressString = activeAddress.value?.let {
                "${it.province}${it.city}${it.district}${it.detail}"
            } ?: "自提门店 / 未设置"

            val orderId = "ET" + System.currentTimeMillis().toString().takeLast(8) + (1000..9999).random()

            val order = OrderEntity(
                orderId = orderId,
                itemsJson = itemsJson,
                totalAmount = finalTotal.value,
                status = "PENDING",
                deliveryType = deliveryMethod.value,
                address = addressString,
                contactName = activeAddress.value?.name ?: "张三",
                contactPhone = activeAddress.value?.phone ?: "13800000000",
                invoiceTitle = invoiceTitle.value,
                trackingNumber = "SF" + (1000000000..9999999999).random().toString()
            )

            // Save order
            itemDao.insertOrder(order)

            // Reduce local stocks mockly for products in order
            val updatedProducts = _products.value.map { p ->
                val ordered = selectedItems.firstOrNull { it.productId == p.id }
                if (ordered != null) {
                    p.copy(stock = (p.stock - ordered.quantity).coerceAtLeast(0))
                } else {
                    p
                }
            }
            _products.value = updatedProducts

            // Clear purchased items from cart
            selectedItems.forEach {
                itemDao.deleteCartItem(it.productId)
            }

            onSuccess(orderId)
        }
    }

    // --- Administrative / OMS Actions ---
    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            itemDao.updateOrderStatus(orderId, newStatus)
        }
    }

    fun replenishStock(productId: String, amount: Int) {
        val updated = _products.value.map {
            if (it.id == productId) {
                it.copy(stock = it.stock + amount)
            } else {
                it
            }
        }
        _products.value = updated
    }

    // --- AI Chat Customer Service State ---
    private val _aiChatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                text = "您好！我是易购电子 (EasyTech) 智能AI客服，天天低价、正品保障、极速配送！我可以为您解答任何关于智能手机、装机DIY硬件、电脑周边外设的疑问，并为您智能推荐最适合您的配置。请问有什么我可以帮您的？",
                isUser = false
            )
        )
    )
    val aiChatMessages: StateFlow<List<ChatMessage>> = _aiChatMessages.asStateFlow()

    private val _isAiTyping = MutableStateFlow(false)
    val isAiTyping: StateFlow<Boolean> = _isAiTyping.asStateFlow()

    // Full context of the Gemini API conversation
    private val geminiHistory = mutableListOf<Content>()

    fun sendChatMessage(text: String) {
        if (text.isBlank()) return

        // Add user message to UI state
        val userMsg = ChatMessage(text = text, isUser = true)
        _aiChatMessages.value = _aiChatMessages.value + userMsg

        // Add to Gemini raw history list
        geminiHistory.add(Content(parts = listOf(Part(text = text)), role = "user"))

        _isAiTyping.value = true

        viewModelScope.launch {
            val responseText = GeminiRepository.getChatResponse(geminiHistory)

            // Add bot message to UI state
            val botMsg = ChatMessage(text = responseText, isUser = false)
            _aiChatMessages.value = _aiChatMessages.value + botMsg

            // Add bot message to Gemini raw history list
            geminiHistory.add(Content(parts = listOf(Part(text = responseText)), role = "model"))

            _isAiTyping.value = false
        }
    }

    fun clearChat() {
        geminiHistory.clear()
        _aiChatMessages.value = listOf(
            ChatMessage(
                text = "您好！我已经重置了对话。我是易购电子 (EasyTech) 智能AI客服，随时竭诚为您解答各种电子产品咨询！",
                isUser = false
            )
        )
    }
}
