package com.example.thigki.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.thigki.data.Product
import com.example.thigki.ui.theme.BackgroundGrey
import com.example.thigki.ui.theme.UserPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizResultScreen(
    products: List<Product>,
    doiTuongPha: String,
    huongVi: String,
    mucDoRang: String,
    onAddToCart: (Product) -> Unit,
    onProductClick: (String) -> Unit,
    onBack: () -> Unit
) {
    // thông tin cho quiz
    val recommendedProducts = products.filter {
        it.doiTuongPha == doiTuongPha || it.huongVi == huongVi || it.mucDoRang == mucDoRang
    }.sortedByDescending { 
        var score = 0
        if (it.doiTuongPha == doiTuongPha) score++
        if (it.huongVi == huongVi) score++
        if (it.mucDoRang == mucDoRang) score++
        score
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(BackgroundGrey),
        topBar = {
            TopAppBar(
                title = { Text("Kết quả gợi ý", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = UserPrimary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            Surface(
                color = UserPrimary.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Dựa trên sở thích của bạn:", fontWeight = FontWeight.Bold, color = UserPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text("- Pha: $doiTuongPha", fontSize = 14.sp)
                    Text("- Hương vị: $huongVi", fontSize = 14.sp)
                    Text("- Mức độ rang: $mucDoRang", fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Chúng tôi tìm thấy ${recommendedProducts.size} loại hạt phù hợp nhất!", fontWeight = FontWeight.Bold)
                }
            }

            if (recommendedProducts.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Rất tiếc, hiện tại chưa có loại hạt nào khớp với gu của bạn.", color = Color.Gray)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(recommendedProducts, key = { it.id }) { p ->
                        UserProductItem(p, onAddToCart = { onAddToCart(p) }, onClick = { onProductClick(p.id) })
                    }
                }
            }
        }
    }
}