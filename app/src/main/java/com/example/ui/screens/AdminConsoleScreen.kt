package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CartItemEntity
import com.example.viewmodel.ShopViewModel
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminConsoleScreen(
    viewModel: ShopViewModel
) {
    var activeSubTab by remember { mutableStateOf(0) } // 0: KPI大盘, 1: 订单OMS, 2: 仓储WMS
    val subTabs = listOf("运营KPI大盘", "订单管理OMS", "仓储系统WMS")

    val orders by viewModel.orders.collectAsState()
    val products by viewModel.products.collectAsState()

    val moshi = remember { Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build() }
    val cartListType = remember { Types.newParameterizedType(List::class.java, CartItemEntity::class.java) }
    val cartAdapter = remember { moshi.adapter<List<CartItemEntity>>(cartListType) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("EasyTech 企业级管理大盘", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("易购电子（中国）零售运营后台", fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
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
            // Horizontal Admin Sub-Tabs selectors
            TabRow(
                selectedTabIndex = activeSubTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.secondary
            ) {
                subTabs.forEachIndexed { index, title ->
                    Tab(
                        selected = activeSubTab == index,
                        onClick = { activeSubTab = index },
                        text = { Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("admin_subtab_$index")
                    )
                }
            }

            when (activeSubTab) {
                0 -> KPIDashboardView(orders)
                1 -> OrderOMSView(orders, cartAdapter, viewModel)
                2 -> WarehouseWMSView(products, viewModel)
            }
        }
    }
}

// 1. KPI & STATS DASHBOARD VIEW
@Composable
fun KPIDashboardView(orders: List<com.example.data.OrderEntity>) {
    val totalSales = remember(orders) { orders.sumOf { it.totalAmount } }
    val totalOrdersCount = orders.size
    val pendingCount = orders.count { it.status == "PENDING" }
    val shippedCount = orders.count { it.status == "SHIPPED" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Core KPI Statistics Cards Grid
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("今日GMV累计销售额", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("￥${(totalSales + 128450.0).toInt()}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFEF4444))
                    Text("环比昨日 +15.4%", fontSize = 9.sp, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("转化率与客单价", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("￥5432.00", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    Text("转化率 4.82% (健康)", fontSize = 9.sp, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("全网待配货订单数", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$pendingCount 单", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF97316))
                    Text("其中极速件占 ${if(pendingCount > 0) "50" else "0"}%", fontSize = 9.sp, color = Color.Gray)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("顺丰已揽件派送中", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$shippedCount 单", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2563EB))
                    Text("妥投率 99.8% (高)", fontSize = 9.sp, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                }
            }
        }

        // Category Sales Ratios (Custom Canvas drawing)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "硬件销售分类比例统计 (GMV 占比)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                val categoriesList = listOf(
                    "智能手机" to 0.42f,
                    "电脑整机" to 0.28f,
                    "显卡/CPU" to 0.18f,
                    "外设配件" to 0.12f
                )

                categoriesList.forEach { (cat, pct) ->
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(cat, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text("${(pct * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        // Draw Custom percentage bar via Canvas
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        ) {
                            drawRoundRect(
                                color = Color.LightGray.copy(alpha = 0.3f),
                                size = Size(size.width, size.height)
                            )
                            drawRoundRect(
                                color = if (cat == "智能手机") Color(0xFF3B82F6) else if (cat == "电脑整机") Color(0xFF10B981) else Color(0xFFEF4444),
                                size = Size(size.width * pct, size.height)
                            )
                        }
                    }
                }
            }
        }
    }
}

// 2. OMS: ORDER MANAGEMENT SYSTEM VIEW
@Composable
fun OrderOMSView(
    orders: List<com.example.data.OrderEntity>,
    cartAdapter: com.squareup.moshi.JsonAdapter<List<CartItemEntity>>,
    viewModel: ShopViewModel
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "OMS 实时订单调度面板 (${orders.size}笔订单)",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        items(orders, key = { it.orderId }) { order ->
            val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(order.timestamp))
            val items = try {
                cartAdapter.fromJson(order.itemsJson) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("OMS 单号: ${order.orderId}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("买家: ${order.contactName} (${order.contactPhone})", fontSize = 11.sp, color = Color.Gray)
                        }

                        // Order Status Button controller
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when (order.status) {
                                        "PENDING" -> Color(0xFFF97316).copy(alpha = 0.15f)
                                        "SHIPPED" -> Color(0xFF2563EB).copy(alpha = 0.15f)
                                        else -> Color(0xFF10B981).copy(alpha = 0.15f)
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = when (order.status) {
                                    "PENDING" -> "等待发货"
                                    "SHIPPED" -> "已发货/在途"
                                    else -> "已妥投完成"
                                },
                                color = when (order.status) {
                                    "PENDING" -> Color(0xFFF97316)
                                    "SHIPPED" -> Color(0xFF2563EB)
                                    else -> Color(0xFF10B981)
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("寄送地址: ${order.address}", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(6.dp))

                    items.forEach { p ->
                        Text("  • ${p.name} (x${p.quantity})", fontSize = 11.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Dispatch action buttons
                    if (order.status != "DELIVERED" && order.status != "REFUNDED") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = {
                                    val nextStatus = if (order.status == "PENDING") "SHIPPED" else "DELIVERED"
                                    viewModel.updateOrderStatus(order.orderId, nextStatus)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.height(28.dp).testTag("change_status_btn"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (order.status == "PENDING") "一键打包出库" else "确认揽件妥投",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. WMS: WAREHOUSE MANAGEMENT SYSTEM VIEW
@Composable
fun WarehouseWMSView(
    products: List<com.example.data.Product>,
    viewModel: ShopViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "WMS 库房物料库存中心",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "低于 30 件触发库存黄色预警",
                fontSize = 10.sp,
                color = Color.Red,
                fontWeight = FontWeight.Bold
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(1),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(products, key = { it.id }) { product ->
                val isLowStock = product.stock < 30

                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = 1.2.dp,
                        color = if (isLowStock) Color(0xFFEF4444) else Color.Transparent
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.width(200.dp)) {
                            Text(product.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("库位编号: WH-LOC-${product.id.uppercase()}", fontSize = 9.sp, color = Color.Gray)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isLowStock) {
                                        Icon(Icons.Default.Warning, contentDescription = "Low Stock", tint = Color(0xFFEF4444), modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = "${product.stock} 件",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isLowStock) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = if (isLowStock) "触发自动补货预警" else "库存充足",
                                    fontSize = 9.sp,
                                    color = if (isLowStock) Color(0xFFEF4444) else Color(0xFF10B981)
                                )
                            }

                            // Replenish action button
                            Button(
                                onClick = { viewModel.replenishStock(product.id, 50) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isLowStock) Color(0xFFEF4444) else MaterialTheme.colorScheme.secondary
                                ),
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .height(26.dp)
                                    .testTag("replenish_btn_${product.id}")
                            ) {
                                Text("补货 +50", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
