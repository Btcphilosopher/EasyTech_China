package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ShopViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: ShopViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppShell(viewModel)
            }
        }
    }
}

@Composable
fun MainAppShell(viewModel: ShopViewModel) {
    val navController = rememberNavController()
    var isAdminMode by remember { mutableStateOf(false) }

    // Navigation items for standard client bottom bar
    val navItems = listOf(
        Triple("home", "首页", Icons.Default.Home),
        Triple("category", "分类", Icons.Default.Category),
        Triple("chat", "AI客服", Icons.Default.SupportAgent),
        Triple("cart", "购物车", Icons.Default.ShoppingCart),
        Triple("user", "我的", Icons.Default.Person)
    )

    // Track active route
    var currentRoute by remember { mutableStateOf("home") }

    // Sync active route with NavHost backstack changes
    LaunchedEffect(navController) {
        navController.currentBackStackEntryFlow.collect { backStackEntry ->
            backStackEntry.destination.route?.let { route ->
                currentRoute = route
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (!isAdminMode) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    navItems.forEach { (route, label, icon) ->
                        val isSelected = currentRoute.startsWith(route)
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != route) {
                                    currentRoute = route
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = { Text(label, fontSize = 10.sp) },
                            modifier = Modifier.testTag("nav_btn_$route"),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = Color(0xFF94A3B8),
                                unselectedTextColor = Color(0xFF94A3B8),
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            )
                        )
                    }
                }
            } else {
                // Administrative OMS/WMS bottom navigation bar
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ) {
                    NavigationBarItem(
                        selected = true,
                        onClick = {
                            isAdminMode = false
                            navController.navigate("user") {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Logout, contentDescription = "Exit Admin", tint = Color.White) },
                        label = { Text("退出管理后台 (返回商城客户版)", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("exit_admin_nav_btn")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    viewModel = viewModel,
                    onProductClick = { productId ->
                        navController.navigate("product_detail/$productId")
                    },
                    onSearchTrigger = {
                        navController.navigate("category")
                    },
                    onNavigateToCategory = { catName ->
                        navController.navigate("category?categoryName=$catName")
                    }
                )
            }

            composable(
                route = "category?categoryName={categoryName}",
                arguments = listOf(navArgument("categoryName") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { backStackEntry ->
                val categoryName = backStackEntry.arguments?.getString("categoryName")
                CategoryScreen(
                    viewModel = viewModel,
                    initialCategory = categoryName,
                    onProductClick = { productId ->
                        navController.navigate("product_detail/$productId")
                    }
                )
            }

            composable("chat") {
                CustomerServiceScreen(viewModel = viewModel)
            }

            composable("cart") {
                CartScreen(
                    viewModel = viewModel,
                    onNavigateToProduct = { productId ->
                        navController.navigate("product_detail/$productId")
                    },
                    onGoToCheckout = {
                        navController.navigate("checkout")
                    }
                )
            }

            composable("checkout") {
                CheckoutScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOrderPlaced = { orderId ->
                        navController.navigate("orders") {
                            popUpTo("home") { inclusive = false }
                        }
                    }
                )
            }

            composable("orders") {
                OrderScreen(
                    viewModel = viewModel,
                    onNavigateToProduct = { productId ->
                        navController.navigate("product_detail/$productId")
                    }
                )
            }

            composable(
                route = "product_detail/{productId}",
                arguments = listOf(navArgument("productId") { type = NavType.StringType })
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId") ?: ""
                ProductDetailScreen(
                    viewModel = viewModel,
                    productId = productId,
                    onBack = { navController.popBackStack() },
                    onNavigateToCart = {
                        currentRoute = "cart"
                        navController.navigate("cart") {
                            popUpTo("home") { inclusive = false }
                        }
                    },
                    onBuyNow = {
                        navController.navigate("checkout")
                    }
                )
            }

            composable("user") {
                if (isAdminMode) {
                    AdminConsoleScreen(viewModel = viewModel)
                } else {
                    UserScreen(
                        viewModel = viewModel,
                        isAdminMode = isAdminMode,
                        onAdminModeChange = { isChecked ->
                            isAdminMode = isChecked
                        },
                        onNavigateToProduct = { productId ->
                            navController.navigate("product_detail/$productId")
                        }
                    )
                }
            }
        }
    }
}
