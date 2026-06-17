package com.example.thigki.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.thigki.data.CartItem
import com.example.thigki.ui.theme.UserPrimary
import com.example.thigki.ui.viewmodel.CartViewModel
import com.example.thigki.ui.viewmodel.CouponViewModel
import kotlinx.coroutines.launch
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    cartViewModel: CartViewModel,
    couponViewModel: CouponViewModel,
    onCheckout: () -> Unit,
    onBack: () -> Unit,
) {
    val cartItems by cartViewModel.cartItems.collectAsStateWithLifecycle()
    val subtotal by cartViewModel.subtotal.collectAsStateWithLifecycle()
    val discountAmount by cartViewModel.discountAmount.collectAsStateWithLifecycle()
    val totalAmount by cartViewModel.totalAmount.collectAsStateWithLifecycle()
    val appliedCoupon by cartViewModel.appliedCoupon.collectAsStateWithLifecycle()

    val formatter = DecimalFormat("#,###")
    val scope = rememberCoroutineScope()
    var couponCode by remember { mutableStateOf("") }
    var couponError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Giỏ hàng",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = UserPrimary)
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                CartBottomBar(
                    totalAmount = totalAmount,
                    formatter = formatter,
                    onCheckout = onCheckout,
                )
            }
        }
    ) { padding ->
        if (cartItems.isEmpty()) {
            // Empty state
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.ShoppingCartCheckout,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = Color.LightGray
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Giỏ hàng trống",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Gray
                    )
                    Text(
                        "Hãy thêm sản phẩm yêu thích!",
                        fontSize = 14.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(cartItems, key = { it.product.id }) { item ->
                    CartItemCard(
                        item = item,
                        formatter = formatter,
                        onIncrease = { cartViewModel.updateQuantity(item.product, item.quantity + 1) },
                        onDecrease = { cartViewModel.updateQuantity(item.product, item.quantity - 1) },
                        onRemove = { cartViewModel.removeFromCart(item.product) },
                    )
                }
                // TÍNH năng cho phép hiện mã giảm giá
                item {
                    Spacer(Modifier.height(8.dp))
                    Text("Mã giảm giá", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(8.dp))
                    
                    if (appliedCoupon == null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = couponCode,
                                onValueChange = { 
                                    couponCode = it
                                    couponError = null
                                },
                                placeholder = { Text("Nhập mã (VD: GIAM10)") },
                                modifier = Modifier.weight(1f),
                                isError = couponError != null,
                                singleLine = true
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    scope.launch {
                                        val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
                                        // Kiểm tra xem user có sở hữu mã này không
                                        val userCoupon = couponViewModel.findUserCoupon(userId, couponCode)
                                        
                                        if (userCoupon != null) {
                                            if (subtotal >= userCoupon.minOrderValue) {
                                                // Áp dụng UserCoupon thay vì Coupon chung
                                                // Để đơn giản, ta convert sang Coupon object
                                                val coupon = com.example.thigki.data.Coupon(
                                                    id = userCoupon.couponId,
                                                    code = userCoupon.code,
                                                    description = userCoupon.description,
                                                    discountValue = userCoupon.discountValue,
                                                    isPercentage = userCoupon.isPercentage,
                                                    minOrderValue = userCoupon.minOrderValue
                                                )
                                                cartViewModel.applyCoupon(coupon)
                                                couponCode = ""
                                            } else {
                                                couponError = "không thể áp dụng, chưa đủ điều kiện"
                                            }
                                        } else {
                                            // Thử tìm mã chung (nếu cho phép dùng mã chung)
                                            val globalCoupon = couponViewModel.findCoupon(couponCode)
                                            if (globalCoupon != null && globalCoupon.pointCost == 0) {
                                                if (subtotal >= globalCoupon.minOrderValue) {
                                                    cartViewModel.applyCoupon(globalCoupon)
                                                    couponCode = ""
                                                } else {
                                                    couponError = "không thể áp dụng, chưa đủ điều kiện"
                                                }
                                            } else {
                                                couponError = "Mã không hợp lệ hoặc bạn chưa sở hữu"
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = UserPrimary)
                            ) {
                                Text("Áp dụng")
                            }
                        }
                        if (couponError != null) {
                            Text(couponError!!, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    } else {
                        Surface(
                            color = UserPrimary.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = UserPrimary)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Mã đã áp dụng: ${appliedCoupon!!.code}", fontWeight = FontWeight.Bold)
                                    Text(appliedCoupon!!.description, fontSize = 12.sp)
                                }
                                TextButton(onClick = { cartViewModel.applyCoupon(null) }) {
                                    Text("Gỡ", color = Color.Red)
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(16.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF9F9F9), RoundedCornerShape(12.dp))
                            .padding(16.dp)
                    ) {
                        SummaryRow("Tạm tính", formatter.format(subtotal) + "đ")
                        if (discountAmount > 0) {
                            SummaryRow("Giảm giá", "-" + formatter.format(discountAmount) + "đ", color = Color.Red)
                        }
                        HorizontalDivider(Modifier.padding(vertical = 12.dp))
                        SummaryRow("Tổng cộng", formatter.format(totalAmount) + "đ", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun SummaryRow(
    label: String,
    value: String,
    color: Color = Color.Black,
    fontWeight: FontWeight = FontWeight.Normal,
    fontSize: androidx.compose.ui.unit.TextUnit = 14.sp
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, fontSize = fontSize)
        Text(value, color = color, fontWeight = fontWeight, fontSize = fontSize)
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    formatter: DecimalFormat,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ảnh sản phẩm
            AsyncImage(
                model = rememberImageModel(item.product.file),
                contentDescription = item.product.tenSanPham,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.product.tenSanPham,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1
                )
                Text(
                    item.product.loaiSanPham,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    "${formatter.format(item.product.gia)}đ",
                    color = UserPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                // Nút xóa
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Xóa",
                        tint = Color.Red.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                // Điều chỉnh số lượng
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                        .padding(horizontal = 4.dp)
                ) {
                    IconButton(
                        onClick = onDecrease,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Default.Remove,
                            contentDescription = "Giảm",
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        "${item.quantity}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.widthIn(min = 24.dp),
                        textAlign = TextAlign.Center
                    )
                    IconButton(
                        onClick = onIncrease,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Tăng",
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartBottomBar(
    totalAmount: Double,
    formatter: DecimalFormat,
    onCheckout: () -> Unit,
) {
    Surface(
        tonalElevation = 8.dp,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Tổng tiền", fontSize = 12.sp, color = Color.Gray)
                Text(
                    "${formatter.format(totalAmount)}đ",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = UserPrimary
                )
            }
            Button(
                onClick = onCheckout,
                colors = ButtonDefaults.buttonColors(containerColor = UserPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Đặt hàng", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
