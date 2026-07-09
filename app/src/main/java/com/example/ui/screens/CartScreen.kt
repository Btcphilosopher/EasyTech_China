package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CartItemEntity
import com.example.data.Coupon
import com.example.data.ProductCatalog
import com.example.viewmodel.ShopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: ShopViewModel,
    onNavigateToProduct: (String) -> Unit,
    onGoToCheckout: () -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val subtotal by viewModel.cartSubtotal.collectAsState()
    val savings by viewModel.cartSavings.collectAsState()
    val shipping by viewModel.shippingFee.collectAsState()
    val total by viewModel.finalTotal.collectAsState()
    val selectedCoupon by viewModel.selectedCoupon.collectAsState()

    var showCouponDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("我的购物车", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    if (cartItems.isNotEmpty()) {
                        IconButton(onClick = { viewModel.toggleSelectAllCartItems() }) {
                            Icon(
                                imageVector = Icons.Default.SelectAll,
                                contentDescription = "Toggle All",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Surface(
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(16.dp)
                    ) {
                        // Discount Coupon Selector row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showCouponDialog = true }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("平台优惠券", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = selectedCoupon?.name ?: "选择可用的优惠券",
                                    fontSize = 12.sp,
                                    color = if (selectedCoupon != null) Color(0xFFEF4444) else Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                        Spacer(modifier = Modifier.height(10.dp))

                        // Dynamic summaries
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("商品总金额:", fontSize = 12.sp, color = Color.Gray)
                            Text("￥${subtotal.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        if (selectedCoupon != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("优惠券折扣:", fontSize = 12.sp, color = Color(0xFFEF4444))
                                Text("-￥${selectedCoupon!!.discount.toInt()}", fontSize = 12.sp, color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                            }
                        }
                        if (savings > 0.0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("限时直降节省:", fontSize = 12.sp, color = Color(0xFFFF6F00))
                                Text("-￥${savings.toInt()}", fontSize = 12.sp, color = Color(0xFFFF6F00), fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("运费 (满￥299包邮):", fontSize = 12.sp, color = Color.Gray)
                            Text(if (shipping == 0.0) "包邮" else "￥${shipping.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Grand total checkout block
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("合计应付:", fontSize = 11.sp, color = Color.Gray)
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text("￥", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                                    Text(
                                        text = total.toInt().toString(),
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFEF4444)
                                    )
                                }
                            }

                            Button(
                                onClick = onGoToCheckout,
                                enabled = cartItems.any { it.isSelected },
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                modifier = Modifier
                                    .width(160.dp)
                                    .height(46.dp)
                                    .testTag("go_checkout_btn")
                            ) {
                                Text("去结算 (${cartItems.filter { it.isSelected }.sumOf { it.quantity }})", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Empty Cart",
                        tint = Color.LightGray,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "您的购物车还是空的哦",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "立享天天低价，挑选心仪的电子产品去吧！",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    // Header with selection status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = cartItems.all { it.isSelected },
                                onCheckedChange = { viewModel.toggleSelectAllCartItems() }
                            )
                            Text("全选 (${cartItems.size} 件商品)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                items(cartItems, key = { it.productId }) { item ->
                    CartItemCard(
                        item = item,
                        onToggleSelect = { viewModel.toggleCartItemSelection(item.productId) },
                        onIncrease = { viewModel.updateCartItemQuantity(item.productId, item.quantity + 1) },
                        onDecrease = { viewModel.updateCartItemQuantity(item.productId, item.quantity - 1) },
                        onDelete = { viewModel.deleteCartItem(item.productId) },
                        onNavigate = { onNavigateToProduct(item.productId) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    // Coupons Dialog Selection
    if (showCouponDialog) {
        AlertDialog(
            onDismissRequest = { showCouponDialog = false },
            title = { Text("平台优惠券中心", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("选择一张优惠券（不可叠加）：", fontSize = 12.sp, color = Color.Gray)
                    
                    // Option to clear selected coupon
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.selectedCoupon.value = null
                                showCouponDialog = false
                            }
                            .border(1.dp, if (selectedCoupon == null) MaterialTheme.colorScheme.secondary else Color.LightGray, RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("不使用任何优惠券", fontSize = 12.sp)
                        if (selectedCoupon == null) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        }
                    }

                    ProductCatalog.coupons.forEach { coupon ->
                        val isEligible = subtotal >= coupon.minSpend
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = isEligible) {
                                    viewModel.selectedCoupon.value = coupon
                                    showCouponDialog = false
                                }
                                .background(if (!isEligible) Color.LightGray.copy(alpha = 0.2f) else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (selectedCoupon?.code == coupon.code) MaterialTheme.colorScheme.secondary else Color.LightGray,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(coupon.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isEligible) Color.Unspecified else Color.Gray)
                                Text("满 ￥${coupon.minSpend.toInt()} 减 ￥${coupon.discount.toInt()}", fontSize = 10.sp, color = Color.Gray)
                            }
                            if (selectedCoupon?.code == coupon.code) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            } else if (!isEligible) {
                                Text("未满金额", fontSize = 9.sp, color = Color.Red)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCouponDialog = false }) {
                    Text("确定")
                }
            }
        )
    }
}

@Composable
fun CartItemCard(
    item: CartItemEntity,
    onToggleSelect: () -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onDelete: () -> Unit,
    onNavigate: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isSelected,
                onCheckedChange = { onToggleSelect() }
            )

            // Image Thumbnail
            Box(
                modifier = Modifier
                    .size(75.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White)
                    .clickable(onClick = onNavigate)
            ) {
                AsyncImage(
                    model = item.image,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Details Column
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable(onClick = onNavigate),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "￥${item.price.toInt()}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFEF4444)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Stepper controls
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        IconButton(onClick = onDecrease, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(12.dp))
                        }
                        Text(
                            text = item.quantity.toString(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        IconButton(onClick = onIncrease, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(12.dp))
                        }
                    }

                    // Delete bin
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
