package com.example.thigki.data

import com.google.firebase.firestore.DocumentSnapshot

/**
 * Represents a coupon owned by a specific user (either assigned by admin or exchanged with points).
 */
data class UserCoupon(
    val id: String = "",
    val userId: String = "",
    val couponId: String = "",
    val code: String = "",
    val description: String = "",
    val discountValue: Double = 0.0,
    val isPercentage: Boolean = false,
    val minOrderValue: Double = 0.0,
    val used: Boolean = false,
    val acquiredAt: Long = System.currentTimeMillis()
)

fun DocumentSnapshot.toUserCoupon(): UserCoupon? {
    return UserCoupon(
        id = id,
        userId = getString("userId") ?: "",
        couponId = getString("couponId") ?: "",
        code = getString("code") ?: "",
        description = getString("description") ?: "",
        discountValue = getDouble("discountValue") ?: 0.0,
        isPercentage = getBoolean("isPercentage") ?: false,
        minOrderValue = getDouble("minOrderValue") ?: 0.0,
        used = getBoolean("used") ?: false,
        acquiredAt = getLong("acquiredAt") ?: 0L
    )
}

fun UserCoupon.toFirestoreMap(): Map<String, Any?> = mapOf(
    "userId" to userId,
    "couponId" to couponId,
    "code" to code,
    "description" to description,
    "discountValue" to discountValue,
    "isPercentage" to isPercentage,
    "minOrderValue" to minOrderValue,
    "used" to used,
    "acquiredAt" to acquiredAt
)
