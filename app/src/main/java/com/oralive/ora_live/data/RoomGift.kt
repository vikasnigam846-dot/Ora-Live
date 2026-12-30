package com.oralive.ora_live.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

enum class GiftMediaType {
    NONE,
    SVGA,
    MP4,
    IMAGE
}

data class RoomGift(
    val id: String,
    val name: String,
    val priceDiamonds: Int,
    val emoji: String,
    val mediaType: GiftMediaType,
    val mediaUrl: String? = null,
    val accentColors: List<Long> = listOf(0xFF9333EA, 0xFFEC4899),
    val isHidden: Boolean = false,
    val category: String = "gift"
)

object RoomGiftCatalog {
    val giftTabs: List<Pair<String, String>> = listOf(
        "gift" to "Gift",
        "lucky" to "Lucky",
        "event" to "Event",
        "cp" to "CP",
        "vip" to "VIP",
        "country" to "Country",
        "birthday" to "Birthday",
        "party" to "Party",
        "bag" to "Bag"
    )
    val GIFT_TAB_KEYS: Set<String> = giftTabs.map { it.first }.toSet()

    fun normalizeGiftCategory(raw: String?): String {
        val c = raw?.trim()?.lowercase().orEmpty()
        return when {
            c.isBlank() || c == "gift" || c == "gifts" -> "gift"
            c.startsWith("gift_") -> c.removePrefix("gift_").ifBlank { "gift" }
            c in GIFT_TAB_KEYS -> c
            else -> "gift"
        }
    }

    private fun inferGiftCategory(item: R2CatalogItem): String {
        val fromCategory = normalizeGiftCategory(item.category)
        if (fromCategory != "gift") return fromCategory
        val cleanKey = item.key.trim().trimStart('/').lowercase()
        val rel = when {
            cleanKey.startsWith("gifts/") -> cleanKey.removePrefix("gifts/")
            cleanKey.startsWith("hidden/gifts/") -> cleanKey.removePrefix("hidden/gifts/")
            cleanKey.startsWith("hidden_gifts/") -> cleanKey.removePrefix("hidden_gifts/")
            else -> ""
        }
        val slashIdx = rel.indexOf('/')
        return if (slashIdx > 0) normalizeGiftCategory(rel.substring(0, slashIdx)) else "gift"
    }

    // Room gifts come strictly from Cloudflare R2 folders (`gifts/` & `gifts/<section>/`), never bundled in-app.
    private val builtInGifts: List<RoomGift> = emptyList()

    @Volatile
    private var dynamicGifts: List<RoomGift> = emptyList()

    var catalogRevision by mutableIntStateOf(0)
        private set

    val allGifts: List<RoomGift>
        get() = (builtInGifts + dynamicGifts).distinctBy { it.id }

    val gifts: List<RoomGift>
        get() = allGifts.filter { !it.isHidden }

    fun visibleGifts(ownedItemIds: Set<String> = emptySet()): List<RoomGift> {
        return allGifts.filter { !it.isHidden || ownedItemIds.contains(it.id) }
    }

    fun giftById(id: String?): RoomGift? {
        if (id.isNullOrBlank()) return null
        return allGifts.firstOrNull { it.id == id }
    }

    fun mergeRemoteGifts(items: List<R2CatalogItem>) {
        dynamicGifts = items
            .filter {
                val c = it.category.trim().lowercase()
                c == "gift" || c == "gifts" || c.startsWith("gift_") || c in GIFT_TAB_KEYS
            }
            .map { item ->
                val cleanUrl = item.url.trim().substringBefore('?').substringBefore('#').lowercase()
                val type = when {
                    item.mediaType.equals("svga", true) || cleanUrl.endsWith(".svga") -> GiftMediaType.SVGA
                    item.mediaType.equals("video", true) ||
                        item.mediaType.equals("mp4", true) ||
                        cleanUrl.endsWith(".mp4") ||
                        cleanUrl.endsWith(".webm") ||
                        cleanUrl.endsWith(".mov") ||
                        cleanUrl.endsWith(".m4v") -> GiftMediaType.MP4
                    else -> GiftMediaType.IMAGE
                }
                RoomGift(
                    id = item.id,
                    name = item.name,
                    priceDiamonds = item.priceDiamonds,
                    emoji = if (item.isHidden) "👑" else "🎁",
                    mediaType = type,
                    mediaUrl = item.url,
                    accentColors = if (item.isHidden) {
                        listOf(0xFFFACC15, 0xFFEC4899)
                    } else {
                        listOf(0xFF9333EA, 0xFFEC4899)
                    },
                    isHidden = item.isHidden,
                    category = inferGiftCategory(item)
                )
            }
        catalogRevision++
    }
}
