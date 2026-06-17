package com.example.thigki.data

import com.google.firebase.firestore.DocumentSnapshot

data class UserAddress(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val isDefault: Boolean = false
)

data class UserProfile(
    val uid: String = "",
    val points: Int = 0,
    val phone: String = "",
    val address: String = "",
    val name: String = "",
    val favoriteProductId: String = "",
    val subscriptionDay: Int = -1, // 1-7 for Monday-Sunday, -1 for none
    val subscriptionTime: String = "08:00",
    val subscriptionAmPm: String = "AM",
    val savedAddresses: List<UserAddress> = emptyList()
)

fun DocumentSnapshot.toUserProfile(): UserProfile? {
    val rawAddresses = get("savedAddresses") as? List<Map<String, Any>> ?: emptyList()
    val addresses = rawAddresses.map { m ->
        UserAddress(
            id = m["id"] as? String ?: "",
            name = m["name"] as? String ?: "",
            phone = m["phone"] as? String ?: "",
            address = m["address"] as? String ?: "",
            isDefault = m["isDefault"] as? Boolean ?: false
        )
    }
    return UserProfile(
        uid = id,
        points = getLong("points")?.toInt() ?: 0,
        phone = getString("phone") ?: "",
        address = getString("address") ?: "",
        name = getString("name") ?: "",
        favoriteProductId = getString("favoriteProductId") ?: "",
        subscriptionDay = getLong("subscriptionDay")?.toInt() ?: -1,
        subscriptionTime = getString("subscriptionTime") ?: "08:00",
        subscriptionAmPm = getString("subscriptionAmPm") ?: "AM",
        savedAddresses = addresses
    )
}

fun UserProfile.toFirestoreMap(): Map<String, Any?> = mapOf(
    "points" to points,
    "phone" to phone,
    "address" to address,
    "name" to name,
    "favoriteProductId" to favoriteProductId,
    "subscriptionDay" to subscriptionDay,
    "subscriptionTime" to subscriptionTime,
    "subscriptionAmPm" to subscriptionAmPm,
    "savedAddresses" to savedAddresses.map {
        mapOf(
            "id" to it.id,
            "name" to it.name,
            "phone" to it.phone,
            "address" to it.address,
            "isDefault" to it.isDefault
        )
    }
)
