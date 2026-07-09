package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AddressEntity
import com.example.data.ProductCatalog
import com.example.viewmodel.ShopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScreen(
    viewModel: ShopViewModel,
    isAdminMode: Boolean,
    onAdminModeChange: (Boolean) -> Unit,
    onNavigateToProduct: (String) -> Unit
) {
    val context = LocalContext.current
    val addresses by viewModel.addresses.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val history by viewModel.browseHistory.collectAsState()
    val products by viewModel.products.collectAsState()

    var showAddAddressDialog by remember { mutableStateOf(false) }
    var activeSection by remember { mutableStateOf("HISTORY") } // "HISTORY", "FAVORITE", "ADDRESS"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("个人会员中心", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp) },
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
                .verticalScroll(rememberScrollState())
        ) {
            // 1. User Header card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(bottom = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile Image
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Avatar",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "黄金尊贵会员 (Tom)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.tertiary)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "专属免运费特权 · 积分 8240 pt",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // 2. Statistical Row Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    Triple("浏览历史", history.size.toString(), "HISTORY"),
                    Triple("我的收藏", favorites.size.toString(), "FAVORITE"),
                    Triple("收货地址", addresses.size.toString(), "ADDRESS")
                ).forEach { (label, count, section) ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { activeSection = section },
                        colors = CardDefaults.cardColors(
                            containerColor = if (activeSection == section) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = 1.2.dp,
                            color = if (activeSection == section) MaterialTheme.colorScheme.secondary else Color.Transparent
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(count, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(label, fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }

            // 3. ENTERPRISE ADMIN TOGGLE SECTION (ADMIN PORTAL)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "商家/仓储/运营后台模式",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "切换至 OMS 订单、WMS 仓库与企业大盘",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Switch(
                        checked = isAdminMode,
                        onCheckedChange = {
                            onAdminModeChange(it)
                            Toast.makeText(
                                context,
                                if (it) "成功进入管理后台系统" else "返回买家购物客户端",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier.testTag("admin_mode_switch")
                    )
                }
            }

            // 4. Dynamic Section Display
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (activeSection) {
                            "HISTORY" -> "最近浏览历史"
                            "FAVORITE" -> "收藏的产品库"
                            else -> "寄送收货地址管理"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    if (activeSection == "ADDRESS") {
                        IconButton(
                            onClick = { showAddAddressDialog = true },
                            modifier = Modifier
                                .size(32.dp)
                                .background(MaterialTheme.colorScheme.secondary, CircleShape)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Address", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    } else if (activeSection == "HISTORY" && history.isNotEmpty()) {
                        TextButton(onClick = { viewModel.clearBrowseHistory() }) {
                            Text("清空历史", fontSize = 11.sp, color = Color.Red)
                        }
                    }
                }

                // Render active section contents
                when (activeSection) {
                    "HISTORY" -> {
                        if (history.isEmpty()) {
                            Text("还没有浏览过任何电子产品", fontSize = 12.sp, color = Color.Gray)
                        } else {
                            // Find the product lists representing histories
                            val historyProducts = history.mapNotNull { h -> products.find { it.id == h.productId } }
                            historyProducts.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .clickable { onNavigateToProduct(item.id) }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(45.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.White)
                                    ) {
                                        AsyncImage(
                                            model = item.image,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        Text("￥${item.price.toInt()}", fontSize = 11.sp, color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                                    }
                                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    "FAVORITE" -> {
                        if (favorites.isEmpty()) {
                            Text("您的收藏夹空空如也", fontSize = 12.sp, color = Color.Gray)
                        } else {
                            val favoriteProducts = favorites.mapNotNull { f -> products.find { it.id == f.productId } }
                            favoriteProducts.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .clickable { onNavigateToProduct(item.id) }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(45.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.White)
                                    ) {
                                        AsyncImage(
                                            model = item.image,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        Text("￥${item.price.toInt()}", fontSize = 11.sp, color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(onClick = { viewModel.toggleFavorite(item.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove Favorite", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                    "ADDRESS" -> {
                        if (addresses.isEmpty()) {
                            Text("您还没有设置收货地址", fontSize = 12.sp, color = Color.Gray)
                        } else {
                            addresses.forEach { addr ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("${addr.name}  ${addr.phone}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                if (addr.isDefault) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(3.dp))
                                                            .background(Color(0xFF10B981).copy(alpha = 0.12f))
                                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                                    ) {
                                                        Text("默认", color = Color(0xFF10B981), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                            Row {
                                                if (!addr.isDefault) {
                                                    TextButton(onClick = { viewModel.setAsDefaultAddress(addr.id) }) {
                                                        Text("设为默认", fontSize = 10.sp)
                                                    }
                                                }
                                                IconButton(onClick = { viewModel.deleteAddress(addr.id) }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(14.dp))
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("${addr.province}${addr.city}${addr.district}${addr.detail}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // Add Address Form Dialog
    if (showAddAddressDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var province by remember { mutableStateOf("") }
        var city by remember { mutableStateOf("") }
        var district by remember { mutableStateOf("") }
        var detail by remember { mutableStateOf("") }
        var isDefault by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddAddressDialog = false },
            title = { Text("新增收货人寄送地址", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("姓名") })
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("手机号") })
                    OutlinedTextField(value = province, onValueChange = { province = it }, label = { Text("省份") })
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("城市") })
                    OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text("区/县") })
                    OutlinedTextField(value = detail, onValueChange = { detail = it }, label = { Text("详细地址 (街道、楼牌号)") })
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isDefault, onCheckedChange = { isDefault = it })
                        Text("设为默认收货地址", fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && phone.isNotBlank() && detail.isNotBlank()) {
                            viewModel.saveAddress(
                                AddressEntity(
                                    name = name,
                                    phone = phone,
                                    province = province,
                                    city = city,
                                    district = district,
                                    detail = detail,
                                    isDefault = isDefault
                                )
                            )
                            showAddAddressDialog = false
                            Toast.makeText(context, "地址已成功保存！", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "请填写真实的必填项！", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("保存")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddAddressDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}
