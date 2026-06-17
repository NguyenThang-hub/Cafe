package com.example.thigki.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.thigki.ui.screens.*
import com.example.thigki.ui.theme.UserPrimary
import com.example.thigki.ui.viewmodel.*

object UserRoutes {
    const val HOME = "user_home"
    const val CART = "user_cart"
    const val ORDERS = "user_orders"
    const val PROFILE = "user_profile"
    const val CHECKOUT = "user_checkout"
    const val SUCCESS = "user_order_success/{orderId}"
    const val DETAIL = "product_detail/{productId}"
    const val QUIZ = "user_coffee_quiz"
    const val QUIZ_RESULT = "quiz_result/{doiTuongPha}/{huongVi}/{mucDoRang}"
    const val SUBSCRIPTION = "user_subscription"
}

private data class UserNavItem(val route: String, val label: String, val icon: ImageVector)

private val userNavItems = listOf(
    UserNavItem(UserRoutes.HOME, "Trang chủ", Icons.Default.Home),
    UserNavItem(UserRoutes.CART, "Giỏ hàng", Icons.Default.ShoppingCart),
    UserNavItem(UserRoutes.ORDERS, "Đơn hàng", Icons.Default.Receipt),
    UserNavItem(UserRoutes.PROFILE, "Cá nhân", Icons.Default.Person),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserApp(
    productViewModel: ProductViewModel,
    authViewModel: AuthViewModel,
    cartViewModel: CartViewModel,
    orderViewModel: OrderViewModel,
    couponViewModel: CouponViewModel,
) {
    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route

    val products by productViewModel.products.collectAsStateWithLifecycle()
    val cartCount by cartViewModel.cartCount.collectAsStateWithLifecycle()

    val bottomNavRoutes = userNavItems.map { it.route }
    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                    userNavItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(UserRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (item.route == UserRoutes.CART && cartCount > 0) {
                                            Badge { Text(cartCount.toString()) }
                                        }
                                    }
                                ) {
                                    Icon(item.icon, contentDescription = item.label)
                                }
                            },
                            label = {
                                Text(
                                    item.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (currentRoute == item.route) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = UserPrimary,
                                selectedTextColor = UserPrimary,
                                indicatorColor = UserPrimary.copy(alpha = 0.12f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = UserRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(UserRoutes.HOME) {
                UserProductListScreen(
                    products = products,
                    cartCount = cartCount,
                    onAddToCart = { cartViewModel.addToCart(it) },
                    onCartClick = { navController.navigate(UserRoutes.CART) },
                    onProductClick = { productId -> navController.navigate("product_detail/$productId") },
                    onQuizClick = { navController.navigate(UserRoutes.QUIZ) },
                    onSignOut = { authViewModel.signOut() },
                )
            }

            composable(UserRoutes.CART) {
                CartScreen(
                    cartViewModel = cartViewModel,
                    couponViewModel = couponViewModel,
                    onCheckout = { navController.navigate("user_checkout") },
                    onBack = { navController.popBackStack() },
                )
            }

            composable(UserRoutes.CHECKOUT) {
                CheckoutScreen(
                    cartViewModel = cartViewModel,
                    orderViewModel = orderViewModel,
                    authViewModel = authViewModel,
                    couponViewModel = couponViewModel,
                    onSuccess = { orderId ->
                        navController.navigate("user_order_success/$orderId") {
                            popUpTo(UserRoutes.CART) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() },
                )
            }

            composable(
                route = UserRoutes.SUCCESS,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType }),
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId") ?: ""
                OrderSuccessScreen(
                    orderId = orderId,
                    onViewOrders = {
                        navController.navigate(UserRoutes.ORDERS) {
                            popUpTo(UserRoutes.HOME) { inclusive = false }
                        }
                    },
                    onContinueShopping = {
                        navController.navigate(UserRoutes.HOME) {
                            popUpTo(UserRoutes.HOME) { inclusive = true }
                        }
                    },
                )
            }

            composable(UserRoutes.ORDERS) {
                MyOrdersScreen(
                    orderViewModel = orderViewModel,
                    authViewModel = authViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(UserRoutes.PROFILE) {
                UserProfileScreen(
                    authViewModel = authViewModel,
                    couponViewModel = couponViewModel,
                    onManageSubscription = { navController.navigate(UserRoutes.SUBSCRIPTION) },
                    onSignOut = { authViewModel.signOut() }
                )
            }

            composable(UserRoutes.SUBSCRIPTION) {
                SubscriptionScreen(
                    authViewModel = authViewModel,
                    products = products,
                    onBack = { navController.popBackStack() },
                    onOrderNow = { 
                        cartViewModel.addToCart(it)
                        navController.navigate(UserRoutes.CART)
                    }
                )
            }

            composable("product_detail/{productId}") { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId") ?: ""
                ProductDetailScreen(
                    productId = productId,
                    productViewModel = productViewModel,
                    onAddToCart = { cartViewModel.addToCart(it) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(UserRoutes.QUIZ) {
                CoffeeQuizScreen(
                    onComplete = { doiTuongPha, huongVi, mucDoRang ->
                        navController.navigate("quiz_result/$doiTuongPha/$huongVi/$mucDoRang") {
                            popUpTo(UserRoutes.QUIZ) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = UserRoutes.QUIZ_RESULT,
                arguments = listOf(
                    navArgument("doiTuongPha") { type = NavType.StringType },
                    navArgument("huongVi") { type = NavType.StringType },
                    navArgument("mucDoRang") { type = NavType.StringType },
                )
            ) { entry ->
                val doiTuongPha = entry.arguments?.getString("doiTuongPha") ?: ""
                val huongVi = entry.arguments?.getString("huongVi") ?: ""
                val mucDoRang = entry.arguments?.getString("mucDoRang") ?: ""

                QuizResultScreen(
                    products = products,
                    doiTuongPha = doiTuongPha,
                    huongVi = huongVi,
                    mucDoRang = mucDoRang,
                    onAddToCart = { cartViewModel.addToCart(it) },
                    onProductClick = { productId -> navController.navigate("product_detail/$productId") },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

