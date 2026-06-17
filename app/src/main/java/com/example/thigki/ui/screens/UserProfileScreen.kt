package com.example.thigki.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.thigki.data.Coupon
import com.example.thigki.ui.theme.UserPrimary
import com.example.thigki.ui.viewmodel.AuthViewModel
import com.example.thigki.ui.viewmodel.CouponViewModel
import kotlinx.coroutines.launch
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    authViewModel: AuthViewModel,
    couponViewModel: CouponViewModel,
    onManageSubscription: () -> Unit,
    onSignOut: () -> Unit
) {
    val user by authViewModel.currentUser.collectAsStateWithLifecycle()
    val userProfile by authViewModel.userProfile.collectAsStateWithLifecycle()
    val allCoupons by couponViewModel.coupons.collectAsStateWithLifecycle()
    val userCoupons by couponViewModel.userCoupons.collectAsStateWithLifecycle()
    
    val scope = rememberCoroutineScope()
    val formatter = DecimalFormat("#,###")
    
    var showAddressDialog by remember { mutableStateOf(false) }
    var showExchangeDialog by remember { mutableStateOf(false) }

    // Cập nhật userId cho couponViewModel để lắng nghe mã của user
    LaunchedEffect(user?.uid) {
        couponViewModel.setUserId(user?.uid)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trang cá nhân", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = UserPrimary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F5F5))
        ) {
            // Profile Header
            Surface(
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(UserPrimary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = UserPrimary, modifier = Modifier.size(36.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(userProfile?.name?.takeIf { it.isNotEmpty() } ?: user?.email ?: "Người dùng", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            when {
                                (userProfile?.points ?: 0) > 2000 -> "Hội viên Kim cương"
                                (userProfile?.points ?: 0) > 1000 -> "Hội viên Vàng"
                                else -> "Hội viên Bạc"
                            },
                            color = UserPrimary,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Loyalty Points
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = UserPrimary)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Điểm thưởng của bạn", color = Color.White.copy(alpha = 0.8f))
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFD700))
                            Spacer(Modifier.width(8.dp))
                            Text(formatter.format(userProfile?.points ?: 0), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = { showExchangeDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = UserPrimary)
                    ) {
                        Text("Đổi mã", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // COUPON
            if (userCoupons.isNotEmpty()) {
                Text(
                    "Mã giảm giá của bạn",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(8.dp))
                userCoupons.forEach { userCoupon ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = UserPrimary)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(userCoupon.code, fontWeight = FontWeight.Bold)
                                Text(userCoupon.description, fontSize = 12.sp, color = Color.Gray)
                                if (userCoupon.minOrderValue > 0) {
                                    Text("Đơn tối thiểu: ${formatter.format(userCoupon.minOrderValue)}đ", fontSize = 11.sp, color = UserPrimary)
                                }
                            }
                            Text(
                                if (userCoupon.isPercentage) "-${userCoupon.discountValue.toInt()}%" 
                                else "-${formatter.format(userCoupon.discountValue)}đ",
                                fontWeight = FontWeight.Black,
                                color = UserPrimary
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // Menu Items
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(Color.White, RoundedCornerShape(12.dp))
            ) {
                ProfileMenuItem(
                    icon = Icons.Default.DateRange,
                    title = "Gói cà phê định kỳ",
                    subtitle = "Quản lý gói giao cà phê của bạn",
                    onClick = onManageSubscription
                )
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                ProfileMenuItem(
                    icon = Icons.Default.LocationOn,
                    title = "Sổ địa chỉ",
                    subtitle = "Quản lý địa chỉ giao hàng",
                    onClick = { showAddressDialog = true }
                )
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                ProfileMenuItem(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    title = "Đăng xuất",
                    subtitle = "",
                    titleColor = Color.Red,
                    onClick = onSignOut
                )
            }
        }

        if (showExchangeDialog) {
            ExchangeCouponDialog(
                userPoints = userProfile?.points ?: 0,
                availableCoupons = allCoupons.filter { it.pointCost > 0 && it.quantity != 0 },
                onDismiss = { showExchangeDialog = false },
                onExchange = { coupon ->
                    user?.uid?.let { uid ->
                        couponViewModel.exchangeCoupon(uid, coupon)
                    }
                    showExchangeDialog = false
                }
            )
        }

        if (showAddressDialog) {
            AddressBookDialog(
                addresses = userProfile?.savedAddresses ?: emptyList(),
                onDismiss = { showAddressDialog = false },
                onSave = { updatedAddresses ->
                    val profile = (userProfile ?: com.example.thigki.data.UserProfile(uid = user?.uid ?: "")).copy(
                        savedAddresses = updatedAddresses
                    )
                    authViewModel.updateProfile(profile)
                }
            )
        }
    }
}

@Composable
fun ExchangeCouponDialog(
    userPoints: Int,
    availableCoupons: List<com.example.thigki.data.Coupon>,
    onDismiss: () -> Unit,
    onExchange: (com.example.thigki.data.Coupon) -> Unit
) {
    val formatter = DecimalFormat("#,###")
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Đổi điểm lấy mã giảm giá") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Điểm hiện có: ${formatter.format(userPoints)}", fontWeight = FontWeight.Bold, color = UserPrimary)
                Spacer(Modifier.height(12.dp))
                
                if (availableCoupons.isEmpty()) {
                    Text("Hiện chưa có mã nào để đổi.", color = Color.Gray, fontSize = 14.sp)
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                        items(availableCoupons) { coupon ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (userPoints >= coupon.pointCost) Color(0xFFE3F2FD) else Color(0xFFF5F5F5)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(coupon.code, fontWeight = FontWeight.Bold)
                                        Text(coupon.description, fontSize = 12.sp)
                                        Text("${formatter.format(coupon.pointCost)} điểm", color = UserPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = { onExchange(coupon) },
                                        enabled = userPoints >= coupon.pointCost,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        modifier = Modifier.height(32.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = UserPrimary)
                                    ) {
                                        Text("Đổi", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Đóng") }
        }
    )
}

@Composable
fun AddressBookDialog(
    addresses: List<com.example.thigki.data.UserAddress>,
    onDismiss: () -> Unit,
    onSave: (List<com.example.thigki.data.UserAddress>) -> Unit
) {
    var showAddForm by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sổ địa chỉ") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (showAddForm) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Họ tên") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Số điện thoại") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Địa chỉ") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showAddForm = false }) { Text("Hủy") }
                            Button(onClick = {
                                if (name.isNotBlank() && phone.isNotBlank() && address.isNotBlank()) {
                                    val newAddress = com.example.thigki.data.UserAddress(
                                        id = System.currentTimeMillis().toString(),
                                        name = name,
                                        phone = phone,
                                        address = address,
                                        isDefault = addresses.isEmpty()
                                    )
                                    onSave(addresses + newAddress)
                                    showAddForm = false
                                    name = ""; phone = ""; address = ""
                                }
                            }) { Text("Lưu") }
                        }
                    }
                } else {
                    Button(
                        onClick = { showAddForm = true },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Thêm địa chỉ mới")
                    }
                    
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(addresses) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                            ) {
                                Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(item.name, fontWeight = FontWeight.Bold)
                                        Text(item.phone, fontSize = 12.sp)
                                        Text(item.address, fontSize = 12.sp)
                                    }
                                    IconButton(onClick = {
                                        onSave(addresses.filter { it.id != item.id })
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Đóng") }
        }
    )
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    titleColor: Color = Color.Black,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = if(titleColor == Color.Red) Color.Red else Color.Gray)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = titleColor)
                if (subtitle.isNotEmpty()) {
                    Text(subtitle, fontSize = 13.sp, color = Color.Gray)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.LightGray)
        }
    }
}
