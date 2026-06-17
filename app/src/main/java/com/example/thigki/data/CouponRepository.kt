package com.example.thigki.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class CouponRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    private val col get() = firestore.collection("coupons")

    fun observeCoupons(): Flow<List<Coupon>> = callbackFlow {
        val reg = col.addSnapshotListener { snapshot, e ->
            if (e != null) {
                close(e)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { it.toCoupon() }.orEmpty()
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    suspend fun addCoupon(coupon: Coupon) {
        col.add(coupon.toFirestoreMap()).await()
    }

    suspend fun updateCoupon(coupon: Coupon) {
        col.document(coupon.id).set(coupon.toFirestoreMap()).await()
    }

    suspend fun deleteCoupon(id: String) {
        col.document(id).delete().await()
    }

    // User Coupons logic
    fun observeUserCoupons(userId: String): Flow<List<UserCoupon>> = callbackFlow {
        val reg = firestore.collection("user_coupons")
            .whereEqualTo("userId", userId)
            .whereEqualTo("used", false)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    close(e)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { it.toUserCoupon() }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun addUserCoupon(userCoupon: UserCoupon) {
        firestore.collection("user_coupons").add(userCoupon.toFirestoreMap()).await()
    }

    suspend fun markCouponAsUsed(userCouponId: String) {
        firestore.collection("user_coupons").document(userCouponId).update("used", true).await()
    }

    suspend fun decreaseCouponQuantity(couponId: String) {
        val ref = col.document(couponId)
        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(ref)
            val currentQty = snapshot.getLong("quantity") ?: -1L
            if (currentQty > 0) {
                transaction.update(ref, "quantity", currentQty - 1)
            } else if (currentQty == 0L) {
                throw Exception("Mã giảm giá đã hết lượt sử dụng")
            }
            // If -1, do nothing (unlimited)
        }.await()
    }

    suspend fun getCouponByCode(code: String): Coupon? {
        val snapshot = col.whereEqualTo("code", code).get().await()
        return snapshot.documents.firstOrNull()?.toCoupon()
    }
}
