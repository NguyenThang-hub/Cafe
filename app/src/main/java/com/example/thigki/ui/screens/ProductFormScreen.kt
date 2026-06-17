package com.example.thigki.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.thigki.data.Product
import com.example.thigki.ui.theme.AdminPrimary
import com.example.thigki.ui.theme.BackgroundGrey
import com.example.thigki.ui.viewmodel.ProductViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormScreen(
    initial: Product,
    productViewModel: ProductViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var ten by rememberSaveable(initial.id) { mutableStateOf(initial.tenSanPham) }
    var loai by rememberSaveable(initial.id) { mutableStateOf(initial.loaiSanPham) }
    var giaStr by rememberSaveable(initial.id) { mutableStateOf(if (initial.gia == 0.0) "" else initial.gia.toString()) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val pickLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        pickedUri = uri
    }

    val msg by productViewModel.uiMessage.collectAsStateWithLifecycle()

    var mucDoRang by rememberSaveable(initial.id) { mutableStateOf(if (initial.mucDoRang.isEmpty()) "Medium" else initial.mucDoRang) }
    var doiTuongPha by rememberSaveable(initial.id) { mutableStateOf(if (initial.doiTuongPha.isEmpty()) "Pha phin" else initial.doiTuongPha) }
    var huongVi by rememberSaveable(initial.id) { mutableStateOf(if (initial.huongVi.isEmpty()) "Đậm đắng" else initial.huongVi) }

    val listMucDoRang = listOf("Light", "Medium", "Dark")
    val listDoiTuongPha = listOf("Pha phin", "Espresso", "Pour Over")
    val listHuongVi = listOf("Chua thanh", "Đậm đắng", "Ngọt dịu")

    var expandedMucDoRang by remember { mutableStateOf(false) }
    var expandedDoiTuongPha by remember { mutableStateOf(false) }
    var expandedHuongVi by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize().background(BackgroundGrey),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (initial.id.isEmpty()) "THÊM MỚI" else "CHỈNH SỬA",
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.Close, contentDescription = "Đóng", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AdminPrimary
                )
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            msg?.let {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(12.dp))
                }
            }

            // Section: Ảnh
            Text("ẢNH SẢN PHẨM", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AdminPrimary)
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .clickable { pickLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                val currentImage: Any? = pickedUri ?: if (initial.file.isNotEmpty()) initial.file else null

                if (currentImage != null) {
                    AsyncImage(
                        model = currentImage,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    // Nút đổi ảnh nhỏ phía dưới
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.2f)))
                    Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(50.dp), tint = AdminPrimary)
                        Text("Chọn ảnh sản phẩm", color = AdminPrimary, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Section: Thông tin
            Text("CHI TIẾT SẢN PHẨM", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AdminPrimary)

            OutlinedTextField(
                value = ten,
                onValueChange = { ten = it },
                label = { Text("Tên gọi") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AdminPrimary, focusedLabelColor = AdminPrimary)
            )

            OutlinedTextField(
                value = loai,
                onValueChange = { loai = it },
                label = { Text("Trạng thái / Nhãn (vd: Mới, Bán chạy)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AdminPrimary, focusedLabelColor = AdminPrimary)
            )

            // Dropdown: Mức độ rang
            ExposedDropdownMenuBox(
                expanded = expandedMucDoRang,
                onExpandedChange = { expandedMucDoRang = !expandedMucDoRang }
            ) {
                OutlinedTextField(
                    readOnly = true,
                    value = mucDoRang,
                    onValueChange = { },
                    label = { Text("Mức độ rang") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMucDoRang) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AdminPrimary, focusedLabelColor = AdminPrimary)
                )
                ExposedDropdownMenu(
                    expanded = expandedMucDoRang,
                    onDismissRequest = { expandedMucDoRang = false }
                ) {
                    listMucDoRang.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                mucDoRang = option
                                expandedMucDoRang = false
                            }
                        )
                    }
                }
            }

            // Dropdown: Đối tượng pha
            ExposedDropdownMenuBox(
                expanded = expandedDoiTuongPha,
                onExpandedChange = { expandedDoiTuongPha = !expandedDoiTuongPha }
            ) {
                OutlinedTextField(
                    readOnly = true,
                    value = doiTuongPha,
                    onValueChange = { },
                    label = { Text("Thích hợp để pha") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDoiTuongPha) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AdminPrimary, focusedLabelColor = AdminPrimary)
                )
                ExposedDropdownMenu(
                    expanded = expandedDoiTuongPha,
                    onDismissRequest = { expandedDoiTuongPha = false }
                ) {
                    listDoiTuongPha.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                doiTuongPha = option
                                expandedDoiTuongPha = false
                            }
                        )
                    }
                }
            }

            // Dropdown: Hương vị
            ExposedDropdownMenuBox(
                expanded = expandedHuongVi,
                onExpandedChange = { expandedHuongVi = !expandedHuongVi }
            ) {
                OutlinedTextField(
                    readOnly = true,
                    value = huongVi,
                    onValueChange = { },
                    label = { Text("Hương vị chính") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedHuongVi) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AdminPrimary, focusedLabelColor = AdminPrimary)
                )
                ExposedDropdownMenu(
                    expanded = expandedHuongVi,
                    onDismissRequest = { expandedHuongVi = false }
                ) {
                    listHuongVi.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                huongVi = option
                                expandedHuongVi = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = giaStr,
                onValueChange = { giaStr = it },
                label = { Text("Giá bán (đ)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AdminPrimary, focusedLabelColor = AdminPrimary)
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    val gia = giaStr.toDoubleOrNull() ?: 0.0
                    val p = initial.copy(
                        tenSanPham = ten.trim(),
                        loaiSanPham = loai.trim(),
                        gia = gia,
                        mucDoRang = mucDoRang,
                        doiTuongPha = doiTuongPha,
                        huongVi = huongVi
                    )
                    productViewModel.saveProduct(context, p, pickedUri, onSuccess = onBack)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                enabled = ten.isNotBlank() && giaStr.isNotBlank()
            ) {
                Text("XÁC NHẬN LƯU", fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            }
        }
    }
}
