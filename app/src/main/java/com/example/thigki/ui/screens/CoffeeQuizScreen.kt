package com.example.thigki.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.thigki.ui.theme.UserPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoffeeQuizScreen(
    onComplete: (doiTuongPha: String, huongVi: String, mucDoRang: String) -> Unit,
    onBack: () -> Unit
) {
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    val answers = remember { mutableStateMapOf<Int, Int>() }
    
    val questions = listOf(
        "Bạn thích pha cà phê bằng dụng cụ nào?" to listOf("Pha Phin truyền thống", "Máy Espresso", "Pour Over / Drip", "Cold Brew"),
        "Bạn chuộng hương vị nào nhất?" to listOf("Đậm đắng, mạnh mẽ", "Chua thanh, hương hoa cỏ", "Ngọt ngào như chocolate/caramel", "Cân bằng, dễ uống"),
        "Bạn thường uống hạt cà phê nào?" to listOf("Robusta (Đậm, nhiều cafein)", "Arabica (Thanh, ít cafein)", "Blend (Pha trộn)", "Chưa biết, hãy gợi ý cho tôi")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🌟 Tìm vị cà phê của bạn", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White) },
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
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                progress = { (currentQuestionIndex + 1) / questions.size.toFloat() },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = UserPrimary,
                trackColor = Color.LightGray
            )
            Spacer(Modifier.height(30.dp))
            
            Text(
                "Câu hỏi ${currentQuestionIndex + 1}/${questions.size}",
                color = Color.Gray,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = questions[currentQuestionIndex].first,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(Modifier.height(30.dp))
            
            questions[currentQuestionIndex].second.forEachIndexed { index, option ->
                val isSelected = selectedOption == index
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { selectedOption = index },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) UserPrimary.copy(alpha = 0.1f) else Color.White
                    ),
                    border = CardDefaults.outlinedCardBorder(
                        enabled = true
                    ).copy(brush = androidx.compose.ui.graphics.SolidColor(if (isSelected) UserPrimary else Color.LightGray))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isSelected) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = UserPrimary)
                            Spacer(Modifier.width(12.dp))
                        } else {
                            Box(modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(12.dp))
                        }
                        Text(
                            option,
                            fontSize = 16.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) UserPrimary else Color.Black
                        )
                    }
                }
            }
            
            Spacer(Modifier.weight(1f))
            
            Button(
                onClick = {
                    answers[currentQuestionIndex] = selectedOption!!
                    if (currentQuestionIndex < questions.size - 1) {
                        currentQuestionIndex++
                        selectedOption = null
                    } else {
                        // Xuất đáp án sang dữ liệu Product
                        val q1 = answers[0] ?: 0
                        val q2 = answers[1] ?: 0
                        val q3 = answers[2] ?: 0

                        val doiTuongPha = when(q1) {
                            0 -> "Pha phin"
                            1 -> "Espresso"
                            2 -> "Pour Over"
                            else -> "Pha phin"
                        }
                        
                        val huongVi = when(q2) {
                            0 -> "Đậm đắng"
                            1 -> "Chua thanh"
                            else -> "Ngọt dịu"
                        }

                        val mucDoRang = when(q3) {
                            0 -> "Dark"
                            1 -> "Light"
                            else -> "Medium"
                        }

                        onComplete(doiTuongPha, huongVi, mucDoRang)
                    }
                },
                enabled = selectedOption != null,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UserPrimary)
            ) {
                Text(if (currentQuestionIndex < questions.size - 1) "Tiếp tục" else "Xem kết quả", fontSize = 16.sp)
            }
        }
    }
}
