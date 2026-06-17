package com.example.thigki.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.thigki.ui.theme.AdminPrimary
import com.example.thigki.ui.viewmodel.OrderViewModel
import com.example.thigki.ui.viewmodel.ProductViewModel
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    orderViewModel: OrderViewModel,
    productViewModel: ProductViewModel,
) {
    val allOrders by orderViewModel.allOrders.collectAsStateWithLifecycle()
    val products by productViewModel.products.collectAsStateWithLifecycle()
    val formatter = DecimalFormat("#,###")

    // Tính toán số liệu
    val totalRevenue = allOrders.filter { it.status == "done" }.sumOf { it.totalAmount }
    val pendingOrders = allOrders.count { it.status == "pending" }
    val shippingOrders = allOrders.count { it.status == "shipping" }
    val totalProducts = products.size

    LaunchedEffect(Unit) {
        orderViewModel.observeAllOrders()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BẢNG ĐIỀU KHIỂN", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AdminPrimary)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hàng 1: Doanh thu & Sản phẩm
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Doanh thu (Done)",
                        value = "${formatter.format(totalRevenue)}đ",
                        icon = Icons.Default.AttachMoney,
                        containerColor = Color(0xFFE8F5E9),
                        contentColor = Color(0xFF2E7D32)
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Tổng sản phẩm",
                        value = totalProducts.toString(),
                        icon = Icons.Default.ShoppingBag,
                        containerColor = Color(0xFFE3F2FD),
                        contentColor = Color(0xFF1565C0)
                    )
                }
            }

            // Hàng 2: Trạng thái đơn hàng
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Trạng thái vận đơn", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(16.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            StatusIndicator("Chờ duyệt", pendingOrders.toString(), Color(0xFFFF9800))
                            StatusIndicator("Đang giao", shippingOrders.toString(), Color(0xFF9C27B0))
                            StatusIndicator("Tổng đơn", allOrders.size.toString(), Color.Gray)
                        }
                    }
                }
            }

            // Hàng 3: Gợi ý/Phân tích (Mock data cho ý tưởng)
            item {
                Text("Phân tích bán hàng", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(top = 8.dp))
            }
            
            item {
                AnalysisRow("Loại cà phê được yêu thích nhất", "Espresso", Icons.Default.Star)
            }
            item {
                AnalysisRow("Khách hàng thân thiết nhất", "User_8291", Icons.Default.People)
            }
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = contentColor)
            Spacer(Modifier.height(8.dp))
            Text(title, fontSize = 12.sp, color = contentColor.copy(alpha = 0.7f))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = contentColor)
        }
    }
}

@Composable
fun StatusIndicator(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun AnalysisRow(label: String, value: String, icon: ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = AdminPrimary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(label, modifier = Modifier.weight(1f), fontSize = 14.sp)
            Text(value, fontWeight = FontWeight.Bold, color = AdminPrimary, fontSize = 14.sp)
        }
    }
}
