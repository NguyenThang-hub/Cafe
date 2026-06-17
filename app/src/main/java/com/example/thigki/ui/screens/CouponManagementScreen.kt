package com.example.thigki.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.thigki.data.Coupon
import com.example.thigki.ui.theme.AdminPrimary
import com.example.thigki.ui.viewmodel.CouponViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CouponManagementScreen(
    couponViewModel: CouponViewModel,
    onBack: () -> Unit
) {
    val coupons by couponViewModel.coupons.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingCoupon by remember { mutableStateOf<Coupon?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản lý mã giảm giá", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AdminPrimary)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = AdminPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Thêm mã")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(coupons) { coupon ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    onClick = { editingCoupon = coupon }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(coupon.code, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(coupon.description, fontSize = 14.sp, color = Color.Gray)
                            Text(
                                if (coupon.isPercentage) "Giảm ${coupon.discountValue}%" else "Giảm ${coupon.discountValue}đ",
                                color = AdminPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Đơn tối thiểu: ${coupon.minOrderValue}VNĐ", fontSize = 12.sp)
                            if (coupon.pointCost > 0) {
                                Text("Giá đổi: ${coupon.pointCost} điểm", fontSize = 12.sp, color = Color(0xFFE91E63), fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = if (coupon.quantity == -1) "Số lượng: Không giới hạn" else "Còn lại: ${coupon.quantity}",
                                fontSize = 12.sp,
                                color = if (coupon.quantity == 0) Color.Red else Color.Gray
                            )
                        }
                        IconButton(onClick = { couponViewModel.deleteCoupon(coupon.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = Color.Red)
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AddCouponDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { coupon ->
                    couponViewModel.addCoupon(coupon)
                    showAddDialog = false
                }
            )
        }

        if (editingCoupon != null) {
            AddCouponDialog(
                initialCoupon = editingCoupon,
                onDismiss = { editingCoupon = null },
                onConfirm = { coupon ->
                    couponViewModel.updateCoupon(coupon)
                    editingCoupon = null
                }
            )
        }
    }
}

@Composable
fun AddCouponDialog(
    initialCoupon: Coupon? = null,
    onDismiss: () -> Unit,
    onConfirm: (Coupon) -> Unit
) {
    var code by remember { mutableStateOf(initialCoupon?.code ?: "") }
    var description by remember { mutableStateOf(initialCoupon?.description ?: "") }
    var value by remember { mutableStateOf(initialCoupon?.discountValue?.toString() ?: "") }
    var minValue by remember { mutableStateOf(initialCoupon?.minOrderValue?.toString() ?: "") }
    var pointCost by remember { mutableStateOf(initialCoupon?.pointCost?.toString() ?: "") }
    var quantity by remember { mutableStateOf(initialCoupon?.quantity?.toString() ?: "-1") }
    var isPercentage by remember { mutableStateOf(initialCoupon?.isPercentage ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialCoupon == null) "Thêm mã giảm giá mới" else "Chỉnh sửa mã giảm giá") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Mã (VD: GIAM10)") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Mô tả") })
                OutlinedTextField(value = value, onValueChange = { value = it }, label = { Text("Giá trị giảm") })
                OutlinedTextField(value = minValue, onValueChange = { minValue = it }, label = { Text("Đơn hàng tối thiểu") })
                OutlinedTextField(value = pointCost, onValueChange = { pointCost = it }, label = { Text("Giá trị điểm để đổi") })
                OutlinedTextField(value = quantity, onValueChange = { quantity = it }, label = { Text("Số lượng (-1 là vô hạn)") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPercentage, onCheckedChange = { isPercentage = it })
                    Text("Giảm theo %")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(Coupon(
                    id = initialCoupon?.id ?: "",
                    code = code,
                    description = description,
                    discountValue = value.toDoubleOrNull() ?: 0.0,
                    minOrderValue = minValue.toDoubleOrNull() ?: 0.0,
                    pointCost = pointCost.toIntOrNull() ?: 0,
                    quantity = quantity.toIntOrNull() ?: -1,
                    isPercentage = isPercentage
                ))
            }) {
                Text(if (initialCoupon == null) "Thêm" else "Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
