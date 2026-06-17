package com.example.thigki.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.thigki.data.CartItem
import com.example.thigki.data.Coupon
import com.example.thigki.data.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Quản lý giỏ hàng in-memory (không lưu Firestore).
 * Được dùng chung giữa các screen user thông qua Activity scope.
 */
class CartViewModel : ViewModel() {

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<Coupon?>(null)
    val appliedCoupon: StateFlow<Coupon?> = _appliedCoupon.asStateFlow()

    /** Tổng tiền chưa giảm giá */
    val subtotal: StateFlow<Double> = _cartItems
        .map { items -> items.sumOf { it.product.gia * it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    /** Số tiền được giảm */
    val discountAmount: StateFlow<Double> = combine(subtotal, _appliedCoupon) { sub, coupon ->
        if (coupon == null || sub < coupon.minOrderValue) 0.0
        else if (coupon.isPercentage) sub * (coupon.discountValue / 100.0)
        else coupon.discountValue
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    /** Tổng tiền cuối cùng sau khi giảm giá */
    val totalAmount: StateFlow<Double> = combine(subtotal, discountAmount) { sub, disc ->
        (sub - disc).coerceAtLeast(0.0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    /** Tổng số lượng sản phẩm trong giỏ (dùng cho badge icon) */
    val cartCount: StateFlow<Int> = _cartItems
        .map { items -> items.sumOf { it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun applyCoupon(coupon: Coupon?) {
        _appliedCoupon.value = coupon
    }

    /** Thêm 1 sản phẩm vào giỏ. Nếu đã có thì tăng số lượng thêm 1. */
    fun addToCart(product: Product) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id }
        if (index >= 0) {
            current[index] = current[index].copy(quantity = current[index].quantity + 1)
        } else {
            current.add(CartItem(product = product, quantity = 1))
        }
        _cartItems.value = current
    }

    /** Xóa hoàn toàn một sản phẩm khỏi giỏ */
    fun removeFromCart(product: Product) {
        _cartItems.value = _cartItems.value.filter { it.product.id != product.id }
    }

    /**
     * Cập nhật số lượng một sản phẩm.
     * Nếu quantity <= 0 thì tự xóa khỏi giỏ.
     */
    fun updateQuantity(product: Product, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(product)
            return
        }
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id }
        if (index >= 0) {
            current[index] = current[index].copy(quantity = quantity)
        }
        _cartItems.value = current
    }

    /** Xóa toàn bộ giỏ hàng (gọi sau khi đặt hàng thành công) */
    fun clearCart() {
        _cartItems.value = emptyList()
    }
}
