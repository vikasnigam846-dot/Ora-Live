package com.oralive.ora_live.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Temporary local demo store for the relationship confirm flow.
 * Lets you test Request -> Confirm/Decline -> slot filled immediately, without
 * Firestore rules deployment or a second account. No coins are actually spent.
 * Remove this file and its call sites once the live Firestore flow is verified.
 */
object RelationshipDemoStore {

    data class DemoPartner(
        val name: String,
        val avatarUrl: String = "",
        val uid: String = ""
    )

    private val _requests = MutableStateFlow<List<RelationshipRequest>>(emptyList())
    val requests: StateFlow<List<RelationshipRequest>> = _requests.asStateFlow()

    private val _partners = MutableStateFlow<Map<String, DemoPartner>>(emptyMap())
    val partners: StateFlow<Map<String, DemoPartner>> = _partners.asStateFlow()

    fun createDemoRequest(type: String, toUid: String, toName: String) {
        val cleanType = type.trim().uppercase()
        val price = FirebaseRoomRepository.relationshipPriceForType(cleanType)
        val demoName = when (cleanType) {
            "COUPLE" -> "Demo Partner"
            "FRIEND" -> "Demo Friend"
            "BROTHER" -> "Demo Bro"
            "SISTER" -> "Demo Sister"
            else -> "Demo User"
        }
        val id = "demo_${cleanType}_${System.currentTimeMillis()}"
        _requests.value = _requests.value.filterNot { it.type == cleanType } + RelationshipRequest(
            id = id,
            fromUid = "demo_$cleanType",
            fromName = demoName,
            fromAvatarUrl = "",
            toUid = toUid.ifBlank { "demo_me" },
            type = cleanType,
            price = price,
            status = "PENDING",
            createdAt = System.currentTimeMillis()
        )
    }

    fun respondDemoRequest(requestId: String, accept: Boolean): Boolean {
        val req = _requests.value.firstOrNull { it.id == requestId } ?: return false
        _requests.value = _requests.value.filterNot { it.id == requestId }
        if (accept) {
            _partners.value = _partners.value + (
                req.type to DemoPartner(name = req.fromName)
            )
        }
        return true
    }

    fun clearDemoPartner(type: String) {
        val cleanType = type.trim().uppercase()
        _requests.value = _requests.value.filterNot { it.type == cleanType }
        _partners.value = _partners.value - cleanType
    }

    fun clearDemo() {
        _requests.value = emptyList()
        _partners.value = emptyMap()
    }
}
