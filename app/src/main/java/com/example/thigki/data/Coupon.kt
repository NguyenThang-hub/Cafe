package com.example.thigki.data

import com.google.firebase.firestore.DocumentSnapshot

data class Coupon(
    val id: String = "",
    val code: String = "",
    val discountValue: Double = 0.0,
    val isPercentage: Boolean = false,
    val minOrderValue: Double = 0.0,
    val pointCost: Int = 0, // Cost to exchange in points
    val quantity: Int = -1, // -1 for unlimited
    val description: String = ""
)

fun DocumentSnapshot.toCoupon(): Coupon? {
    val docId = id ?: return null
    return Coupon(
        id = docId,
        code = getString("code") ?: "",
        discountValue = getDouble("discountValue") ?: 0.0,
        isPercentage = getBoolean("isPercentage") ?: false,
        minOrderValue = getDouble("minOrderValue") ?: 0.0,
        pointCost = getLong("pointCost")?.toInt() ?: 0,
        quantity = getLong("quantity")?.toInt() ?: -1,
        description = getString("description") ?: ""
    )
}

fun Coupon.toFirestoreMap(): Map<String, Any?> = mapOf(
    "code" to code,
    "discountValue" to discountValue,
    "isPercentage" to isPercentage,
    "minOrderValue" to minOrderValue,
    "pointCost" to pointCost,
    "quantity" to quantity,
    "description" to description
)
