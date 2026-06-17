package com.example.thigki.data

import com.google.firebase.firestore.DocumentSnapshot

/**
 * Chỉ các trường theo đề: tên SP, loại SP, giá, file (URL ảnh/tệp trên Storage).
 */
data class Product(
    val id: String = "",
    val tenSanPham: String = "",
    val loaiSanPham: String = "",
    val gia: Double = 0.0,
    val file: String = "",
    // Các thuộc tính mới cho Quiz và Chi tiết SP
    val mucDoRang: String = "", // Light, Medium, Dark
    val doiTuongPha: String = "", // Pha phin, Espresso, Pour Over
    val huongVi: String = "", // Chua thanh, Đậm đắng, Cân bằng
)

fun DocumentSnapshot.toProduct(): Product? {
    val docId = id ?: return null
    return Product(
        id = docId,
        tenSanPham = getString("tenSanPham") ?: "",
        loaiSanPham = getString("loaiSanPham") ?: "",
        gia = getDouble("gia") ?: getLong("gia")?.toDouble() ?: 0.0,
        file = getString("file") ?: "",
        mucDoRang = getString("mucDoRang") ?: "Medium", // Default cho dữ liệu cũ
        doiTuongPha = getString("doiTuongPha") ?: "Pha phin",
        huongVi = getString("huongVi") ?: "Đậm đắng"
    )
}

fun Product.toFirestoreMap(): Map<String, Any?> = mapOf(
    "tenSanPham" to tenSanPham,
    "loaiSanPham" to loaiSanPham,
    "gia" to gia,
    "file" to file,
    "mucDoRang" to mucDoRang,
    "doiTuongPha" to doiTuongPha,
    "huongVi" to huongVi,
)
