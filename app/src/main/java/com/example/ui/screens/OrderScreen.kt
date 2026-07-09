package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CartItemEntity
import com.example.data.OrderEntity
import com.example.viewmodel.ShopViewModel
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
    viewModel: ShopViewModel,
    onNavigateToProduct: (String) -> Unit
) {
    val orders by viewModel.orders.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("全部", "待发货", "待收货", "已完成")

    val moshi = remember { Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build() }
    val cartListType = remember { Types.newParameterizedType(List::class.java, CartItemEntity::class.java) }
    val cartAdapter = remember { moshi.adapter<List<CartItemEntity>>(cartListType) }

    val filteredOrders = remember(orders, selectedTab) {
        when (selectedTab) {
            1 -> orders.filter { it.status == "PENDING" }
            2 -> orders.filter { it.status == "SHIPPED" }
            3 -> orders.filter { it.status == "DELIVERED" }
            else -> orders
        }
    }

    var viewingTrackingOrder by remember { mutableStateOf<OrderEntity?>(null) }
    var viewingInvoiceOrder by remember { mutableStateOf<OrderEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("我的订单中心", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Material 3 Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("order_tab_$index")
                    )
                }
            }

            if (filteredOrders.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = "No Orders", tint = Color.LightGray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("您还没有相关的订单记录", fontSize = 14.sp, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredOrders, key = { it.orderId }) { order ->
                        val items = remember(order.itemsJson) {
                            try {
                                cartAdapter.fromJson(order.itemsJson) ?: emptyList()
                            } catch (e: Exception) {
                                emptyList()
                            }
                        }

                        OrderCard(
                            order = order,
                            items = items,
                            onProductClick = onNavigateToProduct,
                            onTrackLogistics = { viewingTrackingOrder = order },
                            onDownloadInvoice = { viewingInvoiceOrder = order },
                            onApplyAftersales = {
                                // Request refund logic (updates status locally in DB for complete fidelity)
                                viewModel.updateOrderStatus(order.orderId, "REFUNDED")
                            }
                        )
                    }
                }
            }
        }
    }

    // Timeline Logistics Tracking Dialog
    if (viewingTrackingOrder != null) {
        val o = viewingTrackingOrder!!
        AlertDialog(
            onDismissRequest = { viewingTrackingOrder = null },
            title = { Text("顺丰速运物流追踪", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("运单编号: ${o.trackingNumber}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    // Dynamic step-timeline
                    val steps = when (o.status) {
                        "PENDING" -> listOf(
                            "【已下单】 订单提交成功，等待商家配货仓库出库" to "今日"
                        )
                        "SHIPPED" -> listOf(
                            "【运输中】 顺丰速运已接单，揽件员已收件派送中" to "揽件成功",
                            "【已下单】 仓库已完成打包，商品正式出库" to "今日"
                        )
                        "DELIVERED" -> listOf(
                            "【已签收】 商品已送达指定地址，感谢在易购电子购物！" to "已签收",
                            "【派送中】 顺丰快递员小王正在为您配送，请保持电话畅通" to "派送中",
                            "【运输中】 快件已到达 深圳南山科技园集散中心" to "昨日",
                            "【已下单】 仓库已配货发货，顺丰寄出" to "前日"
                        )
                        else -> listOf(
                            "【售后中】 售后退款申请已受理，款项将原路返还" to "今日"
                        )
                    }

                    steps.forEachIndexed { i, (step, date) ->
                        Row(verticalAlignment = Alignment.Top) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (i == 0) Color(0xFF10B981) else Color.LightGray)
                                )
                                if (i < steps.size - 1) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(30.dp)
                                            .background(Color.LightGray)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(step, fontSize = 11.sp, fontWeight = if (i == 0) FontWeight.Bold else FontWeight.Normal, color = if (i == 0) Color(0xFF10B981) else Color.Unspecified)
                                Text(date, fontSize = 9.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewingTrackingOrder = null }) {
                    Text("关闭")
                }
            }
        )
    }

    // Electronic Invoice Mock PDF Dialog
    if (viewingInvoiceOrder != null) {
        val o = viewingInvoiceOrder!!
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(o.timestamp))
        AlertDialog(
            onDismissRequest = { viewingInvoiceOrder = null },
            title = { Text("电子发票预览", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)), // Classic yellow paper invoice aesthetic
                    border = BorderStroke(1.dp, Color(0xFFFBBF24))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("北京市电子增值税普通发票", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        Text("—— EasyTech Retail Co., Ltd. ——", fontSize = 9.sp, color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))

                        Text("发票代码: 011002300111", fontSize = 10.sp, color = Color.Gray)
                        Text("发票号码: 48918239", fontSize = 10.sp, color = Color.Gray)
                        Text("开票时间: $dateStr", fontSize = 10.sp, color = Color.Gray)
                        Text("订单编号: ${o.orderId}", fontSize = 10.sp, color = Color.Gray)
                        
                        HorizontalDivider(color = Color(0xFFFBBF24))

                        Text("发票抬头: ${o.invoiceTitle}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("纳税人识别号: 91110105MA001A8X90 (个人/公司)", fontSize = 10.sp, color = Color.Gray)
                        Text("收货人信息: ${o.contactName} (${o.contactPhone})", fontSize = 10.sp, color = Color.Gray)

                        HorizontalDivider(color = Color(0xFFFBBF24))

                        Text("开票内容: *电子数码及配件商品*", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("商品销售价格合计: ￥${o.totalAmount.toInt()}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("增值税率: 免税 (零售端计入)", fontSize = 10.sp, color = Color.Gray)
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("（国家税务总局全国统一发票监制章）", fontSize = 8.sp, color = Color.Red, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewingInvoiceOrder = null }) {
                    Text("下载并导出 PDF")
                }
            }
        )
    }
}

@Composable
fun OrderCard(
    order: OrderEntity,
    items: List<CartItemEntity>,
    onProductClick: (String) -> Unit,
    onTrackLogistics: () -> Unit,
    onDownloadInvoice: () -> Unit,
    onApplyAftersales: () -> Unit
) {
    val dateStr = remember(order.timestamp) {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(order.timestamp))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header: Date & Status text
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("订单号: ${order.orderId}", fontSize = 11.sp, color = Color.Gray)
                    Text(dateStr, fontSize = 10.sp, color = Color.Gray)
                }

                // Status Badge
                val (statusText, badgeColor) = when (order.status) {
                    "PENDING" -> "等待发货" to Color(0xFFF97316)
                    "SHIPPED" -> "已发货/运输中" to Color(0xFF2563EB)
                    "DELIVERED" -> "已妥投/完成" to Color(0xFF10B981)
                    else -> "已售后退款" to Color(0xFFEF4444)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(badgeColor.copy(alpha = 0.12f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(statusText, color = badgeColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
            Spacer(modifier = Modifier.height(8.dp))

            // Products Row List
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items.forEach { p ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProductClick(p.productId) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = p.name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "x${p.quantity}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "￥${p.price.toInt()}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
            Spacer(modifier = Modifier.height(8.dp))

            // Total billing
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = order.address,
                        fontSize = 10.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(140.dp)
                    )
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    Text("实付总额: ", fontSize = 11.sp, color = Color.Gray)
                    Text("￥${order.totalAmount.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Timeline & Operations buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Return/Refund Button
                if (order.status != "REFUNDED") {
                    OutlinedButton(
                        onClick = onApplyAftersales,
                        modifier = Modifier.height(30.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Text("申请售后", fontSize = 11.sp)
                    }
                }

                // Invoice Button
                OutlinedButton(
                    onClick = onDownloadInvoice,
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text("电子发票", fontSize = 11.sp)
                }

                // Logistics tracking Timeline
                Button(
                    onClick = onTrackLogistics,
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("物流追踪", fontSize = 11.sp)
                }
            }
        }
    }
}
