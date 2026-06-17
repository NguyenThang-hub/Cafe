package com.example.thigki.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.thigki.data.Product
import com.example.thigki.ui.theme.UserPrimary
import com.example.thigki.ui.viewmodel.AuthViewModel
import com.example.thigki.util.ReminderReceiver
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(
    authViewModel: AuthViewModel,
    products: List<Product>,
    onBack: () -> Unit,
    onOrderNow: (Product) -> Unit
) {
    val userProfile by authViewModel.userProfile.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val days = listOf("Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "Chủ nhật")
    
    var selectedDay by remember { mutableIntStateOf(-1) }
    var selectedProductId by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("08:00") }
    var selectedAmPm by remember { mutableStateOf("AM") }

    // CHO PHÉP HIỆN THÔNG BÁO
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(userProfile) {
        if (userProfile != null) {
            selectedDay = userProfile!!.subscriptionDay
            selectedProductId = userProfile!!.favoriteProductId
            selectedTime = userProfile!!.subscriptionTime
            selectedAmPm = userProfile!!.subscriptionAmPm
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gói cà phê định kỳ", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = UserPrimary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Nhắc hẹn loại cà phê ưa thích", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            Text("Chúng tôi sẽ nhắc bạn đặt hàng vào ngày bạn chọn hàng tuần.", color = Color.Gray, fontSize = 14.sp)
            
            Spacer(Modifier.height(24.dp))
            
            Text("Chọn ngày trong tuần", fontWeight = FontWeight.SemiBold)
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                days.forEachIndexed { index, day ->
                    FilterChip(
                        selected = selectedDay == index,
                        onClick = { selectedDay = index },
                        label = { Text(day.takeLast(1)) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Chọn giờ nhắc hẹn", fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = selectedTime,
                    onValueChange = { selectedTime = it },
                    placeholder = { Text("HH:mm") },
                    modifier = Modifier.width(100.dp),
                    singleLine = true
                )
                Spacer(Modifier.width(12.dp))
                // Toggle Sáng/Tối (AM/PM)
                Row(
                    modifier = Modifier
                        .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                        .padding(4.dp)
                ) {
                    listOf("AM", "PM").forEach { ampm ->
                        FilterChip(
                            selected = selectedAmPm == ampm,
                            onClick = { selectedAmPm = ampm },
                            label = { Text(ampm) },
                            modifier = Modifier.padding(horizontal = 2.dp),
                            shape = RoundedCornerShape(6.dp),
                            border = null
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Chọn sản phẩm ưa thích", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(products) { product ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedProductId == product.id,
                            onClick = { selectedProductId = product.id }
                        )
                        Text(product.tenSanPham)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            
            val favoriteProduct = products.find { it.id == selectedProductId }
            if (favoriteProduct != null) {
                Button(
                    onClick = { onOrderNow(favoriteProduct) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = UserPrimary)
                ) {
                    Text("Đặt hàng ngay: ${favoriteProduct.tenSanPham}")
                }
                Spacer(Modifier.height(8.dp))
            }

            OutlinedButton(
                onClick = {
                    val profile = (userProfile ?: com.example.thigki.data.UserProfile(uid = authViewModel.currentUser.value?.uid ?: "")).copy(
                        subscriptionDay = selectedDay,
                        subscriptionTime = selectedTime,
                        subscriptionAmPm = selectedAmPm,
                        favoriteProductId = selectedProductId
                    )
                    authViewModel.updateProfile(profile)
                    
                    // Schedule notification
                    if (selectedDay != -1) {
                        scheduleNotification(context, selectedDay, selectedTime, selectedAmPm)
                    }
                    
                    Toast.makeText(context, "Đã thiết lập nhắc hẹn vào $selectedTime $selectedAmPm", Toast.LENGTH_SHORT).show()
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Lưu thiết lập nhắc hẹn")
            }
        }
    }
}

private fun scheduleNotification(context: android.content.Context, dayIndex: Int, timeStr: String, amPm: String) {
    val alarmManager = context.getSystemService(android.content.Context.ALARM_SERVICE) as android.app.AlarmManager
    val intent = android.content.Intent(context, com.example.thigki.util.ReminderReceiver::class.java)
    val pendingIntent = android.app.PendingIntent.getBroadcast(
        context, 0, intent,
        android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
    )

    val timeParts = timeStr.split(":")
    if (timeParts.size != 2) return
    val hour = timeParts[0].toIntOrNull() ?: 8
    val minute = timeParts[1].toIntOrNull() ?: 0

    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR, if (hour == 12) 0 else hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.AM_PM, if (amPm == "AM") Calendar.AM else Calendar.PM)
        
        // Android Calendar days: Sunday = 1, Monday = 2...
        // Our dayIndex: 0 = Mon, 1 = Tue, ..., 6 = Sun
        val targetDay = if (dayIndex == 6) Calendar.SUNDAY else dayIndex + 2
        set(Calendar.DAY_OF_WEEK, targetDay)

        if (timeInMillis <= System.currentTimeMillis()) {
            add(Calendar.WEEK_OF_YEAR, 1)
        }
    }

    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        if (alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        }
    } else {
        alarmManager.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
    }
}
