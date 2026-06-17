package com.example.thigki.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.thigki.data.Coupon
import com.example.thigki.data.CouponRepository
import com.example.thigki.data.UserCoupon
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CouponViewModel(
    private val repo: CouponRepository = CouponRepository()
) : ViewModel() {

    val coupons: StateFlow<List<Coupon>> = repo.observeCoupons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _userId = MutableStateFlow<String?>(null)
    
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val userCoupons: StateFlow<List<UserCoupon>> = _userId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList())
        else repo.observeUserCoupons(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    fun setUserId(uid: String?) {
        _userId.value = uid
    }

    fun addCoupon(coupon: Coupon) {
        viewModelScope.launch {
            try {
                repo.addCoupon(coupon)
                _uiMessage.value = "Đã thêm mã giảm giá"
            } catch (e: Exception) {
                _uiMessage.value = "Lỗi: ${e.message}"
            }
        }
    }

    fun updateCoupon(coupon: Coupon) {
        viewModelScope.launch {
            try {
                repo.updateCoupon(coupon)
                _uiMessage.value = "Đã cập nhật mã giảm giá"
            } catch (e: Exception) {
                _uiMessage.value = "Lỗi: ${e.message}"
            }
        }
    }

    fun deleteCoupon(id: String) {
        viewModelScope.launch {
            try {
                repo.deleteCoupon(id)
                _uiMessage.value = "Đã xóa mã giảm giá"
            } catch (e: Exception) {
                _uiMessage.value = "Lỗi: ${e.message}"
            }
        }
    }

    fun exchangeCoupon(userId: String, coupon: Coupon) {
        viewModelScope.launch {
            try {
                // Check quantity first
                if (coupon.quantity == 0) {
                    _uiMessage.value = "Mã giảm giá này đã hết lượt"
                    return@launch
                }

                val userRepo = com.example.thigki.data.UserRepository()
                val success = userRepo.deductPoints(userId, coupon.pointCost)
                if (success) {
                    // Decrease quantity if not unlimited
                    if (coupon.quantity > 0) {
                        repo.decreaseCouponQuantity(coupon.id)
                    }

                    val userCoupon = UserCoupon(
                        userId = userId,
                        couponId = coupon.id,
                        code = coupon.code,
                        description = coupon.description,
                        discountValue = coupon.discountValue,
                        isPercentage = coupon.isPercentage,
                        minOrderValue = coupon.minOrderValue
                    )
                    repo.addUserCoupon(userCoupon)
                    _uiMessage.value = "Đổi mã ${coupon.code} thành công!"
                } else {
                    _uiMessage.value = "Không đủ điểm để đổi mã này"
                }
            } catch (e: Exception) {
                _uiMessage.value = "Lỗi đổi mã: ${e.message}"
            }
        }
    }

    fun clearMessage() {
        _uiMessage.value = null
    }

    suspend fun findCoupon(code: String): Coupon? {
        return repo.getCouponByCode(code)
    }

    /**
     * Checks if a user has a specific coupon code available.
     */
    fun findUserCoupon(userId: String, code: String): UserCoupon? {
        return userCoupons.value.find { it.userId == userId && it.code == code && !it.used }
    }

    fun useUserCoupon(userCouponId: String) {
        viewModelScope.launch {
            try {
                repo.markCouponAsUsed(userCouponId)
            } catch (e: Exception) {
                // Log error
            }
        }
    }
}
