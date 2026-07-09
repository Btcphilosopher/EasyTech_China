package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AddressEntity
import com.example.data.CartItemEntity
import com.example.viewmodel.ShopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: ShopViewModel,
    onBack: () -> Unit,
    onOrderPlaced: (String) -> Unit
) {
    val context = LocalContext.current
    val cartItems by viewModel.cartItems.collectAsState()
    val subtotal by viewModel.cartSubtotal.collectAsState()
    val shipping by viewModel.shippingFee.collectAsState()
    val total by viewModel.finalTotal.collectAsState()
    val selectedCoupon by viewModel.selectedCoupon.collectAsState()

    val addresses by viewModel.addresses.collectAsState()
    val activeAddress by viewModel.activeAddress.collectAsState()
    val deliveryMethod by viewModel.deliveryMethod.collectAsState()
    val invoiceTitle by viewModel.invoiceTitle.collectAsState()

    val selectedItems = remember(cartItems) { cartItems.filter { it.isSelected } }

    var showAddressDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("确认订单", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 6.dp,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("实付应结:", fontSize = 11.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("￥", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                            Text(
                                text = total.toInt().toString(),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFEF4444)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.placeOrder { orderId ->
                                Toast.makeText(context, "订单下单成功！", Toast.LENGTH_LONG).show()
                                onOrderPlaced(orderId)
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier
                            .width(180.dp)
                            .height(46.dp)
                            .testTag("submit_order_btn")
                    ) {
                        Text("提交订单", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Delivery Address Card
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showAddressDialog = true }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("收货地址", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("切换地址", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (activeAddress == null) {
                        Text("请设置您的收货寄送地址", fontSize = 13.sp, color = Color.Red)
                    } else {
                        val addr = activeAddress!!
                        Text(
                            text = "${addr.name}  ${addr.phone}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${addr.province} ${addr.city} ${addr.district} ${addr.detail}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            // 2. Delivery Method Card
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("配送服务方式", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Standard delivery
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (deliveryMethod == "STANDARD") MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f) else Color.Transparent)
                                .border(1.dp, if (deliveryMethod == "STANDARD") MaterialTheme.colorScheme.secondary else Color.LightGray, RoundedCornerShape(8.dp))
                                .clickable { viewModel.deliveryMethod.value = "STANDARD" }
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("普通配送", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("顺丰/圆通 ￥15", fontSize = 9.sp, color = Color.Gray)
                            }
                        }

                        // Express delivery
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (deliveryMethod == "EXPRESS") MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f) else Color.Transparent)
                                .border(1.dp, if (deliveryMethod == "EXPRESS") MaterialTheme.colorScheme.secondary else Color.LightGray, RoundedCornerShape(8.dp))
                                .clickable { viewModel.deliveryMethod.value = "EXPRESS" }
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("极速专送", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("当日速达 ￥25", fontSize = 9.sp, color = Color.Gray)
                            }
                        }

                        // Store Pickup
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (deliveryMethod == "PICKUP") MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f) else Color.Transparent)
                                .border(1.dp, if (deliveryMethod == "PICKUP") MaterialTheme.colorScheme.secondary else Color.LightGray, RoundedCornerShape(8.dp))
                                .clickable { viewModel.deliveryMethod.value = "PICKUP" }
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("门店自提", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("预约自取 免运费", fontSize = 9.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }

            // 3. Electronic Invoice Details Card
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("电子发票信息", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = invoiceTitle,
                        onValueChange = { viewModel.invoiceTitle.value = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("发票抬头 (个人/公司名称)", fontSize = 12.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.secondary,
                            unfocusedBorderColor = Color.LightGray
                        ),
                        singleLine = true
                    )
                }
            }

            // 4. Selected Items Preview Card
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("商品清单 (${selectedItems.sumOf { it.quantity }}件)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))

                    selectedItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White)
                            ) {
                                AsyncImage(
                                    model = item.image,
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, fontSize = 12.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                                Text("单价: ￥${item.price.toInt()}   数量: x${item.quantity}", fontSize = 11.sp, color = Color.Gray)
                            }
                            Text("￥${(item.price * item.quantity).toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
                    }
                }
            }
        }
    }

    // Toggle address list sheet dialog
    if (showAddressDialog) {
        AlertDialog(
            onDismissRequest = { showAddressDialog = false },
            title = { Text("选择收货地址", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    addresses.forEach { addr ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.activeAddress.value = addr
                                    showAddressDialog = false
                                }
                                .border(
                                    1.dp,
                                    if (activeAddress?.id == addr.id) MaterialTheme.colorScheme.secondary else Color.LightGray,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${addr.name}  ${addr.phone}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                if (addr.isDefault) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Color(0xFF10B981).copy(alpha = 0.15f))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text("默认", color = Color(0xFF10B981), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${addr.province}${addr.city}${addr.district}${addr.detail}", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddressDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}
